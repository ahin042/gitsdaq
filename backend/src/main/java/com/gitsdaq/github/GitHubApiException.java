package com.gitsdaq.github;

public class GitHubApiException extends RuntimeException {

    public enum Reason {
        INVALID_LOGIN,
        USER_NOT_FOUND,
        RATE_LIMITED,
        // 토큰이 없거나 거부된 경우
        NOT_AUTHORIZED,
        UNAVAILABLE
    }

    private final Reason reason;

    public GitHubApiException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public GitHubApiException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
