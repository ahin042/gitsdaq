package com.gitsdaq.card;

import java.util.Locale;

// SVG에 넣는 글자를 안전하게 만들고 폭에 맞춘다
final class CardText {

    private static final String ELLIPSIS = "…";
    private static final double NARROW = 0.6;
    private static final int WIDE_FROM = 0x1100;

    private CardText() {
    }

    static String escape(String text) {
        StringBuilder escaped = new StringBuilder(text.length());
        text.codePoints().filter(CardText::isXmlCharacter).forEach(c -> {
            switch (c) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#39;");
                default -> escaped.appendCodePoint(c);
            }
        });
        return escaped.toString();
    }

    // 제어 문자나 짝이 없는 서로게이트가 하나라도 있으면 SVG 전체가 열리지 않는다
    private static boolean isXmlCharacter(int c) {
        return c == '\t' || c == '\n' || c == '\r'
                || c >= 0x20 && c <= 0xD7FF
                || c >= 0xE000 && c <= 0xFFFD
                || c >= 0x10000;
    }

    // 보는 사람의 글꼴을 알 수 없어 한글은 글자 크기만큼, 영문은 그 60%로 어림한다
    static String fit(String text, double fontSize, double maxWidth) {
        if (width(text, fontSize) <= maxWidth) {
            return text;
        }
        double room = maxWidth - width(ELLIPSIS, fontSize);
        StringBuilder fitted = new StringBuilder();
        for (int c : text.codePoints().toArray()) {
            room -= width(c) * fontSize;
            if (room < 0) {
                break;
            }
            fitted.appendCodePoint(c);
        }
        return fitted.toString().stripTrailing() + ELLIPSIS;
    }

    static double width(String text, double fontSize) {
        return text.codePoints().mapToDouble(CardText::width).sum() * fontSize;
    }

    private static double width(int c) {
        return c < WIDE_FROM ? NARROW : 1;
    }

    static String count(double value) {
        return String.format(Locale.KOREA, "%,d", Math.round(value));
    }

    // 좌표는 서버의 언어 설정과 상관없이 소수점을 점으로 쓴다
    static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
