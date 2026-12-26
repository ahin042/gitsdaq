package com.gitsdaq.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.gitsdaq.stock.DailyPrice;
import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

class PriceStatsTest {

    private static final Offset<Double> TINY = within(1e-9);

    @Test
    void 최고_최저와_하락폭과_전주_대비를_구한다() {
        PriceStats stats = stats(10_000, 20_000, 8_000, 16_000, 16_000, 16_000, 16_000, 16_000, 12_000);

        assertThat(stats.current()).isEqualTo(12_000);
        assertThat(stats.returnRate()).isCloseTo(0.2, TINY);
        assertThat(stats.highest()).isEqualTo(20_000);
        assertThat(stats.lowest()).isEqualTo(8_000);
        // 20,000원에서 8,000원까지
        assertThat(stats.maxDrawdown()).isCloseTo(-0.6, TINY);
        assertThat(stats.fromHighest()).isCloseTo(-0.4, TINY);
        // 마지막 주는 직전 날 20,000원에서 시작한다
        assertThat(stats.weekChangeRate()).isCloseTo(-0.4, TINY);
    }

    @Test
    void 계속_오르기만_하면_하락폭은_0이다() {
        assertThat(stats(10_000, 11_000, 12_000).maxDrawdown()).isZero();
    }

    private static PriceStats stats(double... values) {
        List<DailyPrice> prices = IntStream.range(0, values.length)
                .mapToObj(i -> new DailyPrice(LocalDate.of(2026, 1, 1).plusDays(i), 1, 0, values[i]))
                .toList();
        return PriceStats.from(prices, WeeklyCandle.from(prices));
    }
}
