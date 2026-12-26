package com.gitsdaq.card;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CardTextTest {

    @Test
    void SVG에서_뜻이_있는_문자를_바꿔_쓴다() {
        assertThat(CardText.escape("<b a=\"1\" c='2'>&amp;")).isEqualTo("&lt;b a=&quot;1&quot; c=&#39;2&#39;&gt;&amp;amp;");
    }

    @Test
    void SVG에_쓸_수_없는_문자는_빼고_이모지는_남긴다() {
        assertThat(CardText.escape("가\u0000나\u001B\uD83D다\uFFFF🚀")).isEqualTo("가나다🚀");
    }

    @Test
    void 폭에_들어가면_그대로_쓴다() {
        assertThat(CardText.fit("아인", 22, 270)).isEqualTo("아인");
    }

    @Test
    void 폭을_넘으면_줄임표로_줄인다() {
        String fitted = CardText.fit("가".repeat(50), 20, 100);

        assertThat(fitted).isEqualTo("가가가가…");
        assertThat(CardText.width(fitted, 20)).isLessThanOrEqualTo(100);
    }

    @Test
    void 줄일_때_이모지를_반으로_자르지_않는다() {
        assertThat(CardText.fit("🚀".repeat(50), 20, 100)).isEqualTo("🚀🚀🚀🚀…");
    }
}
