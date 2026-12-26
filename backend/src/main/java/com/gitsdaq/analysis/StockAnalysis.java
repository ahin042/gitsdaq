package com.gitsdaq.analysis;

import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.stock.DailyPrice;
import com.gitsdaq.stock.MovingAverage;
import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.List;

// listedOn은 첫 기여가 최근 1년 안에 있을 때만 있고, 그 전이면 null이다
public record StockAnalysis(
        LocalDate from,
        LocalDate to,
        LocalDate listedOn,
        Opinion opinion,
        PriceStats price,
        ContributionStats contributions,
        ContributionTotals totals,
        MoveSection section,
        List<DailyPrice> prices,
        List<WeeklyCandle> candles,
        List<MovingAverage> movingAverages) {
}
