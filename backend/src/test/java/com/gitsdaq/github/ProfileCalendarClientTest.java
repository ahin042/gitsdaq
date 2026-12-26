package com.gitsdaq.github;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

class ProfileCalendarClientTest {

    private static final String URL = "https://github.com/users/octocat/contributions";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final ProfileCalendarClient client = new ProfileCalendarClient(builder);

    @Test
    void 날짜별_기여_수를_읽는다() {
        String html = day("2026-12-24", "day-0", "No contributions on December 24th.")
                + day("2026-12-25", "day-1", "1 contribution on December 25th.")
                + day("2026-12-26", "day-2", "1,204 contributions on December 26th.");

        assertThat(countsFor(withSuccess(html, MediaType.TEXT_HTML))).isEqualTo(Map.of(
                LocalDate.of(2026, 12, 24), 0,
                LocalDate.of(2026, 12, 25), 1,
                LocalDate.of(2026, 12, 26), 1204));
    }

    @Test
    void 하루라도_기여_수를_모르면_모두_쓰지_않는다() {
        String html = day("2026-12-25", "day-1", "1 contribution on December 25th.")
                + day("2026-12-26", "day-2", "기여 3회");

        assertThat(countsFor(withSuccess(html, MediaType.TEXT_HTML))).isEmpty();
    }

    @Test
    void 달력이_없거나_조회에_실패하면_비워_둔다() {
        assertThat(countsFor(withSuccess("<html></html>", MediaType.TEXT_HTML))).isEmpty();
        assertThat(countsFor(withStatus(HttpStatus.TOO_MANY_REQUESTS))).isEmpty();
        assertThat(countsFor(withException(new IOException("timeout")))).isEmpty();
    }

    private Map<LocalDate, Integer> countsFor(ResponseCreator response) {
        server.reset();
        server.expect(requestTo(URL))
                .andExpect(header("X-Requested-With", "XMLHttpRequest"))
                .andRespond(response);
        return client.counts(new GitHubLogin("octocat"));
    }

    private static String day(String date, String id, String tooltip) {
        return """
                <td tabindex="0" data-date="%s" id="%s" data-level="1" class="ContributionCalendar-day"></td>
                <tool-tip id="tooltip-%s" for="%s" class="sr-only">%s</tool-tip>
                """.formatted(date, id, id, id, tooltip);
    }
}
