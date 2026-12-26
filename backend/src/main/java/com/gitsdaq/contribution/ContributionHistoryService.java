package com.gitsdaq.contribution;

import com.gitsdaq.github.EarlierContributionClient;
import com.gitsdaq.github.GitHubContributionClient;
import com.gitsdaq.github.GitHubLogin;
import com.gitsdaq.github.ProfileCalendarClient;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class ContributionHistoryService {

    static final int AVERAGE_DAYS = 120;
    private static final int PROFILE_CALENDAR_SECONDS = 5;

    private record Earlier(List<DailyContribution> days, boolean hasEarlier) {
    }

    private final GitHubContributionClient client;
    private final EarlierContributionClient earlierClient;
    private final ProfileCalendarClient profileCalendarClient;
    private final Clock clock;
    private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();

    public ContributionHistoryService(
            GitHubContributionClient client,
            EarlierContributionClient earlierClient,
            ProfileCalendarClient profileCalendarClient,
            Clock clock) {
        this.client = client;
        this.earlierClient = earlierClient;
        this.profileCalendarClient = profileCalendarClient;
        this.clock = clock;
    }

    // 달력 기간과 그 이전 120일을 동시에 조회한다
    public ContributionHistory load(GitHubLogin login) {
        LocalDate to = LocalDate.now(clock);
        LocalDate from = ContributionCalendar.firstDay(to);
        CompletableFuture<Earlier> earlierTask = CompletableFuture.supplyAsync(() -> loadEarlier(login, from), executor);
        // 프로필과 같은 숫자를 보여주되, 달력이 늦어지면 기다리지 않고 API 값을 쓴다
        CompletableFuture<Map<LocalDate, Integer>> profileCounts = CompletableFuture
                .supplyAsync(() -> profileCalendarClient.counts(login), executor)
                .completeOnTimeout(Map.of(), PROFILE_CALENDAR_SECONDS, TimeUnit.SECONDS);
        ContributionPeriod recent = loadCalendar(login, from, to).withCounts(join(profileCounts));
        Earlier earlier = join(earlierTask);
        return new ContributionHistory(
                recent.profile(), from, to, recent.totals(), recent.days(), earlier.days(), earlier.hasEarlier());
    }

    // 한 번에 1년까지만 조회할 수 있어 1년을 넘는 앞쪽 며칠은 따로 조회해 합친다
    private ContributionPeriod loadCalendar(GitHubLogin login, LocalDate from, LocalDate to) {
        LocalDate yearStart = to.minusYears(1).plusDays(1);
        if (!from.isBefore(yearStart)) {
            return client.fetch(login, from, to);
        }
        CompletableFuture<ContributionPeriod> firstDays = CompletableFuture.supplyAsync(
                () -> client.fetch(login, from, yearStart.minusDays(1)), executor);
        ContributionPeriod year = client.fetch(login, yearStart, to);
        return join(firstDays).followedBy(year);
    }

    private Earlier loadEarlier(GitHubLogin login, LocalDate from) {
        LocalDate previousFrom = from.minusDays(AVERAGE_DAYS);
        ContributionPeriod previous = client.fetch(login, previousFrom, from.minusDays(1));
        boolean hasEarlier = !startsWithContribution(previous) && earlierClient.existsBefore(login, previousFrom);
        return new Earlier(previous.days(), hasEarlier);
    }

    // 다른 스레드에서 난 오류도 원래 종류 그대로 던져야 알맞은 응답으로 바뀐다
    private static <T> T join(CompletableFuture<T> task) {
        try {
            return task.join();
        } catch (CompletionException exception) {
            if (exception.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw exception;
        }
    }

    // 첫날부터 기여가 있으면 그 이전 기록은 계산에 영향이 없어 조회하지 않는다
    private static boolean startsWithContribution(ContributionPeriod period) {
        return !period.days().isEmpty() && period.days().getFirst().count() > 0;
    }
}
