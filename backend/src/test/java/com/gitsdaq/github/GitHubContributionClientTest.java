package com.gitsdaq.github;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.gitsdaq.contribution.ContributionPeriod;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException.Reason;
import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

class GitHubContributionClientTest {

    private static final String URL = "https://github.test/graphql";
    private static final GitHubLogin LOGIN = new GitHubLogin("octocat");
    private static final LocalDate FROM = LocalDate.of(2026, 12, 24);
    private static final LocalDate TO = LocalDate.of(2026, 12, 26);

    private MockRestServiceServer server;
    private GitHubContributionClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = createClient(builder, "test-token");
    }

    @Test
    void 응답을_기여_기록으로_바꾸고_기간_밖의_날짜는_버린다() {
        server.expect(requestTo(URL)).andRespond(withSuccess("""
                {"data": {"user": {
                  "login": "octocat", "name": null, "avatarUrl": "https://avatars.test/1",
                  "contributionsCollection": {
                    "totalCommitContributions": 5,
                    "totalPullRequestContributions": 4,
                    "totalPullRequestReviewContributions": 3,
                    "totalIssueContributions": 2,
                    "totalRepositoryContributions": 1,
                    "restrictedContributionsCount": 6,
                    "contributionCalendar": {"weeks": [
                      {"contributionDays": [
                        {"date": "2026-12-23", "contributionCount": 9},
                        {"date": "2026-12-24", "contributionCount": 7}]},
                      {"contributionDays": [
                        {"date": "2026-12-25", "contributionCount": 0},
                        {"date": "2026-12-26", "contributionCount": 8},
                        {"date": "2026-12-27", "contributionCount": 0}]}
                    ]}}}}}
                """, MediaType.APPLICATION_JSON));

        ContributionPeriod period = client.fetch(LOGIN, FROM, TO);

        assertThat(period.profile()).isEqualTo(new GitHubProfile("octocat", null, "https://avatars.test/1"));
        assertThat(period.totals()).isEqualTo(new ContributionTotals(5, 4, 3, 2, 1, 6));
        assertThat(period.days()).containsExactly(
                new DailyContribution(LocalDate.of(2026, 12, 24), 7),
                new DailyContribution(LocalDate.of(2026, 12, 25), 0),
                new DailyContribution(LocalDate.of(2026, 12, 26), 8));
    }

    @Test
    void 토큰과_조회_기간을_담아_요청한다() {
        server.expect(requestTo(URL))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andExpect(jsonPath("$.variables.login").value("octocat"))
                .andExpect(jsonPath("$.variables.from").value("2026-12-24T00:00:00Z"))
                .andExpect(jsonPath("$.variables.to").value("2026-12-26T23:59:59Z"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        failure();

        server.verify();
    }

    @Test
    void 없는_사용자를_구분한다() {
        assertThat(reasonFor(withSuccess("""
                {"data": {"user": null}, "errors": [{"type": "NOT_FOUND", "path": ["user"],
                  "message": "Could not resolve to a User with the login of 'octocat'."}]}
                """, MediaType.APPLICATION_JSON))).isEqualTo(Reason.USER_NOT_FOUND);
    }

    @Test
    void 호출_한도_초과를_구분한다() {
        assertThat(reasonFor(withSuccess("""
                {"errors": [{"type": "RATE_LIMITED", "message": "API rate limit exceeded"}]}
                """, MediaType.APPLICATION_JSON))).isEqualTo(Reason.RATE_LIMITED);
    }

    @Test
    void HTTP_상태로_오는_호출_한도_초과를_구분한다() {
        assertThat(reasonFor(withStatus(HttpStatus.TOO_MANY_REQUESTS))).isEqualTo(Reason.RATE_LIMITED);
    }

    @Test
    void 남은_호출이_없는_403은_호출_한도_초과로_본다() {
        assertThat(reasonFor(request -> {
            var response = withStatus(HttpStatus.FORBIDDEN).createResponse(request);
            response.getHeaders().set("x-ratelimit-remaining", "0");
            return response;
        })).isEqualTo(Reason.RATE_LIMITED);
    }

    @Test
    void 거부된_토큰을_구분한다() {
        assertThat(reasonFor(withStatus(HttpStatus.UNAUTHORIZED))).isEqualTo(Reason.NOT_AUTHORIZED);
    }

    @Test
    void 서버_오류와_연결_실패는_한_번_더_시도하고_조회_불가로_본다() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        server.expect(requestTo(URL)).andRespond(withException(new IOException("timeout")));

        assertThat(failure().reason()).isEqualTo(Reason.UNAVAILABLE);

        server.verify();
    }

    @Test
    void 다시_시도해서_성공하면_그_결과를_쓴다() {
        server.expect(requestTo(URL)).andRespond(withException(new IOException("timeout")));
        server.expect(requestTo(URL)).andRespond(withSuccess("""
                {"data": {"user": {
                  "login": "octocat", "name": null, "avatarUrl": "https://avatars.test/1",
                  "contributionsCollection": {
                    "totalCommitContributions": 5,
                    "totalPullRequestContributions": 0,
                    "totalPullRequestReviewContributions": 0,
                    "totalIssueContributions": 0,
                    "totalRepositoryContributions": 0,
                    "restrictedContributionsCount": 0,
                    "contributionCalendar": {"weeks": []}}}}}
                """, MediaType.APPLICATION_JSON));

        assertThat(client.fetch(LOGIN, FROM, TO).totals().commits()).isEqualTo(5);
    }

    @Test
    void 토큰이_없으면_GitHub를_호출하지_않는다() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer.bindTo(builder).build();
        client = createClient(builder, "");

        assertThat(failure().reason()).isEqualTo(Reason.NOT_AUTHORIZED);
    }

    private static GitHubContributionClient createClient(RestClient.Builder builder, String token) {
        var properties = new GitHubProperties(URI.create(URL), token);
        RestClient restClient = new GitHubClientConfig().gitHubRestClient(builder, properties);
        return new GitHubContributionClient(new GitHubGraphQlClient(restClient, properties));
    }

    private Reason reasonFor(ResponseCreator response) {
        server.expect(requestTo(URL)).andRespond(response);
        return failure().reason();
    }

    private GitHubApiException failure() {
        return catchThrowableOfType(GitHubApiException.class, () -> client.fetch(LOGIN, FROM, TO));
    }
}
