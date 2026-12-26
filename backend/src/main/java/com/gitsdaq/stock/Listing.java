package com.gitsdaq.stock;

import com.gitsdaq.contribution.DailyContribution;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// priceStart: 주가가 10,000원으로 시작하는 날, averageStart: 평균 계산에 넣는 첫날
// newlyListed: 첫 기여가 표시 기간 안에 있는지 여부
public record Listing(LocalDate priceStart, LocalDate averageStart, boolean newlyListed) {

    // 기여가 한 번도 없었으면 비어 있다. hasEarlier는 previousDays보다 앞선 기여가 있는지 여부다
    public static Optional<Listing> find(
            List<DailyContribution> previousDays, List<DailyContribution> days, boolean hasEarlier) {
        LocalDate periodStart = days.getFirst().date();
        if (hasEarlier) {
            LocalDate averageStart = previousDays.isEmpty() ? periodStart : previousDays.getFirst().date();
            return Optional.of(new Listing(periodStart, averageStart, false));
        }
        Optional<LocalDate> previous = firstContribution(previousDays);
        if (previous.isPresent()) {
            return Optional.of(new Listing(periodStart, previous.get(), false));
        }
        return firstContribution(days).map(date -> new Listing(date, date, true));
    }

    private static Optional<LocalDate> firstContribution(List<DailyContribution> days) {
        return days.stream()
                .filter(day -> day.count() > 0)
                .map(DailyContribution::date)
                .findFirst();
    }
}
