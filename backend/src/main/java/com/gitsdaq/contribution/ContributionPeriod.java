package com.gitsdaq.contribution;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// 한 번의 조회로 얻은 기간의 기여 기록. days는 날짜 오름차순이다
public record ContributionPeriod(GitHubProfile profile, ContributionTotals totals, List<DailyContribution> days) {

    public ContributionPeriod {
        days = List.copyOf(days);
    }

    // 바로 뒤에 이어지는 기간을 합친다
    ContributionPeriod followedBy(ContributionPeriod next) {
        return new ContributionPeriod(
                next.profile, totals.plus(next.totals), Stream.concat(days.stream(), next.days.stream()).toList());
    }

    // 주어진 날짜의 기여 수만 바꾸고 나머지는 그대로 둔다
    ContributionPeriod withCounts(Map<LocalDate, Integer> counts) {
        return new ContributionPeriod(profile, totals, days.stream()
                .map(day -> new DailyContribution(day.date(), counts.getOrDefault(day.date(), day.count())))
                .toList());
    }
}
