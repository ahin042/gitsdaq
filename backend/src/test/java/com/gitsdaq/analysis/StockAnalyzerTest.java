package com.gitsdaq.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.gitsdaq.analysis.MoveSection.Type;
import com.gitsdaq.contribution.ContributionHistory;
import com.gitsdaq.contribution.ContributionTotals;
import com.gitsdaq.contribution.DailyContribution;
import com.gitsdaq.contribution.GitHubProfile;
import com.gitsdaq.stock.WeeklyCandle;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class StockAnalyzerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    // 실제 공개 기여 기록으로 전체 계산이 디자인의 숫자와 맞는지 확인한다
    @Test
    void 실제_기록이_검증_기준과_같다() throws IOException {
        StockAnalysis analysis = StockAnalyzer.analyze(history(readDays(), false)).orElseThrow();

        assertThat(analysis.listedOn()).isEqualTo(LocalDate.of(2026, 4, 1));
        assertThat(analysis.opinion()).isEqualTo(Opinion.STRONG_BUY);
        assertThat(analysis.price().current()).isCloseTo(32_966, within(1.0));
        assertThat(analysis.price().returnRate()).isCloseTo(2.297, within(0.0005));
        assertThat(analysis.price().weekChangeRate()).isCloseTo(-0.0048, within(0.00005));

        ContributionStats stats = analysis.contributions();
        assertThat(stats.total()).isEqualTo(2_339);
        assertThat(stats.days()).isEqualTo(270);
        assertThat(stats.activeDays()).isEqualTo(225);
        assertThat(stats.longestStreak()).isEqualTo(164);
        assertThat(stats.dailyAverage()).isCloseTo(8.7, within(0.05));
        assertThat(stats.bestDay()).isEqualTo(new DailyContribution(LocalDate.of(2026, 11, 10), 170));
    }

    @Test
    void 실제_기록의_차트와_급등_구간이_디자인과_같다() throws IOException {
        StockAnalysis analysis = StockAnalyzer.analyze(history(readDays(), false)).orElseThrow();
        List<WeeklyCandle> candles = analysis.candles();

        WeeklyCandle highest = candles.stream().max(Comparator.comparing(WeeklyCandle::high)).orElseThrow();
        assertThat(highest.from()).isEqualTo(LocalDate.of(2026, 11, 15));
        assertThat(highest.high()).isCloseTo(41_476, within(1.0));
        WeeklyCandle lowest = candles.stream().min(Comparator.comparing(WeeklyCandle::low)).orElseThrow();
        assertThat(lowest.from()).isEqualTo(LocalDate.of(2026, 5, 3));
        assertThat(lowest.low()).isCloseTo(7_305, within(1.0));
        assertThat(candles.getLast().volume()).isEqualTo(148);

        MoveSection section = analysis.section();
        assertThat(section.type()).isEqualTo(Type.SURGE);
        assertThat(section.from()).isEqualTo(LocalDate.of(2026, 7, 19));
        assertThat(section.to()).isEqualTo(LocalDate.of(2026, 8, 22));
        assertThat(section.startPrice()).isCloseTo(13_354, within(1.0));
        assertThat(section.endPrice()).isCloseTo(29_253, within(1.0));
        assertThat(section.changeRate()).isCloseTo(1.191, within(0.0005));
    }

    @Test
    void 기여가_한_번도_없으면_분석하지_않는다() {
        assertThat(StockAnalyzer.analyze(history(emptyDays(), false))).isEmpty();
    }

    @Test
    void 오래전에만_기여한_계정은_거래정지다() {
        StockAnalysis analysis = StockAnalyzer.analyze(history(emptyDays(), true)).orElseThrow();

        assertThat(analysis.opinion()).isEqualTo(Opinion.SUSPENDED);
        assertThat(analysis.listedOn()).isNull();
        assertThat(analysis.section().type()).isEqualTo(Type.PLUNGE);
    }

    private static ContributionHistory history(List<DailyContribution> days, boolean hasEarlier) {
        return new ContributionHistory(
                new GitHubProfile("octocat", null, "https://avatars.test/1"),
                days.getFirst().date(), TODAY, new ContributionTotals(0, 0, 0, 0, 0, 0), days, List.of(), hasEarlier);
    }

    private static List<DailyContribution> emptyDays() {
        return TODAY.minusDays(364).datesUntil(TODAY.plusDays(1))
                .map(date -> new DailyContribution(date, 0))
                .toList();
    }

    private static List<DailyContribution> readDays() throws IOException {
        try (InputStream file = StockAnalyzerTest.class.getResourceAsStream("/ahin042-2026-12-26.csv")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(line -> line.split(","))
                    .map(cells -> new DailyContribution(LocalDate.parse(cells[0]), Integer.parseInt(cells[1])))
                    .toList();
        }
    }
}
