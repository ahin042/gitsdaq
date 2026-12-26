package com.gitsdaq.contribution;

import java.util.List;

// 한 번의 조회로 얻은 기간의 기여 기록. days는 날짜 오름차순이다
public record ContributionPeriod(GitHubProfile profile, ContributionTotals totals, List<DailyContribution> days) {

    public ContributionPeriod {
        days = List.copyOf(days);
    }
}
