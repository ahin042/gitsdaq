package com.gitsdaq.stock;

import static org.assertj.core.api.Assertions.assertThat;

import com.gitsdaq.contribution.DailyContribution;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ListingTest {

    private static final LocalDate PREVIOUS_START = LocalDate.of(2026, 1, 1);
    private static final LocalDate PERIOD_START = LocalDate.of(2026, 1, 4);

    @Test
    void 표시_기간에_처음_기여했으면_그날_상장한다() {
        assertThat(Listing.find(previous(0, 0, 0), period(0, 0, 5, 1), false))
                .contains(new Listing(PERIOD_START.plusDays(2), PERIOD_START.plusDays(2), true));
    }

    @Test
    void 이전_기간에_처음_기여했으면_표시_기간_첫날부터_주가를_만든다() {
        assertThat(Listing.find(previous(0, 2, 0), period(1, 0), false))
                .contains(new Listing(PERIOD_START, PREVIOUS_START.plusDays(1), false));
    }

    @Test
    void 더_오래된_기여가_있으면_이전_기간을_모두_평균에_넣는다() {
        assertThat(Listing.find(previous(0, 0, 0), period(0, 3), true))
                .contains(new Listing(PERIOD_START, PREVIOUS_START, false));
    }

    @Test
    void 기여가_한_번도_없으면_상장하지_않는다() {
        assertThat(Listing.find(previous(0, 0, 0), period(0, 0), false)).isEmpty();
    }

    private static List<DailyContribution> previous(int... counts) {
        return days(PREVIOUS_START, counts);
    }

    private static List<DailyContribution> period(int... counts) {
        return days(PERIOD_START, counts);
    }

    private static List<DailyContribution> days(LocalDate start, int... counts) {
        return IntStream.range(0, counts.length)
                .mapToObj(i -> new DailyContribution(start.plusDays(i), counts[i]))
                .toList();
    }
}
