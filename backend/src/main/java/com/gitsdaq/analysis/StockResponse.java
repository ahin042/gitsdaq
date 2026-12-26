package com.gitsdaq.analysis;

import com.gitsdaq.contribution.GitHubProfile;

// 상장 전이면 listed가 false이고 analysis는 null이다
public record StockResponse(GitHubProfile profile, boolean listed, StockAnalysis analysis) {
}
