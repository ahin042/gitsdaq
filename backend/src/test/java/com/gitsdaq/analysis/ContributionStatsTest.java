package com.gitsdaq.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.stock.DailyPrice;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ContributionStatsTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    @Test
    void 연속_기여와_쉰_기간과_최고_기록을_센다() {
        ContributionStats stats = ContributionStats.from(days(1, 2, 9, 0, 0, 0, 4, 9, 0, 0));

        assertThat(stats).isEqualTo(new ContributionStats(
                25, 10, 5, 2.5, 3, 3, 2, new DailyContribution(START.plusDays(2), 9)));
    }

    @Test
    void 오늘_기여했으면_쉬고_있는_날은_없다() {
        assertThat(ContributionStats.from(days(0, 0, 1)).currentIdleDays()).isZero();
    }

    private static List<DailyPrice> days(int... counts) {
        return IntStream.range(0, counts.length)
                .mapToObj(i -> new DailyPrice(START.plusDays(i), counts[i], 0, 10_000))
                .toList();
    }
}
