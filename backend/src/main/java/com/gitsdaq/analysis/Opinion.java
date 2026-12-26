package com.gitsdaq.analysis;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum Opinion {
    SUSPENDED,
    NEWLY_LISTED,
    STRONG_BUY,
    BUY,
    HOLD,
    SELL;

    private static final int SUSPENDED_IDLE_DAYS = 30;
    private static final int NEWLY_LISTED_DAYS = 60;

    // 위에서부터 먼저 맞는 의견으로 정한다. listedOn은 표시 기간 전에 상장했으면 null이다
    static Opinion decide(int idleDays, LocalDate listedOn, LocalDate today, double returnRate) {
        if (idleDays >= SUSPENDED_IDLE_DAYS) {
            return SUSPENDED;
        }
        if (listedOn != null && ChronoUnit.DAYS.between(listedOn, today) <= NEWLY_LISTED_DAYS) {
            return NEWLY_LISTED;
        }
        if (returnRate >= 1.5) {
            return STRONG_BUY;
        }
        if (returnRate >= 0.2) {
            return BUY;
        }
        return returnRate > -0.2 ? HOLD : SELL;
    }
}
