package com.gitsdaq.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.gitsdaq.contribution.DailyContribution;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

class PriceCalculatorTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final Offset<Double> TINY = within(1e-9);

    @Test
    void 첫날은_만원이고_변동률은_당일을_뺀_평균으로_구한다() {
        List<DailyPrice> prices = listedOnFirstDay(4, 4, 2);

        assertThat(prices.get(0).price()).isEqualTo(10_000);
        assertThat(prices.get(0).changeRate()).isZero();
        // 평균 4, 당일 4
        assertThat(prices.get(1).changeRate()).isCloseTo(0, TINY);
        // 평균 4, 당일 2: (2 - 4) / 5 * 0.03
        assertThat(prices.get(2).changeRate()).isCloseTo(-0.012, TINY);
        assertThat(prices.get(2).price()).isCloseTo(9_880, within(1e-6));
    }

    @Test
    void 하루_상승폭은_4_5퍼센트를_넘지_않는다() {
        assertThat(listedOnFirstDay(1, 100).get(1).changeRate()).isCloseTo(0.045, TINY);
    }

    @Test
    void 기여_없는_3일째부터_추가로_내리고_다시_기여하면_멈춘다() {
        List<DailyPrice> prices = listedOnFirstDay(1, 0, 0, 0, 0, 1);

        // 평균 1, 1/2, 1/3, 1/4에서 기여가 없을 때
        assertThat(prices.get(1).changeRate()).isCloseTo(-0.5 * 0.03, TINY);
        assertThat(prices.get(2).changeRate()).isCloseTo(-(1 / 3.0) * 0.03, TINY);
        assertThat(prices.get(3).changeRate()).isCloseTo(-0.25 * 0.03 - 0.008, TINY);
        assertThat(prices.get(4).changeRate()).isCloseTo(-0.2 * 0.03 - 0.008, TINY);
        assertThat(prices.get(5).changeRate()).isPositive();
    }

    @Test
    void 평균에는_직전_120일만_넣는다() {
        int[] counts = new int[122];
        Arrays.fill(counts, 1);
        counts[0] = 1_000;

        DailyPrice last = listedOnFirstDay(counts).getLast();

        // 첫날의 1,000회는 121일 전이라 평균이 1이 된다
        assertThat(last.changeRate()).isCloseTo(0, TINY);
    }

    @Test
    void 상장일_이전은_주가와_평균에_넣지_않는다() {
        LocalDate listed = START.plusDays(2);

        List<DailyPrice> prices = PriceCalculator.calculate(
                List.of(), days(START, 0, 0, 3, 3), new Listing(listed, listed, true));

        assertThat(prices).extracting(DailyPrice::date).containsExactly(listed, listed.plusDays(1));
        assertThat(prices.get(1).changeRate()).isCloseTo(0, TINY);
    }

    @Test
    void 이전_기간은_평균과_연속_미기여에만_쓰고_주가에는_넣지_않는다() {
        LocalDate priceStart = START.plusDays(3);

        List<DailyPrice> prices = PriceCalculator.calculate(
                days(START, 4, 0, 0), days(priceStart, 0, 0), new Listing(priceStart, START, false));

        assertThat(prices).extracting(DailyPrice::date).containsExactly(priceStart, priceStart.plusDays(1));
        assertThat(prices.get(0).price()).isEqualTo(10_000);
        // 평균 1, 기여 없는 4일째
        assertThat(prices.get(1).changeRate()).isCloseTo(-0.5 * 0.03 - 0.008, TINY);
    }

    private static List<DailyPrice> listedOnFirstDay(int... counts) {
        return PriceCalculator.calculate(List.of(), days(START, counts), new Listing(START, START, true));
    }

    private static List<DailyContribution> days(LocalDate start, int... counts) {
        return IntStream.range(0, counts.length)
                .mapToObj(i -> new DailyContribution(start.plusDays(i), counts[i]))
                .toList();
    }
}
