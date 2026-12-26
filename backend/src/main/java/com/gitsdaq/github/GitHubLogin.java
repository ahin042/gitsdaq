package com.gitsdaq.github;

import com.gitsdaq.github.GitHubApiException.Reason;
import java.util.regex.Pattern;

public record GitHubLogin(String value) {

    // 영문, 숫자, 하이픈으로 최대 39자이고 하이픈으로 시작할 수 없다
    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9][A-Za-z0-9-]{0,38}");

    public GitHubLogin {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new GitHubApiException(Reason.INVALID_LOGIN, "GitHub 아이디 형식이 아닙니다.");
        }
    }
}
