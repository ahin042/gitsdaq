package com.gitsdaq.github;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class EarlierContributionClientTest {

    private static final String URL = "https://github.test/graphql";
    private static final GitHubLogin LOGIN = new GitHubLogin("octocat");
    private static final LocalDate DATE = LocalDate.of(2025, 8, 29);

    private MockRestServiceServer server;
    private EarlierContributionClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        var properties = new GitHubProperties(URI.create(URL), "test-token");
        client = new EarlierContributionClient(new GitHubGraphQlClient(
                new GitHubClientConfig().gitHubRestClient(builder, properties), properties));
    }

    @Test
    void 기준일_전날까지만_연도별로_확인한다() {
        respondYears("2026, 2025, 2024");
        server.expect(requestTo(URL))
                .andExpect(jsonPath("$.query").value(allOf(
                        containsString("y2025: contributionsCollection("
                                + "from: \"2025-01-01T00:00:00Z\", to: \"2025-08-28T23:59:59Z\")"),
                        containsString("y2024: contributionsCollection("
                                + "from: \"2024-01-01T00:00:00Z\", to: \"2024-12-31T23:59:59Z\")"),
                        not(containsString("y2026")))))
                .andRespond(withSuccess(totals(0, 3), MediaType.APPLICATION_JSON));

        assertThat(client.existsBefore(LOGIN, DATE)).isTrue();
        server.verify();
    }

    @Test
    void 연도는_있어도_기여가_없으면_없다고_본다() {
        respondYears("2025, 2024");
        server.expect(requestTo(URL)).andRespond(withSuccess(totals(0, 0), MediaType.APPLICATION_JSON));

        assertThat(client.existsBefore(LOGIN, DATE)).isFalse();
    }

    @Test
    void 기준일_이후_연도뿐이면_더_조회하지_않는다() {
        respondYears("2026");

        assertThat(client.existsBefore(LOGIN, DATE)).isFalse();
        server.verify();
    }

    private void respondYears(String years) {
        server.expect(requestTo(URL)).andRespond(withSuccess(
                "{\"data\": {\"user\": {\"contributionsCollection\": {\"contributionYears\": [" + years + "]}}}}",
                MediaType.APPLICATION_JSON));
    }

    private static String totals(int in2025, int in2024) {
        return """
                {"data": {"user": {
                  "y2025": {"contributionCalendar": {"totalContributions": %d}},
                  "y2024": {"contributionCalendar": {"totalContributions": %d}}}}}
                """.formatted(in2025, in2024);
    }
}
