package com.gitsdaq.card;

import static com.gitsdaq.card.CardText.escape;

// 주가를 보여줄 수 없을 때 README에 깨진 그림 대신 나오는 안내 카드
final class MessageCard {

    private MessageCard() {
    }

    static String draw(String title, String description, CardTheme theme) {
        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="560" height="160" viewBox="0 0 560 160" \
                role="img" font-family="%s">
                <title>%s</title>
                <rect x="0.5" y="0.5" width="559" height="159" fill="%s" stroke="%s"/>
                """.formatted(StockCard.FONT, escape(title), theme.background, CardTheme.BORDER)
                + StockCard.text(34, 47, 14, 700, "start", theme.muted, "Gitsdaq")
                + StockCard.text(34, 88, 22, 700, "start", theme.text, title)
                + StockCard.text(34, 118, 14, 400, "start", theme.muted, description)
                + "</svg>\n";
    }
}
