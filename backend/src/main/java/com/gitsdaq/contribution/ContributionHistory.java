package com.gitsdaq.contribution;

import java.time.LocalDate;
import java.util.List;

// GitHub 기여 달력과 같은 기간의 기록(days)과, 평균 계산에 쓰는 그 이전 기록(previousDays)
// hasEarlier는 previousDays보다 앞선 기여가 있는지 여부다
public record ContributionHistory(
        GitHubProfile profile,
        LocalDate from,
        LocalDate to,
        ContributionTotals totals,
        List<DailyContribution> days,
        List<DailyContribution> previousDays,
        boolean hasEarlier) {

    public ContributionHistory {
        days = List.copyOf(days);
        previousDays = List.copyOf(previousDays);
    }
}
