package com.gitsdaq.contribution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import com.gitsdaq.github.GitHubLogin;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ContributionHistoryCacheTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 26);
    private static final ContributionHistory HISTORY = new ContributionHistory(
            new GitHubProfile("octocat", null, "https://avatars.test/1"),
            DAY, DAY, new ContributionTotals(0, 0, 0, 0, 0, 0), List.of(), List.of(), false);

    private final ContributionHistoryService service = mock();
    private final ContributionHistoryCache cache = new ContributionHistoryCache(service);

    @Test
    void 대소문자만_다른_아이디는_한_번만_조회한다() {
        when(service.load(any())).thenReturn(HISTORY);

        assertThat(cache.get(new GitHubLogin("octocat"))).isSameAs(HISTORY);
        assertThat(cache.get(new GitHubLogin("OctoCat"))).isSameAs(HISTORY);

        verify(service, times(1)).load(any());
    }

    @Test
    void 실패한_조회는_저장하지_않는다() {
        when(service.load(any()))
                .thenThrow(new GitHubApiException(Reason.UNAVAILABLE, "실패"))
                .thenReturn(HISTORY);

        assertThatThrownBy(() -> cache.get(new GitHubLogin("octocat"))).isInstanceOf(GitHubApiException.class);
        assertThat(cache.get(new GitHubLogin("octocat"))).isSameAs(HISTORY);
    }
}
