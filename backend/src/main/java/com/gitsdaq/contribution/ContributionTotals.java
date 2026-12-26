package com.gitsdaq.contribution;

// restricted는 비공개 저장소의 기여 수로, GitHub가 종류를 알려주지 않는다
public record ContributionTotals(
        int commits, int pullRequests, int reviews, int issues, int repositories, int restricted) {

    ContributionTotals plus(ContributionTotals other) {
        return new ContributionTotals(
                commits + other.commits,
                pullRequests + other.pullRequests,
                reviews + other.reviews,
                issues + other.issues,
                repositories + other.repositories,
                restricted + other.restricted);
    }
}
