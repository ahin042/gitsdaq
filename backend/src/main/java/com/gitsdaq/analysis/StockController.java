package com.gitsdaq.analysis;

import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.github.GitHubLogin;
import com.gitsdaq.web.CdnCache;
import java.time.Duration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StockController {

    private static final String CDN_KEEP = CdnCache.keep(Duration.ofMinutes(10));

    private final ContributionHistoryCache histories;

    public StockController(ContributionHistoryCache histories) {
        this.histories = histories;
    }

    @GetMapping("/api/stocks/{login}")
    public ResponseEntity<StockResponse> stock(@PathVariable String login) {
        ContributionHistory history = histories.get(new GitHubLogin(login));
        StockAnalysis analysis = StockAnalyzer.analyze(history).orElse(null);
        return ResponseEntity.ok()
                .header(CdnCache.HEADER, CDN_KEEP)
                .body(new StockResponse(history.profile(), analysis != null, analysis));
    }
}
