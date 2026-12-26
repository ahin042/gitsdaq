package com.gitsdaq.github;

import com.gitsdaq.contribution.ContributionPeriod;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException.Reason;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitHubContributionClient {

    private static final String QUERY = """
            query($login: String!, $from: DateTime!, $to: DateTime!) {
              user(login: $login) {
                login
                name
                avatarUrl
                contributionsCollection(from: $from, to: $to) {
                  totalCommitContributions
                  totalPullRequestContributions
                  totalPullRequestReviewContributions
                  totalIssueContributions
                  totalRepositoryContributions
                  contributionCalendar {
                    weeks {
                      contributionDays {
                        date
                        contributionCount
                      }
                    }
                  }
                }
              }
            }
            """;

    private final RestClient restClient;
    private final GitHubProperties properties;

    public GitHubContributionClient(RestClient gitHubRestClient, GitHubProperties properties) {
        this.restClient = gitHubRestClient;
        this.properties = properties;
    }

    // from과 to를 모두 포함해 조회한다. GitHub 제한으로 1년을 넘길 수 없다
    public ContributionPeriod fetch(GitHubLogin login, LocalDate from, LocalDate to) {
        if (!properties.hasToken()) {
            throw new GitHubApiException(Reason.NOT_AUTHORIZED, "GITHUB_TOKEN이 설정되지 않았습니다.");
        }
        ContributionsResponse response = request(login, from, to);
        return toPeriod(requireUser(response), from, to);
    }

    private ContributionsResponse request(GitHubLogin login, LocalDate from, LocalDate to) {
        Map<String, Object> variables = Map.of(
                "login", login.value(),
                "from", from + "T00:00:00Z",
                "to", to + "T23:59:59Z");
        try {
            return restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("query", QUERY, "variables", variables))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                        throw httpError(httpResponse);
                    })
                    .body(ContributionsResponse.class);
        } catch (RestClientException e) {
            throw new GitHubApiException(Reason.UNAVAILABLE, "GitHub 응답을 받지 못했습니다.", e);
        }
    }

    private static GitHubApiException httpError(ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        HttpHeaders headers = response.getHeaders();
        boolean limited = status == 429
                || status == 403 && ("0".equals(headers.getFirst("x-ratelimit-remaining"))
                        || headers.getFirst(HttpHeaders.RETRY_AFTER) != null);
        if (limited) {
            return new GitHubApiException(Reason.RATE_LIMITED, "GitHub 호출 한도를 넘었습니다. HTTP " + status);
        }
        if (status == 401 || status == 403) {
            return new GitHubApiException(Reason.NOT_AUTHORIZED, "GitHub가 토큰을 거부했습니다. HTTP " + status);
        }
        return new GitHubApiException(Reason.UNAVAILABLE, "GitHub 오류 응답입니다. HTTP " + status);
    }

    // GraphQL은 실패해도 HTTP 200으로 응답하므로 errors를 따로 확인한다
    private static ContributionsResponse.User requireUser(ContributionsResponse response) {
        if (response == null) {
            throw new GitHubApiException(Reason.UNAVAILABLE, "GitHub 응답이 비어 있습니다.");
        }
        if (response.errors() != null && !response.errors().isEmpty()) {
            ContributionsResponse.Error error = response.errors().getFirst();
            throw new GitHubApiException(graphQlReason(error.type()), "GitHub GraphQL 오류: " + error.message());
        }
        if (response.data() == null || response.data().user() == null) {
            throw new GitHubApiException(Reason.USER_NOT_FOUND, "GitHub 사용자를 찾을 수 없습니다.");
        }
        return response.data().user();
    }

    private static Reason graphQlReason(String type) {
        return switch (type == null ? "" : type) {
            case "NOT_FOUND" -> Reason.USER_NOT_FOUND;
            case "RATE_LIMITED", "RATE_LIMIT" -> Reason.RATE_LIMITED;
            default -> Reason.UNAVAILABLE;
        };
    }

    private static ContributionPeriod toPeriod(ContributionsResponse.User user, LocalDate from, LocalDate to) {
        ContributionsResponse.Collection collection = user.contributionsCollection();
        // 미래 날짜처럼 요청한 기간을 벗어난 날은 버린다
        List<DailyContribution> days = collection.contributionCalendar().weeks().stream()
                .flatMap(week -> week.contributionDays().stream())
                .filter(day -> !day.date().isBefore(from) && !day.date().isAfter(to))
                .map(day -> new DailyContribution(day.date(), day.contributionCount()))
                .sorted(Comparator.comparing(DailyContribution::date))
                .toList();
        return new ContributionPeriod(
                new GitHubProfile(user.login(), user.name(), user.avatarUrl()),
                new ContributionTotals(
                        collection.totalCommitContributions(),
                        collection.totalPullRequestContributions(),
                        collection.totalPullRequestReviewContributions(),
                        collection.totalIssueContributions(),
                        collection.totalRepositoryContributions()),
                days);
    }
}
