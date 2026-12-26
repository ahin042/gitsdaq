package com.gitsdaq.analysis;

import com.gitsdaq.stock.DailyPrice;
import com.gitsdaq.stock.PriceCalculator;
import com.gitsdaq.stock.WeeklyCandle;
import java.util.List;

// 비율은 모두 0.1이 10%다
// maxDrawdown은 고점에서 가장 크게 내린 비율, fromHighest는 최고가 대비 현재가 비율로 0 이하다
public record PriceStats(
        double current,
        double returnRate,
        double weekChangeRate,
        double highest,
        double lowest,
        double maxDrawdown,
        double fromHighest) {

    static PriceStats from(List<DailyPrice> prices, List<WeeklyCandle> candles) {
        double highest = prices.getFirst().price();
        double lowest = highest;
        double maxDrawdown = 0;
        for (DailyPrice day : prices) {
            highest = Math.max(highest, day.price());
            lowest = Math.min(lowest, day.price());
            maxDrawdown = Math.min(maxDrawdown, day.price() / highest - 1);
        }
        double current = prices.getLast().price();
        WeeklyCandle lastWeek = candles.getLast();
        return new PriceStats(
                current,
                current / PriceCalculator.START_PRICE - 1,
                lastWeek.close() / lastWeek.open() - 1,
                highest,
                lowest,
                maxDrawdown,
                current / highest - 1);
    }
}
