package com.gitsdaq.github;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.Test;

class GitHubPropertiesTest {

    private static final URI URL = URI.create("https://api.github.com/graphql");

    @Test
    void 문자열로_바꿔도_토큰이_드러나지_않는다() {
        var properties = new GitHubProperties(URL, "secret-value");

        assertThat(properties.toString()).doesNotContain("secret-value").contains("설정됨");
    }

    @Test
    void 토큰이_없거나_공백이면_없는_것으로_본다() {
        assertThat(new GitHubProperties(URL, null).hasToken()).isFalse();
        assertThat(new GitHubProperties(URL, "  \n").hasToken()).isFalse();
    }

    @Test
    void 토큰_앞뒤_공백은_제거한다() {
        assertThat(new GitHubProperties(URL, " secret-value\n").token()).isEqualTo("secret-value");
    }
}
