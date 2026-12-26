package com.gitsdaq.card;

import java.util.List;

// averages는 5일, 20일, 60일, 120일선 순서다
public enum CardTheme {
    LIGHT("#ffffff", "#000000", "#595959", "#cccccc", "#ebebeb", "#d92b2b", "#2468d6", "#e6e6e6", "#8c8c8c",
            List.of("#2e8b3a", "#c2255c", "#8e3fd1", "#d98a00")),
    DARK("#000000", "#ffffff", "#a6a6a6", "#4d4d4d", "#262626", "#ff5252", "#4c94ff", "#333333", "#a6a6a6",
            List.of("#4cc25c", "#ff6f9f", "#b98aff", "#ffb938"));

    // 바깥 테두리는 두 테마가 같다
    static final String BORDER = "#999999";

    final String background;
    final String text;
    final String muted;
    final String chartBorder;
    final String grid;
    final String up;
    final String down;
    final String avatarBackground;
    final String avatarFigure;
    final List<String> averages;

    CardTheme(
            String background, String text, String muted, String chartBorder, String grid, String up, String down,
            String avatarBackground, String avatarFigure, List<String> averages) {
        this.background = background;
        this.text = text;
        this.muted = muted;
        this.chartBorder = chartBorder;
        this.grid = grid;
        this.up = up;
        this.down = down;
        this.avatarBackground = avatarBackground;
        this.avatarFigure = avatarFigure;
        this.averages = averages;
    }

    // 모르는 값이면 화이트로 보여준다
    static CardTheme from(String value) {
        return "dark".equalsIgnoreCase(value) ? DARK : LIGHT;
    }
}
