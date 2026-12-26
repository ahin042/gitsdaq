package com.gitsdaq.card;

import static com.gitsdaq.card.CardText.count;
import static com.gitsdaq.card.CardText.escape;
import static com.gitsdaq.card.CardText.fit;

import com.gitsdaq.analysis.Opinion;
import com.gitsdaq.analysis.StockAnalysis;
import com.gitsdaq.contribution.GitHubProfile;
import java.util.Locale;
import java.util.Optional;

// README에 붙이는 560x446 카드. 외부 파일 없이 SVG 하나로 완성한다
final class StockCard {

    // README에서는 글꼴 파일을 불러올 수 없어 보는 사람의 기기에 있는 글꼴을 쓴다
    static final String FONT = "Inter, 'Noto Sans KR', -apple-system, BlinkMacSystemFont, 'Apple SD Gothic Neo', "
            + "'Segoe UI', 'Malgun Gothic', sans-serif";

    private static final double NAME_WIDTH = 270;

    private StockCard() {
    }

    // 프로필 사진(data URI)이 없으면 기본 그림을 넣는다
    static String draw(GitHubProfile profile, StockAnalysis analysis, Optional<String> avatar, CardTheme theme) {
        String name = profile.name() == null || profile.name().isBlank() ? profile.login() : profile.name().strip();
        double change = analysis.price().weekChangeRate();
        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="560" height="446" viewBox="0 0 560 446" \
                role="img" font-family="%s">
                <title>%s</title>
                <rect x="0.5" y="0.5" width="559" height="445" fill="%s" stroke="%s"/>
                """.formatted(FONT, escape(title(name, analysis)), theme.background, CardTheme.BORDER)
                + avatar.map(StockCard::photo).orElseGet(() -> figure(theme))
                + text(110, 60.8, 22, 700, "start", theme.text, fit(name, 22, NAME_WIDTH))
                + text(110, 85, 14, 400, "start", theme.muted, fit("@" + profile.login(), 14, NAME_WIDTH))
                + text(526, 60.8, 22, 700, "end", theme.text, count(analysis.price().current()) + "원")
                + text(526, 85, 14, 600, "end", changeColor(change, theme), changeText(change))
                + "<g transform=\"translate(34 114)\">\n" + CardChart.draw(analysis, theme) + "</g>\n"
                + summary(analysis, theme)
                + "</svg>\n";
    }

    private static String title(String name, StockAnalysis analysis) {
        return "%s의 Gitsdaq 현재가 %s원, 투자의견 %s".formatted(
                name, count(analysis.price().current()), labelOf(analysis.opinion()));
    }

    private static String photo(String dataUri) {
        return """
                <clipPath id="avatar"><circle cx="64" cy="64" r="30"/></clipPath>
                <image x="34" y="34" width="60" height="60" href="%s" clip-path="url(#avatar)"/>
                """.formatted(escape(dataUri));
    }

    private static String figure(CardTheme theme) {
        return """
                <clipPath id="avatar"><circle cx="64" cy="64" r="30"/></clipPath>
                <g clip-path="url(#avatar)"><rect x="34" y="34" width="60" height="60" fill="%1$s"/>\
                <circle cx="64" cy="57" r="10" fill="%2$s"/><ellipse cx="64" cy="84" rx="18" ry="13" fill="%2$s"/></g>
                """.formatted(theme.avatarBackground, theme.avatarFigure);
    }

    // 화면에 보이는 자릿수에서 0이면 오르내림 표시를 하지 않는다
    private static String changeText(double rate) {
        String percent = String.format(Locale.ROOT, "%.2f%%", Math.abs(rate) * 100);
        String mark = isFlat(rate) ? "" : rate > 0 ? "▲ " : "▼ ";
        return mark + percent + " 전주 대비";
    }

    private static String changeColor(double rate, CardTheme theme) {
        if (isFlat(rate)) {
            return theme.muted;
        }
        return rate > 0 ? theme.up : theme.down;
    }

    private static boolean isFlat(double rate) {
        return Math.abs(rate) < 0.00005;
    }

    private static String summary(StockAnalysis analysis, CardTheme theme) {
        boolean listedThisYear = analysis.listedOn() != null
                && analysis.listedOn().getYear() == analysis.to().getYear();
        // 비공개 기여는 종류를 알 수 없어 커밋 수가 실제보다 적게 나오므로 하루 최고로 바꿔 쓴다
        boolean commitsKnown = analysis.totals().restricted() == 0;
        return column(0, theme.text, count(analysis.contributions().total()) + "회",
                        listedThisYear ? "올해 기여" : "1년 기여", theme)
                + column(1, theme.text,
                        count(commitsKnown
                                ? analysis.totals().commits() : analysis.contributions().bestDay().count()) + "회",
                        commitsKnown ? "커밋" : "하루 최고", theme)
                + column(2, theme.text, count(analysis.candles().getLast().volume()) + "회", "이번 주 기여", theme)
                + column(3, opinionColor(analysis.opinion(), theme), labelOf(analysis.opinion()), "투자의견", theme);
    }

    private static String column(int index, String color, String value, String label, CardTheme theme) {
        double x = 95.5 + 123 * index;
        return text(x, 387.5, 18, 700, "middle", color, value) + text(x, 408.6, 13, 400, "middle", theme.muted, label);
    }

    static String text(double x, double y, int size, int weight, String anchor, String color, String text) {
        return "<text x=\"%s\" y=\"%s\" font-size=\"%d\" font-weight=\"%d\" text-anchor=\"%s\" fill=\"%s\">%s</text>\n"
                .formatted(CardText.number(x), CardText.number(y), size, weight, anchor, color, escape(text));
    }

    private static String opinionColor(Opinion opinion, CardTheme theme) {
        return switch (opinion) {
            case STRONG_BUY, BUY -> theme.up;
            case SELL -> theme.down;
            case SUSPENDED -> theme.muted;
            case NEWLY_LISTED, HOLD -> theme.text;
        };
    }

    private static String labelOf(Opinion opinion) {
        return switch (opinion) {
            case SUSPENDED -> "거래정지";
            case NEWLY_LISTED -> "신규 상장";
            case STRONG_BUY -> "강력 매수";
            case BUY -> "매수";
            case HOLD -> "보유";
            case SELL -> "매도";
        };
    }
}
