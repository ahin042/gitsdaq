package com.gitsdaq.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.gitsdaq.analysis.MoveSection.Type;
import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MoveSectionTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    // 5주 구간은 100→150(+50%), 110→60(약 -45%) 두 개다
    private static final List<WeeklyCandle> CANDLES = candles(100, 110, 120, 130, 140, 150, 60);

    @Test
    void 수익률이_플러스면_가장_크게_오른_구간을_고른다() {
        MoveSection section = MoveSection.find(CANDLES, Opinion.BUY, 0.3);

        assertThat(section.type()).isEqualTo(Type.SURGE);
        assertThat(section.from()).isEqualTo(START);
        assertThat(section.to()).isEqualTo(START.plusDays(34));
        assertThat(section.startPrice()).isEqualTo(100);
        assertThat(section.endPrice()).isEqualTo(150);
        assertThat(section.changeRate()).isCloseTo(0.5, within(1e-9));
        assertThat(section.candles()).hasSize(5);
    }

    @Test
    void 수익률이_마이너스면_가장_크게_내린_구간을_고른다() {
        MoveSection section = MoveSection.find(CANDLES, Opinion.SELL, -0.4);

        assertThat(section.type()).isEqualTo(Type.PLUNGE);
        assertThat(section.startPrice()).isEqualTo(110);
        assertThat(section.endPrice()).isEqualTo(60);
    }

    @Test
    void 보유면_방향과_상관없이_가장_크게_움직인_구간을_고른다() {
        List<WeeklyCandle> fallsMore = candles(100, 101, 102, 103, 104, 105, 40);

        MoveSection section = MoveSection.find(fallsMore, Opinion.HOLD, 0.1);

        assertThat(section.type()).isEqualTo(Type.SWING);
        assertThat(section.changeRate()).isNegative();
    }

    @Test
    void 다섯_주가_안_되면_있는_만큼만_쓴다() {
        MoveSection section = MoveSection.find(candles(100, 110, 120), Opinion.NEWLY_LISTED, 0.2);

        assertThat(section.candles()).hasSize(2);
        assertThat(section.changeRate()).isCloseTo(0.2, within(1e-9));
    }

    // 값 사이마다 한 주씩 만든다
    private static List<WeeklyCandle> candles(double... values) {
        return IntStream.range(0, values.length - 1)
                .mapToObj(i -> new WeeklyCandle(
                        START.plusWeeks(i), START.plusWeeks(i).plusDays(6), values[i],
                        Math.max(values[i], values[i + 1]), Math.min(values[i], values[i + 1]), values[i + 1], 1))
                .toList();
    }
}
