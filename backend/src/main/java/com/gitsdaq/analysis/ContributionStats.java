package com.gitsdaq.analysis;

import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.stock.DailyPrice;
import java.util.List;

// currentIdleDays는 마지막 날까지 이어지고 있는 미기여 일수다
public record ContributionStats(
        int total,
        int days,
        int activeDays,
        double dailyAverage,
        int longestStreak,
        int longestIdleDays,
        int currentIdleDays,
        DailyContribution bestDay) {

    static ContributionStats from(List<DailyPrice> prices) {
        int total = 0;
        int activeDays = 0;
        int streak = 0;
        int longestStreak = 0;
        int idleDays = 0;
        int longestIdleDays = 0;
        DailyPrice best = prices.getFirst();

        for (DailyPrice day : prices) {
            total += day.count();
            if (day.count() > 0) {
                activeDays++;
                streak++;
                idleDays = 0;
            } else {
                streak = 0;
                idleDays++;
            }
            longestStreak = Math.max(longestStreak, streak);
            longestIdleDays = Math.max(longestIdleDays, idleDays);
            if (day.count() > best.count()) {
                best = day;
            }
        }
        return new ContributionStats(
                total, prices.size(), activeDays, (double) total / prices.size(),
                longestStreak, longestIdleDays, idleDays, new DailyContribution(best.date(), best.count()));
    }
}
