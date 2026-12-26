package com.gitsdaq.github;

import com.gitsdaq.github.GitHubApiException.Reason;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EarlierContributionClient {

    private static final String YEARS_QUERY = """
            query($login: String!) {
              user(login: $login) {
                contributionsCollection {
                  contributionYears
                }
              }
            }
            """;

    record YearsResponse(YearsUser user) {
    }

    record YearsUser(YearsCollection contributionsCollection) {
    }

    record YearsCollection(List<Integer> contributionYears) {
    }

    // 연도마다 y2024 같은 별칭으로 받는다
    record TotalsResponse(Map<String, YearCollection> user) {
    }

    record YearCollection(YearCalendar contributionCalendar) {
    }

    record YearCalendar(int totalContributions) {
    }

    private final GitHubGraphQlClient graphQl;

    public EarlierContributionClient(GitHubGraphQlClient graphQl) {
        this.graphQl = graphQl;
    }

    // date보다 앞선 날에 기여가 한 번이라도 있었는지 확인한다
    public boolean existsBefore(GitHubLogin login, LocalDate date) {
        LocalDate lastDay = date.minusDays(1);
        List<Integer> years = years(login).stream().filter(year -> year <= lastDay.getYear()).toList();
        if (years.isEmpty()) {
            return false;
        }
        // 연도 목록에는 기여가 없는 해가 있을 수 있어 실제 기여 수로 판단한다
        TotalsResponse response = graphQl.query(
                totalsQuery(years, lastDay), Map.of("login", login.value()), TotalsResponse.class);
        return requireUser(response.user()).values().stream()
                .anyMatch(year -> year.contributionCalendar().totalContributions() > 0);
    }

    private List<Integer> years(GitHubLogin login) {
        YearsResponse response = graphQl.query(YEARS_QUERY, Map.of("login", login.value()), YearsResponse.class);
        return requireUser(response.user()).contributionsCollection().contributionYears();
    }

    private static String totalsQuery(List<Integer> years, LocalDate lastDay) {
        String fields = years.stream().map(year -> yearField(year, lastDay)).collect(Collectors.joining("\n"));
        return """
                query($login: String!) {
                  user(login: $login) {
                %s
                  }
                }
                """.formatted(fields);
    }

    private static String yearField(int year, LocalDate lastDay) {
        LocalDate end = LocalDate.of(year, 12, 31);
        LocalDate to = end.isAfter(lastDay) ? lastDay : end;
        return "    y%d: contributionsCollection(from: \"%d-01-01T00:00:00Z\", to: \"%sT23:59:59Z\") "
                .formatted(year, year, to) + "{ contributionCalendar { totalContributions } }";
    }

    private static <T> T requireUser(T user) {
        if (user == null) {
            throw new GitHubApiException(Reason.USER_NOT_FOUND, "GitHub 사용자를 찾을 수 없습니다.");
        }
        return user;
    }
}
