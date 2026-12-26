package com.gitsdaq.github;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("github")
public record GitHubProperties(URI graphqlUrl, String token) {

    public GitHubProperties {
        token = token == null ? "" : token.strip();
    }

    public boolean hasToken() {
        return !token.isEmpty();
    }

    // 로그에 토큰이 찍히지 않도록 값 대신 설정 여부만 보여준다
    @Override
    public String toString() {
        return "GitHubProperties[graphqlUrl=" + graphqlUrl + ", token=" + (hasToken() ? "설정됨" : "없음") + "]";
    }
}
