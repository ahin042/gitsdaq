package com.gitsdaq.analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpinionTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    @ParameterizedTest
    @CsvSource({
        "1.5, STRONG_BUY",
        "1.4999, BUY",
        "0.2, BUY",
        "0.1999, HOLD",
        "0, HOLD",
        "-0.1999, HOLD",
        "-0.2, SELL",
        "-0.9, SELL"
    })
    void 수익률_경계에서_의견이_바뀐다(double returnRate, Opinion expected) {
        assertThat(Opinion.decide(0, null, TODAY, returnRate)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"29, STRONG_BUY", "30, SUSPENDED"})
    void 기여가_30일_없으면_수익률보다_먼저_거래정지가_된다(int idleDays, Opinion expected) {
        assertThat(Opinion.decide(idleDays, null, TODAY, 2)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"0, NEWLY_LISTED", "60, NEWLY_LISTED", "61, STRONG_BUY"})
    void 첫_기여_후_60일까지는_신규_상장이다(int daysAgo, Opinion expected) {
        assertThat(Opinion.decide(0, TODAY.minusDays(daysAgo), TODAY, 2)).isEqualTo(expected);
    }

    @Test
    void 신규_상장이어도_30일을_쉬면_거래정지다() {
        assertThat(Opinion.decide(30, TODAY.minusDays(40), TODAY, 0)).isEqualTo(Opinion.SUSPENDED);
    }
}
