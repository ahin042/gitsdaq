package com.gitsdaq.github;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// GitHub API는 PR 리뷰 일부를 빼고 세어 프로필보다 적게 나올 때가 있어 프로필의 기여 달력을 직접 읽는다
@Component
public class ProfileCalendarClient {

    private static final Logger log = LoggerFactory.getLogger(ProfileCalendarClient.class);

    private static final String URL = "https://github.com/users/{login}/contributions";
    private static final Pattern DAY_CELL = Pattern.compile("<td\\b[^>]*\\bdata-date=[^>]*>");
    private static final Pattern DATE = Pattern.compile("\\bdata-date=\"([0-9-]+)\"");
    private static final Pattern ID = Pattern.compile("\\bid=\"([^\"]+)\"");
    // 날짜 칸의 기여 수는 "12 contributions on December 21st."처럼 도움말에만 적혀 있다
    private static final Pattern TOOLTIP = Pattern.compile(
            "<tool-tip\\b[^>]*\\bfor=\"([^\"]+)\"[^>]*>\\s*(No|[0-9,]+) contributions? on ");

    private final RestClient restClient;

    public ProfileCalendarClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    // 공식 API가 아니라 언제든 바뀔 수 있으므로 읽지 못하면 비워 두고 API 값을 쓰게 한다
    public Map<LocalDate, Integer> counts(GitHubLogin login) {
        try {
            String html = restClient.get()
                    .uri(URL, login.value())
                    .header("X-Requested-With", "XMLHttpRequest")
                    .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                    .retrieve()
                    .body(String.class);
            return parse(html == null ? "" : html);
        } catch (RuntimeException e) {
            log.warn("프로필의 기여 달력을 읽지 못했습니다: {}", e.getMessage());
            return Map.of();
        }
    }

    private static Map<LocalDate, Integer> parse(String html) {
        Map<String, Integer> countsById = new HashMap<>();
        Matcher tooltip = TOOLTIP.matcher(html);
        while (tooltip.find()) {
            String count = tooltip.group(2);
            countsById.put(tooltip.group(1), "No".equals(count) ? 0 : Integer.parseInt(count.replace(",", "")));
        }
        Map<LocalDate, Integer> counts = new HashMap<>();
        Matcher cell = DAY_CELL.matcher(html);
        while (cell.find()) {
            Integer count = countsById.get(attribute(ID, cell.group()));
            // 일부만 읽으면 합계가 틀어지므로 하나라도 모르면 모두 쓰지 않는다
            if (count == null) {
                throw new IllegalStateException("기여 수를 찾을 수 없는 날이 있습니다.");
            }
            counts.put(LocalDate.parse(attribute(DATE, cell.group())), count);
        }
        if (counts.isEmpty()) {
            throw new IllegalStateException("날짜 칸이 없습니다.");
        }
        return counts;
    }

    private static String attribute(Pattern pattern, String tag) {
        Matcher matcher = pattern.matcher(tag);
        return matcher.find() ? matcher.group(1) : "";
    }
}
