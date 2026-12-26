package com.gitsdaq.stock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record MovingAverage(int days, List<Point> points) {

    private static final List<Integer> PERIODS = List.of(5, 20, 60, 120);

    public record Point(LocalDate date, double value) {
    }

    public static List<MovingAverage> allFrom(List<DailyPrice> prices) {
        return PERIODS.stream().map(days -> of(days, prices)).toList();
    }

    // 날짜가 모자란 앞부분은 값을 만들지 않는다
    private static MovingAverage of(int days, List<DailyPrice> prices) {
        List<Point> points = new ArrayList<>();
        double sum = 0;
        for (int i = 0; i < prices.size(); i++) {
            sum += prices.get(i).price();
            if (i >= days) {
                sum -= prices.get(i - days).price();
            }
            if (i >= days - 1) {
                points.add(new Point(prices.get(i).date(), sum / days));
            }
        }
        return new MovingAverage(days, List.copyOf(points));
    }
}
