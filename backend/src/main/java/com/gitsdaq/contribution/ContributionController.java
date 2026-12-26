package com.gitsdaq.contribution;

import com.gitsdaq.github.GitHubLogin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContributionController {

    private final ContributionHistoryService service;

    public ContributionController(ContributionHistoryService service) {
        this.service = service;
    }

    @GetMapping("/api/users/{login}/contributions")
    public ContributionHistory contributions(@PathVariable String login) {
        return service.load(new GitHubLogin(login));
    }
}
