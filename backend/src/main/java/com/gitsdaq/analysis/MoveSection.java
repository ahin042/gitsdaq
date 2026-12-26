package com.gitsdaq.analysis;

import com.gitsdaq.stock.WeeklyCandle;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

// 연속 5주 가운데 가장 크게 움직인 구간
public record MoveSection(
        Type type,
        LocalDate from,
        LocalDate to,
        double startPrice,
        double endPrice,
        double changeRate,
        List<WeeklyCandle> candles) {

    public enum Type {
        SURGE,
        PLUNGE,
        SWING
    }

    private static final int WEEKS = 5;

    static MoveSection find(List<WeeklyCandle> candles, Opinion opinion, double returnRate) {
        Type type = typeOf(opinion, returnRate);
        int size = Math.min(WEEKS, candles.size());
        Comparator<MoveSection> byChange = Comparator.comparingDouble(MoveSection::changeRate);
        Comparator<MoveSection> order = switch (type) {
            case SURGE -> byChange;
            case PLUNGE -> byChange.reversed();
            case SWING -> Comparator.comparingDouble(section -> Math.abs(section.changeRate()));
        };
        return IntStream.rangeClosed(0, candles.size() - size)
                .mapToObj(start -> of(type, candles.subList(start, start + size)))
                .max(order)
                .orElseThrow();
    }

    private static Type typeOf(Opinion opinion, double returnRate) {
        if (opinion == Opinion.HOLD || returnRate == 0) {
            return Type.SWING;
        }
        return returnRate > 0 ? Type.SURGE : Type.PLUNGE;
    }

    private static MoveSection of(Type type, List<WeeklyCandle> candles) {
        WeeklyCandle first = candles.getFirst();
        WeeklyCandle last = candles.getLast();
        return new MoveSection(
                type, first.from(), last.to(), first.open(), last.close(),
                last.close() / first.open() - 1, List.copyOf(candles));
    }
}
