package com.gitsdaq.stock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 거래량(volume)은 그 주의 기여 수다
public record WeeklyCandle(
        LocalDate from, LocalDate to, double open, double high, double low, double close, int volume) {

    private static final int WEEK = 7;

    // 최근 날짜부터 7일씩 끊으므로 가장 오래된 주는 7일보다 짧을 수 있다
    public static List<WeeklyCandle> from(List<DailyPrice> prices) {
        List<WeeklyCandle> candles = new ArrayList<>();
        for (int end = prices.size(); end > 0; end -= WEEK) {
            int start = Math.max(0, end - WEEK);
            // 첫 주는 직전 날이 없어 첫날 주가를 시가로 쓴다
            double open = prices.get(Math.max(0, start - 1)).price();
            candles.add(of(open, prices.subList(start, end)));
        }
        Collections.reverse(candles);
        return List.copyOf(candles);
    }

    private static WeeklyCandle of(double open, List<DailyPrice> week) {
        double high = open;
        double low = open;
        int volume = 0;
        for (DailyPrice day : week) {
            high = Math.max(high, day.price());
            low = Math.min(low, day.price());
            volume += day.count();
        }
        return new WeeklyCandle(
                week.getFirst().date(), week.getLast().date(), open, high, low, week.getLast().price(), volume);
    }
}
