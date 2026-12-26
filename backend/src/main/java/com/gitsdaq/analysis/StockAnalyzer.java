package com.gitsdaq.analysis;

import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.stock.DailyPrice;
import com.gitsdaq.stock.Listing;
import com.gitsdaq.stock.MovingAverage;
import com.gitsdaq.stock.PriceCalculator;
import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class StockAnalyzer {

    private StockAnalyzer() {
    }

    // 기여가 한 번도 없는 계정은 상장 전이라 비어 있다
    public static Optional<StockAnalysis> analyze(ContributionHistory history) {
        return Listing.find(history.previousDays(), history.days(), history.hasEarlier())
                .map(listing -> analyze(history, listing));
    }

    private static StockAnalysis analyze(ContributionHistory history, Listing listing) {
        List<DailyPrice> prices = PriceCalculator.calculate(history.previousDays(), history.days(), listing);
        List<WeeklyCandle> candles = WeeklyCandle.from(prices);
        PriceStats price = PriceStats.from(prices, candles);
        ContributionStats contributions = ContributionStats.from(prices);
        LocalDate listedOn = listing.newlyListed() ? listing.priceStart() : null;
        LocalDate today = prices.getLast().date();
        Opinion opinion = Opinion.decide(
                contributions.currentIdleDays(), listedOn, today, price.returnRate());
        return new StockAnalysis(
                listing.priceStart(), today, listedOn, opinion, price, contributions, history.totals(),
                MoveSection.find(candles, opinion, price.returnRate()),
                prices, candles, MovingAverage.allFrom(prices));
    }
}
