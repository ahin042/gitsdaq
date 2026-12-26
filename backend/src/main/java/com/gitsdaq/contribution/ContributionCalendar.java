package com.gitsdaq.contribution;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

// GitHub 프로필의 기여 달력과 같은 기간을 정한다
final class ContributionCalendar {

    private static final int WEEKS_BEFORE_THIS_WEEK = 52;

    private ContributionCalendar() {
    }

    // 달력은 일요일에 시작하는 53주라서 1년보다 최대 6일 길다
    static LocalDate firstDay(LocalDate today) {
        return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).minusWeeks(WEEKS_BEFORE_THIS_WEEK);
    }
}
