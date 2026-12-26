package com.gitsdaq.contribution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.gitsdaq.github.EarlierContributionClient;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import com.gitsdaq.github.GitHubContributionClient;
import com.gitsdaq.github.GitHubLogin;
import com.gitsdaq.github.ProfileCalendarClient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ContributionHistoryServiceTest {

    private static final GitHubLogin LOGIN = new GitHubLogin("octocat");
    private static final GitHubProfile PROFILE = new GitHubProfile("octocat", "Octo", "https://avatars.test/1");

    private final GitHubContributionClient client = mock();
    private final EarlierContributionClient earlierClient = mock();
    private final ProfileCalendarClient profileCalendarClient = mock();

    @Test
    void 달력_기간과_이전_120일을_나눠_조회한다() {
        LocalDate today = LocalDate.of(2026, 12, 26);
        LocalDate from = LocalDate.of(2025, 12, 21);
        LocalDate yearStart = LocalDate.of(2025, 12, 27);
        var firstDay = new DailyContribution(from, 7);
        var recentDay = new DailyContribution(today, 3);
        var previousDay = new DailyContribution(from.minusDays(1), 2);
        when(client.fetch(LOGIN, from, yearStart.minusDays(1)))
                .thenReturn(new ContributionPeriod(
                        PROFILE, new ContributionTotals(1, 1, 1, 1, 1, 2), List.of(firstDay)));
        when(client.fetch(LOGIN, yearStart, today))
                .thenReturn(new ContributionPeriod(
                        PROFILE, new ContributionTotals(5, 4, 3, 2, 1, 6), List.of(recentDay)));
        when(client.fetch(LOGIN, from.minusDays(120), from.minusDays(1)))
                .thenReturn(new ContributionPeriod(
                        PROFILE, new ContributionTotals(9, 9, 9, 9, 9, 9), List.of(previousDay)));

        ContributionHistory history = serviceAt("2026-12-26T03:00:00Z").load(LOGIN);

        assertThat(history).isEqualTo(new ContributionHistory(
                PROFILE, from, today, new ContributionTotals(6, 5, 4, 3, 2, 8),
                List.of(firstDay, recentDay), List.of(previousDay), false));
        verifyNoInteractions(earlierClient);
    }

    @Test
    void 프로필_달력에_있는_날은_그_숫자를_쓴다() {
        LocalDate today = LocalDate.of(2026, 12, 27);
        var totals = new ContributionTotals(5, 0, 0, 0, 0, 0);
        when(client.fetch(eq(LOGIN), any(), any()))
                .thenReturn(new ContributionPeriod(PROFILE, totals, List.of(
                        new DailyContribution(today.minusDays(1), 3), new DailyContribution(today, 2))));
        when(profileCalendarClient.counts(LOGIN)).thenReturn(Map.of(
                today.minusDays(400), 9, today.minusDays(1), 4));

        ContributionHistory history = serviceAt("2026-12-27T03:00:00Z").load(LOGIN);

        assertThat(history.days()).containsExactly(
                new DailyContribution(today.minusDays(1), 4), new DailyContribution(today, 2));
        assertThat(history.totals()).isEqualTo(totals);
    }

    @Test
    void 일요일에는_달력이_1년_안에_들어가_한_번만_조회한다() {
        LocalDate sunday = LocalDate.of(2026, 12, 27);
        LocalDate from = LocalDate.of(2025, 12, 28);
        when(client.fetch(eq(LOGIN), any(), any()))
                .thenReturn(new ContributionPeriod(PROFILE, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of()));

        assertThat(serviceAt("2026-12-27T03:00:00Z").load(LOGIN).from()).isEqualTo(from);

        verify(client).fetch(LOGIN, from, sunday);
        verify(client).fetch(LOGIN, from.minusDays(120), from.minusDays(1));
        verifyNoMoreInteractions(client);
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
        LocalDate previousFrom = LocalDate.of(2025, 8, 23);
        when(client.fetch(eq(LOGIN), any(), any())).thenReturn(new ContributionPeriod(
                PROFILE, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of(new DailyContribution(previousFrom, 0))));
        when(earlierClient.existsBefore(LOGIN, previousFrom)).thenReturn(true);

        assertThat(serviceAt("2026-12-26T03:00:00Z").load(LOGIN).hasEarlier()).isTrue();
    }

    @Test
    void 이전_기간_조회가_실패하면_오류_종류를_그대로_전달한다() {
        LocalDate from = LocalDate.of(2025, 12, 21);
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
        return new ContributionHistoryService(client, earlierClient, profileCalendarClient, Clock.fixed(Instant.parse(instant), zone));
    }
}
