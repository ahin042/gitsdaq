package com.gitsdaq.analysis;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StockController.class)
class StockApiTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ContributionHistoryCache histories;

    @Test
    void 상장한_계정의_분석_결과를_응답한다() throws Exception {
        when(histories.get(any())).thenReturn(history(0, 2));

        mvc.perform(get("/api/stocks/octocat"))
                .andExpect(status().isOk())
                .andExpect(header().string("Vercel-CDN-Cache-Control", "max-age=600"))
                .andExpect(jsonPath("$.profile.login").value("octocat"))
                .andExpect(jsonPath("$.listed").value(true))
                .andExpect(jsonPath("$.analysis.listedOn").value("2026-12-26"))
                .andExpect(jsonPath("$.analysis.opinion").value("NEWLY_LISTED"))
                .andExpect(jsonPath("$.analysis.price.current").value(10_000))
                .andExpect(jsonPath("$.analysis.contributions.total").value(2))
                .andExpect(jsonPath("$.analysis.totals.commits").value(2))
                .andExpect(jsonPath("$.analysis.section.type").value("SWING"))
                .andExpect(jsonPath("$.analysis.candles.length()").value(1))
                .andExpect(jsonPath("$.analysis.movingAverages[0].days").value(5));
    }

    @Test
    void 기여가_없는_계정은_상장_전으로_응답한다() throws Exception {
        when(histories.get(any())).thenReturn(history(0, 0));

        mvc.perform(get("/api/stocks/octocat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listed").value(false))
                .andExpect(jsonPath("$.analysis").isEmpty());
    }

    @Test
    void 없는_사용자는_404로_응답한다() throws Exception {
        when(histories.get(any())).thenThrow(new GitHubApiException(Reason.USER_NOT_FOUND, "없음"));

        mvc.perform(get("/api/stocks/octocat"))
                .andExpect(status().isNotFound())
                .andExpect(header().doesNotExist("Vercel-CDN-Cache-Control"))
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    private static ContributionHistory history(int yesterday, int today) {
        List<DailyContribution> days = List.of(
                new DailyContribution(TODAY.minusDays(1), yesterday), new DailyContribution(TODAY, today));
        return new ContributionHistory(
                new GitHubProfile("octocat", null, "https://avatars.test/1"),
                TODAY.minusDays(1), TODAY, new ContributionTotals(2, 0, 0, 0, 0, 0), days, List.of(), false);
    }
}
