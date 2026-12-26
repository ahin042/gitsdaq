package com.gitsdaq.github;

import com.gitsdaq.contribution.ContributionPeriod;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException.Reason;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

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
                  restrictedContributionsCount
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

    private final GitHubGraphQlClient graphQl;

    public GitHubContributionClient(GitHubGraphQlClient graphQl) {
        this.graphQl = graphQl;
    }

    // from과 to를 모두 포함해 조회한다. GitHub 제한으로 1년을 넘길 수 없다
    public ContributionPeriod fetch(GitHubLogin login, LocalDate from, LocalDate to) {
        Map<String, Object> variables = Map.of(
                "login", login.value(),
                "from", from + "T00:00:00Z",
                "to", to + "T23:59:59Z");
        ContributionsResponse response = graphQl.query(QUERY, variables, ContributionsResponse.class);
        if (response.user() == null) {
            throw new GitHubApiException(Reason.USER_NOT_FOUND, "GitHub 사용자를 찾을 수 없습니다.");
        }
        return toPeriod(response.user(), from, to);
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
                        collection.totalRepositoryContributions(),
                        collection.restrictedContributionsCount()),
                days);
    }
}
