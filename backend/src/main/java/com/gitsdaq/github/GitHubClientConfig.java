package com.gitsdaq.github;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(GitHubProperties.class)
public class GitHubClientConfig {

    private static final Logger log = LoggerFactory.getLogger(GitHubClientConfig.class);

    @Bean
    RestClient gitHubRestClient(RestClient.Builder builder, GitHubProperties properties) {
        builder.baseUrl(properties.graphqlUrl())
                .defaultHeader(HttpHeaders.USER_AGENT, "gitsdaq");
        if (properties.hasToken()) {
            builder.defaultHeaders(headers -> headers.setBearerAuth(properties.token()));
        } else {
            log.warn("환경 변수 GITHUB_TOKEN이 없어 GitHub 데이터를 조회할 수 없습니다.");
        }
        return builder.build();
    }
}
