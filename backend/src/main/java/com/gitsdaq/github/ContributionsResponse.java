package com.gitsdaq.github;

import java.time.LocalDate;
import java.util.List;

// GitHub GraphQL 응답의 data 모양 그대로의 구조
record ContributionsResponse(User user) {

    record User(String login, String name, String avatarUrl, Collection contributionsCollection) {
    }

    record Collection(
            int totalCommitContributions,
            int totalPullRequestContributions,
            int totalPullRequestReviewContributions,
            int totalIssueContributions,
            int totalRepositoryContributions,
            int restrictedContributionsCount,
            Calendar contributionCalendar) {
    }

    record Calendar(List<Week> weeks) {
    }

    record Week(List<Day> contributionDays) {
    }

    record Day(LocalDate date, int contributionCount) {
    }
}
