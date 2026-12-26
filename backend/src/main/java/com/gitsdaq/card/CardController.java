package com.gitsdaq.card;

import com.gitsdaq.analysis.StockAnalysis;
import com.gitsdaq.analysis.StockAnalyzer;
import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubLogin;
import com.gitsdaq.web.CdnCache;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardController {

    private static final Logger log = LoggerFactory.getLogger(CardController.class);

    private static final MediaType SVG = new MediaType("image", "svg+xml", StandardCharsets.UTF_8);
    private static final CacheControl KEEP = CacheControl.maxAge(Duration.ofMinutes(30)).cachePublic();
    // README를 보는 사람이 서버가 켜지기를 기다리지 않게 한다
    private static final String CDN_KEEP = CdnCache.keep(Duration.ofMinutes(30), Duration.ofDays(7));
    // 안내 카드가 오래 남지 않도록 볼 때마다 다시 확인하게 한다
    private static final CacheControl RECHECK = CacheControl.noCache();

    private final ContributionHistoryCache histories;
    private final AvatarClient avatars;

    public CardController(ContributionHistoryCache histories, AvatarClient avatars) {
        this.histories = histories;
        this.avatars = avatars;
    }

    // 오류 상태로 응답하면 README에 깨진 그림이 나오므로 늘 200과 SVG로 응답한다
    @GetMapping("/card/{login}")
    public ResponseEntity<String> card(
            @PathVariable String login, @RequestParam(name = "theme", required = false) String themeName) {
        CardTheme theme = CardTheme.from(themeName);
        try {
            ContributionHistory history = histories.get(new GitHubLogin(login));
            GitHubProfile profile = history.profile();
            Optional<StockAnalysis> analysis = StockAnalyzer.analyze(history);
            if (analysis.isEmpty()) {
                return respond(RECHECK, MessageCard.draw(
                        "아직 상장 전입니다", "첫 커밋을 올리면 그날 10,000원으로 상장합니다.", theme));
            }
            String card = StockCard.draw(profile, analysis.get(), avatars.dataUri(profile.avatarUrl()), theme);
            return svg(KEEP).header(CdnCache.HEADER, CDN_KEEP).body(card);
        } catch (GitHubApiException e) {
            log.warn("카드를 만들지 못했습니다. {}: {}", e.reason(), e.getMessage());
            return respond(RECHECK, errorCard(e, theme));
        } catch (RuntimeException e) {
            log.error("카드를 만드는 중 오류가 났습니다.", e);
            return respond(RECHECK, MessageCard.draw("카드를 만들지 못했습니다", "잠시 후 다시 확인해 주세요.", theme));
        }
    }

    private static String errorCard(GitHubApiException e, CardTheme theme) {
        return switch (e.reason()) {
            case INVALID_LOGIN -> MessageCard.draw(
                    "아이디를 확인해 주세요", "카드 주소에 있는 GitHub 아이디의 형식이 올바르지 않습니다.", theme);
            case USER_NOT_FOUND -> MessageCard.draw(
                    "없는 아이디입니다", "카드 주소에 있는 GitHub 아이디를 확인해 주세요.", theme);
            case RATE_LIMITED -> MessageCard.draw(
                    "지금 조회가 많습니다", "잠시 후 다시 확인해 주세요.", theme);
            case NOT_AUTHORIZED, UNAVAILABLE -> MessageCard.draw(
                    "지금은 주가를 불러올 수 없습니다", "잠시 후 다시 확인해 주세요.", theme);
        };
    }

    private static ResponseEntity<String> respond(CacheControl cacheControl, String svg) {
        return svg(cacheControl).body(svg);
    }

    // 주소로 직접 열어도 카드 안에서 다른 자원을 불러오거나 실행하지 못하게 한다
    private static ResponseEntity.BodyBuilder svg(CacheControl cacheControl) {
        return ResponseEntity.ok()
                .contentType(SVG)
                .cacheControl(cacheControl)
                .header("Content-Security-Policy", "default-src 'none'; img-src data:")
                .header("X-Content-Type-Options", "nosniff");
    }
}
