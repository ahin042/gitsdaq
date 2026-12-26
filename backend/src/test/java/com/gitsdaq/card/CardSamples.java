package com.gitsdaq.card;

import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

// 카드 테스트에서 함께 쓰는 기여 기록
final class CardSamples {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 26);
    static final String AVATAR_URL = "https://avatars.githubusercontent.com/u/1?v=4";

    private CardSamples() {
    }

    // 최근 days일 동안 날마다 count회 기여한 계정
    static ContributionHistory history(String name, int days, int count, int restricted) {
        List<DailyContribution> contributions = IntStream.rangeClosed(1, days)
                .mapToObj(i -> new DailyContribution(TODAY.minusDays(days - i), count))
                .toList();
        return new ContributionHistory(
                new GitHubProfile("octocat", name, AVATAR_URL),
                TODAY.minusDays(days - 1), TODAY, new ContributionTotals(7, 0, 0, 0, 0, restricted),
                contributions, List.of(), false);
    }
}
