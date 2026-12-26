package com.gitsdaq.stock;

import static org.assertj.core.api.Assertions.assertThat;

import com.gitsdaq.stock.MovingAverage.Point;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MovingAverageTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    @Test
    void 날짜가_모자란_구간은_비워_둔다() {
        List<MovingAverage> averages = MovingAverage.allFrom(risingPrices(6));

        assertThat(averages).extracting(MovingAverage::days).containsExactly(5, 20, 60, 120);
        assertThat(averages.getFirst().points()).containsExactly(
                new Point(START.plusDays(4), 3), new Point(START.plusDays(5), 4));
        assertThat(averages.get(1).points()).isEmpty();
    }

    @Test
    void 기간을_꽉_채운_날부터_값이_나온다() {
        MovingAverage longest = MovingAverage.allFrom(risingPrices(120)).getLast();

        assertThat(longest.points()).containsExactly(new Point(START.plusDays(119), 60.5));
    }

    private static List<DailyPrice> risingPrices(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> new DailyPrice(START.plusDays(i), 1, 0, i + 1))
                .toList();
    }
}
