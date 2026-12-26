package com.gitsdaq.stock;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class WeeklyCandleTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    @Test
    void 최근_날짜부터_7일씩_끊는다() {
        List<WeeklyCandle> candles = WeeklyCandle.from(prices(10, 12, 11, 15, 9, 13, 14, 16, 20));

        assertThat(candles).containsExactly(
                new WeeklyCandle(START, START.plusDays(1), 10, 12, 10, 12, 2),
                new WeeklyCandle(START.plusDays(2), START.plusDays(8), 12, 20, 9, 20, 7));
    }

    @Test
    void 고가와_저가에는_시가도_넣는다() {
        WeeklyCandle last = WeeklyCandle.from(prices(30, 20, 21, 22, 23, 24, 25, 26)).getLast();

        assertThat(last.open()).isEqualTo(30);
        assertThat(last.high()).isEqualTo(30);
        assertThat(last.low()).isEqualTo(20);
    }

    @Test
    void 상장한_날_하루만_있어도_주봉을_만든다() {
        assertThat(WeeklyCandle.from(prices(10)))
                .containsExactly(new WeeklyCandle(START, START, 10, 10, 10, 10, 1));
    }

    private static List<DailyPrice> prices(double... values) {
        return IntStream.range(0, values.length)
                .mapToObj(i -> new DailyPrice(START.plusDays(i), 1, 0, values[i]))
                .toList();
    }
}
