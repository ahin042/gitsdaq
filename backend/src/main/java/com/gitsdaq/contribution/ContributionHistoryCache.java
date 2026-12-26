package com.gitsdaq.contribution;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.gitsdaq.github.GitHubLogin;
import java.time.Duration;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ContributionHistoryCache {

    private static final Duration KEEP = Duration.ofMinutes(30);
    private static final int MAX_USERS = 1_000;

    private final ContributionHistoryService service;
    private final Cache<String, ContributionHistory> histories = Caffeine.newBuilder()
            .expireAfterWrite(KEEP)
            .maximumSize(MAX_USERS)
            .build();

    public ContributionHistoryCache(ContributionHistoryService service) {
        this.service = service;
    }

    // GitHub 아이디는 대소문자를 구분하지 않는다. 조회에 실패하면 저장하지 않는다
    public ContributionHistory get(GitHubLogin login) {
        String key = login.value().toLowerCase(Locale.ROOT);
        return histories.get(key, ignored -> service.load(login));
    }
}
