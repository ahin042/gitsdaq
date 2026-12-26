package com.gitsdaq.web;

import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gitsdaq.contribution.ContributionController;
import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import com.gitsdaq.github.GitHubLogin;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContributionController.class)
class ContributionApiTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ContributionHistoryCache histories;

    @Test
    void 기여_기록을_JSON으로_응답한다() throws Exception {
        LocalDate day = LocalDate.of(2026, 12, 26);
        when(histories.get(new GitHubLogin("octocat"))).thenReturn(new ContributionHistory(
                new GitHubProfile("octocat", "Octo", "https://avatars.test/1"),
                day, day, new ContributionTotals(5, 4, 3, 2, 1, 6),
                List.of(new DailyContribution(day, 7)), List.of(), false));

        mvc.perform(get("/api/users/octocat/contributions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.login").value("octocat"))
                .andExpect(jsonPath("$.to").value("2026-12-26"))
                .andExpect(jsonPath("$.totals.pullRequests").value(4))
                .andExpect(jsonPath("$.days[0].date").value("2026-12-26"))
                .andExpect(jsonPath("$.days[0].count").value(7));
    }

    @Test
    void 아이디_형식이_틀리면_400을_응답한다() throws Exception {
        mvc.perform(get("/api/users/-bad_id/contributions"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_LOGIN"));
    }

    @ParameterizedTest
    @CsvSource({"USER_NOT_FOUND, 404", "RATE_LIMITED, 429", "NOT_AUTHORIZED, 503", "UNAVAILABLE, 502"})
    void 조회_실패를_상태_코드로_구분한다(Reason reason, int expected) throws Exception {
        when(histories.get(any())).thenThrow(new GitHubApiException(reason, "내부 상세 내용"));

        mvc.perform(get("/api/users/octocat/contributions"))
                .andExpect(status().is(expected))
                .andExpect(jsonPath("$.code").value(reason.name()))
                .andExpect(jsonPath("$.message").value(not("내부 상세 내용")));
    }
}
