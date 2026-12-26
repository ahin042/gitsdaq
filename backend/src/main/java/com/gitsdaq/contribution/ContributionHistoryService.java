package com.gitsdaq.contribution;

import com.gitsdaq.github.GitHubContributionClient;
import com.gitsdaq.github.GitHubLogin;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class ContributionHistoryService {

    static final int AVERAGE_DAYS = 120;

    private final GitHubContributionClient client;
    private final Clock clock;

    public ContributionHistoryService(GitHubContributionClient client, Clock clock) {
        this.client = client;
        this.clock = clock;
    }

    // 한 번에 1년까지만 조회할 수 있어 최근 1년과 그 이전 120일을 나눠 조회한다
    public ContributionHistory load(GitHubLogin login) {
        LocalDate to = LocalDate.now(clock);
        LocalDate from = to.minusYears(1).plusDays(1);
        ContributionPeriod recent = client.fetch(login, from, to);
        ContributionPeriod previous = client.fetch(login, from.minusDays(AVERAGE_DAYS), from.minusDays(1));
        return new ContributionHistory(
                recent.profile(), from, to, recent.totals(), recent.days(), previous.days());
    }
}
