package com.gitsdaq.stock;

import com.gitsdaq.contribution.DailyContribution;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class PriceCalculator {

    public static final double START_PRICE = 10_000;
    private static final int AVERAGE_DAYS = 120;

    private PriceCalculator() {
    }

    public static List<DailyPrice> calculate(
            List<DailyContribution> previousDays, List<DailyContribution> days, Listing listing) {
        List<DailyContribution> history = Stream.concat(previousDays.stream(), days.stream())
                .filter(day -> !day.date().isBefore(listing.averageStart()))
                .toList();
        List<DailyPrice> prices = new ArrayList<>();
        double price = START_PRICE;
        int idleDays = 0;
        int windowSum = 0;

        for (int i = 0; i < history.size(); i++) {
            DailyContribution day = history.get(i);
            int count = day.count();
            int windowSize = Math.min(i, AVERAGE_DAYS);
            idleDays = count == 0 ? idleDays + 1 : 0;

            if (day.date().equals(listing.priceStart())) {
                prices.add(new DailyPrice(day.date(), count, 0, price));
            } else if (day.date().isAfter(listing.priceStart())) {
                double average = (double) windowSum / windowSize;
                double rate = ChangeRate.of(count, average) - IdlePenalty.of(idleDays);
                price *= 1 + rate;
                prices.add(new DailyPrice(day.date(), count, rate, price));
            }

            // 다음 날 평균에 당일을 넣고 120일보다 오래된 날은 뺀다
            windowSum += count;
            if (i >= AVERAGE_DAYS) {
                windowSum -= history.get(i - AVERAGE_DAYS).count();
            }
        }
        return List.copyOf(prices);
    }
}
