package com.gitsdaq.analysis;

import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.github.GitHubLogin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StockController {

    private final ContributionHistoryCache histories;

    public StockController(ContributionHistoryCache histories) {
        this.histories = histories;
    }

    @GetMapping("/api/stocks/{login}")
    public StockResponse stock(@PathVariable String login) {
        ContributionHistory history = histories.get(new GitHubLogin(login));
        StockAnalysis analysis = StockAnalyzer.analyze(history).orElse(null);
        return new StockResponse(history.profile(), analysis != null, analysis);
    }
}
