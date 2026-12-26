package com.gitsdaq.card;

import static com.gitsdaq.card.CardText.count;
import static com.gitsdaq.card.CardText.number;

import com.gitsdaq.analysis.StockAnalysis;
import com.gitsdaq.stock.MovingAverage;
import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 494x236 크기의 차트 상자. 왼쪽 위 모서리가 (0, 0)이다
final class CardChart {

    private static final double LEFT = 14;
    private static final double RIGHT = 480;
    private static final double TOP = 56;
    private static final double BOTTOM = 192;
    private static final int GRID_LINES = 4;

    private static final double BODY_RATIO = 0.67;
    private static final double MAX_BODY_WIDTH = 28;
    private static final double MIN_BODY_HEIGHT = 1.5;

    private static final double LABEL_SIZE = 12;
    private static final int MAX_MONTHS = 6;
    private static final int[] LEGEND_X = {14, 58, 109, 161};

    private final StockAnalysis analysis;
    private final CardTheme theme;
    private final List<WeeklyCandle> candles;
    private final double slot;
    private final double highest;
    private final double lowest;

    private CardChart(StockAnalysis analysis, CardTheme theme) {
        this.analysis = analysis;
        this.theme = theme;
        this.candles = analysis.candles();
        this.slot = (RIGHT - LEFT) / candles.size();
        this.highest = candles.stream().mapToDouble(WeeklyCandle::high).max().orElseThrow();
        this.lowest = candles.stream().mapToDouble(WeeklyCandle::low).min().orElseThrow();
    }

    static String draw(StockAnalysis analysis, CardTheme theme) {
        CardChart chart = new CardChart(analysis, theme);
        return """
                <rect x="0.5" y="0.5" width="493" height="235" fill="none" stroke="%s"/>
                """.formatted(theme.chartBorder)
                + chart.grid() + chart.averages() + chart.candles() + chart.legend() + chart.prices() + chart.months();
    }

    private String grid() {
        StringBuilder svg = new StringBuilder();
        for (int i = 0; i < GRID_LINES; i++) {
            String y = number(TOP + (BOTTOM - TOP) * i / (GRID_LINES - 1));
            svg.append("<path d=\"M14 %sH480\" stroke=\"%s\"/>\n".formatted(y, theme.grid));
        }
        return svg.toString();
    }

    // 날마다 계산한 이동평균에서 각 주의 마지막 날 값만 골라 캔들 위치에 맞춘다
    private String averages() {
        StringBuilder svg = new StringBuilder();
        for (int i = 0; i < analysis.movingAverages().size(); i++) {
            Map<LocalDate, Double> values = analysis.movingAverages().get(i).points().stream()
                    .collect(Collectors.toMap(MovingAverage.Point::date, MovingAverage.Point::value));
            List<String> points = new ArrayList<>();
            for (int week = 0; week < candles.size(); week++) {
                Double value = values.get(candles.get(week).to());
                if (value != null) {
                    points.add(number(centerX(week)) + "," + number(y(value)));
                }
            }
            if (points.size() > 1) {
                svg.append("<polyline points=\"%s\" fill=\"none\" stroke=\"%s\" stroke-linejoin=\"round\"/>\n"
                        .formatted(String.join(" ", points), theme.averages.get(i)));
            }
        }
        return svg.toString();
    }

    private String candles() {
        StringBuilder svg = new StringBuilder();
        double width = Math.min(slot * BODY_RATIO, MAX_BODY_WIDTH);
        for (int week = 0; week < candles.size(); week++) {
            WeeklyCandle candle = candles.get(week);
            String color = candle.close() >= candle.open() ? theme.up : theme.down;
            double x = centerX(week);
            double top = y(Math.max(candle.open(), candle.close()));
            double height = Math.max(y(Math.min(candle.open(), candle.close())) - top, MIN_BODY_HEIGHT);
            svg.append("<path d=\"M%s %sV%s\" stroke=\"%s\"/>".formatted(
                    number(x), number(y(candle.high())), number(y(candle.low())), color));
            svg.append("<rect x=\"%s\" y=\"%s\" width=\"%s\" height=\"%s\" fill=\"%s\"/>\n".formatted(
                    number(x - width / 2), number(top), number(width), number(height), color));
        }
        return svg.toString();
    }

    private String legend() {
        StringBuilder svg = new StringBuilder();
        for (int i = 0; i < analysis.movingAverages().size(); i++) {
            int x = LEGEND_X[i];
            svg.append("<rect x=\"%d\" y=\"15.5\" width=\"8\" height=\"8\" fill=\"%s\"/>".formatted(
                    x, theme.averages.get(i)));
            svg.append(label(x + 13, 23.6, "start", theme.muted, analysis.movingAverages().get(i).days() + "일"));
        }
        return svg.toString();
    }

    private String prices() {
        String high = priceLabel(weekOf(highest, true), 50.6, theme.up, "최고 " + count(highest) + "원");
        // 상장 첫날처럼 움직임이 없으면 최고와 최저가 같아 하나만 쓴다
        if (highest == lowest) {
            return high;
        }
        return high + priceLabel(weekOf(lowest, false), 207.6, theme.down, "최저 " + count(lowest) + "원");
    }

    // 캔들 왼쪽에 두고, 자리가 모자라면 캔들에서 오른쪽으로 쓴다
    private String priceLabel(int week, double y, String color, String text) {
        double end = centerX(week) - 9;
        if (end - CardText.width(text, LABEL_SIZE) >= LEFT) {
            return label(end, y, "end", color, text);
        }
        return label(Math.max(LEFT, centerX(week) - 4), y, "start", color, text);
    }

    // 달이 바뀌는 첫 주에 표시하고, 많으면 한 달씩 건너뛴다
    private String months() {
        List<Integer> weeks = new ArrayList<>();
        for (int week = 0; week < candles.size(); week++) {
            if (week == 0 || monthOf(week) != monthOf(week - 1)) {
                weeks.add(week);
            }
        }
        // 첫 주 바로 다음에 달이 바뀌면 글자가 겹쳐 첫 주는 뺀다
        if (weeks.size() > 1 && weeks.get(1) == 1) {
            weeks.removeFirst();
        }
        int step = weeks.size() > MAX_MONTHS ? 2 : 1;
        StringBuilder svg = new StringBuilder();
        for (int i = 0; i < weeks.size(); i += step) {
            int week = weeks.get(i);
            svg.append(label(centerX(week), 225.6, "middle", theme.muted, monthOf(week) + "월"));
        }
        return svg.toString();
    }

    private static String label(double x, double y, String anchor, String color, String text) {
        return "<text x=\"%s\" y=\"%s\" font-size=\"12\" text-anchor=\"%s\" fill=\"%s\">%s</text>\n".formatted(
                number(x), number(y), anchor, color, text);
    }

    private int weekOf(double price, boolean high) {
        for (int week = 0; week < candles.size(); week++) {
            WeeklyCandle candle = candles.get(week);
            if ((high ? candle.high() : candle.low()) == price) {
                return week;
            }
        }
        throw new IllegalArgumentException("차트에 없는 가격입니다.");
    }

    private int monthOf(int week) {
        return candles.get(week).from().getMonthValue();
    }

    private double centerX(int week) {
        return LEFT + slot * (week + 0.5);
    }

    private double y(double price) {
        if (highest == lowest) {
            return (TOP + BOTTOM) / 2;
        }
        return TOP + (highest - price) / (highest - lowest) * (BOTTOM - TOP);
    }
}
