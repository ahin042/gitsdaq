package com.gitsdaq.contribution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.gitsdaq.github.EarlierContributionClient;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import com.gitsdaq.github.GitHubContributionClient;
import com.gitsdaq.github.GitHubLogin;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class ContributionHistoryServiceTest {

    private static final GitHubLogin LOGIN = new GitHubLogin("octocat");
    private static final GitHubProfile PROFILE = new GitHubProfile("octocat", "Octo", "https://avatars.test/1");

    private final GitHubContributionClient client = mock();
    private final EarlierContributionClient earlierClient = mock();

    @Test
    void 최근_1년과_이전_120일을_나눠_조회한다() {
        LocalDate today = LocalDate.of(2026, 12, 26);
        LocalDate from = LocalDate.of(2025, 12, 27);
        var recentTotals = new ContributionTotals(5, 4, 3, 2, 1, 6);
        var recentDay = new DailyContribution(today, 3);
        var previousDay = new DailyContribution(from.minusDays(1), 2);
        when(client.fetch(LOGIN, from, today))
                .thenReturn(new ContributionPeriod(PROFILE, recentTotals, List.of(recentDay)));
        when(client.fetch(LOGIN, from.minusDays(120), from.minusDays(1)))
                .thenReturn(new ContributionPeriod(
                        PROFILE, new ContributionTotals(9, 9, 9, 9, 9, 9), List.of(previousDay)));

        ContributionHistory history = serviceAt("2026-12-26T03:00:00Z").load(LOGIN);

        assertThat(history).isEqualTo(new ContributionHistory(
                PROFILE, from, today, recentTotals, List.of(recentDay), List.of(previousDay), false));
        verifyNoInteractions(earlierClient);
    }

    @Test
    void 오늘은_한국_날짜로_정한다() {
        when(client.fetch(eq(LOGIN), any(), any()))
                .thenReturn(new ContributionPeriod(PROFILE, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of()));

        ContributionHistory history = serviceAt("2026-12-26T15:30:00Z").load(LOGIN);

        assertThat(history.to()).isEqualTo(LocalDate.of(2026, 12, 27));
    }

    @Test
    void 이전_기간이_기여_없이_시작하면_더_앞선_기여가_있는지_확인한다() {
        LocalDate previousFrom = LocalDate.of(2025, 8, 29);
        when(client.fetch(eq(LOGIN), any(), any())).thenReturn(new ContributionPeriod(
                PROFILE, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of(new DailyContribution(previousFrom, 0))));
        when(earlierClient.existsBefore(LOGIN, previousFrom)).thenReturn(true);

        assertThat(serviceAt("2026-12-26T03:00:00Z").load(LOGIN).hasEarlier()).isTrue();
    }

    @Test
    void 이전_기간_조회가_실패하면_오류_종류를_그대로_전달한다() {
        LocalDate from = LocalDate.of(2025, 12, 27);
        when(client.fetch(eq(LOGIN), any(), any()))
                .thenReturn(new ContributionPeriod(PROFILE, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of()));
        when(client.fetch(LOGIN, from.minusDays(120), from.minusDays(1)))
                .thenThrow(new GitHubApiException(Reason.RATE_LIMITED, "한도 초과"));

        assertThatExceptionOfType(GitHubApiException.class)
                .isThrownBy(() -> serviceAt("2026-12-26T03:00:00Z").load(LOGIN))
                .satisfies(exception -> assertThat(exception.reason()).isEqualTo(Reason.RATE_LIMITED));
    }

    private ContributionHistoryService serviceAt(String instant) {
        ZoneId zone = new ClockConfig().clock().getZone();
        return new ContributionHistoryService(client, earlierClient, Clock.fixed(Instant.parse(instant), zone));
    }
}
