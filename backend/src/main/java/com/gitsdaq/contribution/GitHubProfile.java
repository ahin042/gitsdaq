package com.gitsdaq.contribution;

// name은 사용자가 정하지 않았으면 null이다
public record GitHubProfile(String login, String name, String avatarUrl) {
}
