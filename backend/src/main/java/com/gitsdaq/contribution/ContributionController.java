package com.gitsdaq.contribution;

import com.gitsdaq.github.GitHubLogin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContributionController {

    private final ContributionHistoryCache histories;

    public ContributionController(ContributionHistoryCache histories) {
        this.histories = histories;
    }

    @GetMapping("/api/users/{login}/contributions")
    public ContributionHistory contributions(@PathVariable String login) {
        return histories.get(new GitHubLogin(login));
    }
}
