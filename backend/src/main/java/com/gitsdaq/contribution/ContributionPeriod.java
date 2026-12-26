package com.gitsdaq.contribution;

import java.util.List;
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
}
