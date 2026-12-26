package com.gitsdaq.contribution;

import com.gitsdaq.github.EarlierContributionClient;
import com.gitsdaq.github.GitHubContributionClient;
import com.gitsdaq.github.GitHubLogin;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class ContributionHistoryService {

    static final int AVERAGE_DAYS = 120;

    private final GitHubContributionClient client;
    private final EarlierContributionClient earlierClient;
    private final Clock clock;

    public ContributionHistoryService(
            GitHubContributionClient client, EarlierContributionClient earlierClient, Clock clock) {
        this.client = client;
        this.earlierClient = earlierClient;
        this.clock = clock;
    }

    // 한 번에 1년까지만 조회할 수 있어 최근 1년과 그 이전 120일을 나눠 조회한다
    public ContributionHistory load(GitHubLogin login) {
        LocalDate to = LocalDate.now(clock);
        LocalDate from = to.minusYears(1).plusDays(1);
        ContributionPeriod recent = client.fetch(login, from, to);
        LocalDate previousFrom = from.minusDays(AVERAGE_DAYS);
        ContributionPeriod previous = client.fetch(login, previousFrom, from.minusDays(1));
        boolean hasEarlier = !startsWithContribution(previous) && earlierClient.existsBefore(login, previousFrom);
        return new ContributionHistory(
                recent.profile(), from, to, recent.totals(), recent.days(), previous.days(), hasEarlier);
    }

    // 첫날부터 기여가 있으면 그 이전 기록은 계산에 영향이 없어 조회하지 않는다
    private static boolean startsWithContribution(ContributionPeriod period) {
        return !period.days().isEmpty() && period.days().getFirst().count() > 0;
    }
}
