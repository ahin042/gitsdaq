package com.gitsdaq.card;

import static org.assertj.core.api.Assertions.assertThat;

import com.gitsdaq.analysis.StockAnalyzer;
import com.gitsdaq.contribution.ContributionHistory;
import java.io.StringReader;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

class StockCardTest {

    @Test
    void 이름과_주가와_요약을_보여준다() throws Exception {
        List<String> texts = texts(draw("아인", 300, 1, 0));

        assertThat(texts).contains("아인", "@octocat", "300회", "올해 기여", "7회", "커밋", "이번 주 기여", "투자의견");
        assertThat(texts).anyMatch(text -> text.endsWith("전주 대비"));
    }

    @Test
    void 비공개_기여가_있으면_커밋_수_대신_하루_최고를_보여준다() throws Exception {
        assertThat(texts(draw("아인", 300, 3, 5))).contains("3회", "하루 최고").doesNotContain("커밋");
    }

    @Test
    void 이름이_없으면_아이디를_보여준다() throws Exception {
        assertThat(texts(draw(null, 10, 1, 0))).contains("octocat", "@octocat");
        assertThat(texts(draw("  ", 10, 1, 0))).contains("octocat", "@octocat");
    }

    @Test
    void 이름에_든_태그는_글자로만_나온다() throws Exception {
        String name = "\"<script/>&'";
        Document card = parse(draw(name, 10, 1, 0));

        assertThat(card.getElementsByTagName("script").getLength()).isZero();
        assertThat(texts(card)).contains(name);
    }

    @Test
    void 깨진_문자나_긴_이름이_있어도_열리는_SVG다() throws Exception {
        assertThat(texts(draw("아\u0000\u0008인\uD83D", 10, 1, 0))).contains("아인");
        assertThat(texts(draw("가나다라마".repeat(30), 10, 1, 0))).anyMatch(text -> text.endsWith("…"));
        assertThat(texts(draw("👩‍💻 100% %s $1 \\", 10, 1, 0))).contains("👩‍💻 100% %s $1 \\");
    }

    @Test
    void 상장_첫날에도_카드를_그린다() throws Exception {
        List<String> texts = texts(draw("아인", 1, 1, 0));

        assertThat(texts).contains("10,000원", "0.00% 전주 대비", "신규 상장", "최고 10,000원", "12월");
        assertThat(texts).noneMatch(text -> text.startsWith("최저"));
    }

    @Test
    void 외부_주소를_불러오지_않는다() {
        String card = StockCard.draw(
                CardSamples.history("아인", 10, 1, 0).profile(),
                StockAnalyzer.analyze(CardSamples.history("아인", 10, 1, 0)).orElseThrow(),
                Optional.of("data:image/png;base64,AQID"), CardTheme.DARK);

        assertThat(card).contains("href=\"data:image/png;base64,AQID\"", "fill=\"#000000\"");
        assertThat(card.replace("http://www.w3.org/2000/svg", "")).doesNotContain("http", "<style", "@import");
    }

    private static String draw(String name, int days, int count, int restricted) {
        ContributionHistory history = CardSamples.history(name, days, count, restricted);
        return StockCard.draw(
                history.profile(), StockAnalyzer.analyze(history).orElseThrow(), Optional.empty(), CardTheme.LIGHT);
    }

    private static List<String> texts(String svg) throws Exception {
        return texts(parse(svg));
    }

    private static List<String> texts(Document card) {
        NodeList nodes = card.getElementsByTagName("text");
        return IntStream.range(0, nodes.getLength()).mapToObj(i -> nodes.item(i).getTextContent()).toList();
    }

    private static Document parse(String svg) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(svg)));
    }
}
