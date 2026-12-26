package com.gitsdaq.contribution;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContributionCalendarTest {

    @ParameterizedTest
    @CsvSource({
        "2026-12-20, 2025-12-21",
        "2026-12-23, 2025-12-21",
        "2026-12-26, 2025-12-21",
        "2026-12-27, 2025-12-28",
        "2028-03-01, 2027-02-28"
    })
    void 이번_주를_포함한_53주의_첫_일요일부터_센다(LocalDate today, LocalDate firstDay) {
        assertThat(ContributionCalendar.firstDay(today)).isEqualTo(firstDay);
    }
}
