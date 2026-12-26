package com.gitsdaq.card;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gitsdaq.contribution.ContributionHistoryCache;
import com.gitsdaq.github.GitHubApiException;
import com.gitsdaq.github.GitHubApiException.Reason;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CardController.class)
class CardApiTest {

    private static final String SVG = "image/svg+xml;charset=UTF-8";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ContributionHistoryCache histories;

    @MockitoBean
    private AvatarClient avatars;

    @BeforeEach
    void setUp() {
        when(avatars.dataUri(anyString())).thenReturn(Optional.empty());
    }

    @Test
    void 카드를_SVG로_응답하고_30분_동안_저장하게_한다() throws Exception {
        when(histories.get(any())).thenReturn(CardSamples.history("아인", 10, 1, 0));

        mvc.perform(get("/card/octocat"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(SVG))
                .andExpect(header().string("Cache-Control", "max-age=1800, public"))
                .andExpect(header().string("Vercel-CDN-Cache-Control", "max-age=1800, stale-while-revalidate=604800"))
                .andExpect(content().string(containsString("아인")))
                .andExpect(content().string(containsString("fill=\"#ffffff\"")));
    }

    @Test
    void 주소에_따라_블랙_카드를_그린다() throws Exception {
        when(histories.get(any())).thenReturn(CardSamples.history("아인", 10, 1, 0));

        mvc.perform(get("/card/octocat").param("theme", "dark"))
                .andExpect(content().string(containsString("height=\"445\" fill=\"#000000\"")));
        mvc.perform(get("/card/octocat").param("theme", "이상한 값"))
                .andExpect(content().string(containsString("height=\"445\" fill=\"#ffffff\"")));
    }

    @Test
    void 기여가_없으면_상장_전_안내를_응답한다() throws Exception {
        when(histories.get(any())).thenReturn(CardSamples.history("아인", 10, 0, 0));

        mvc.perform(get("/card/octocat"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().string(containsString("아직 상장 전입니다")));
    }

    @ParameterizedTest
    @EnumSource(Reason.class)
    void 조회에_실패해도_안내가_담긴_SVG로_응답한다(Reason reason) throws Exception {
        when(histories.get(any())).thenThrow(new GitHubApiException(reason, "실패"));

        mvc.perform(get("/card/octocat"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(SVG))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(header().doesNotExist("Vercel-CDN-Cache-Control"))
                .andExpect(content().string(containsString("확인해 주세요")));
    }

    @Test
    void 예상하지_못한_오류도_안내가_담긴_SVG로_응답한다() throws Exception {
        when(histories.get(any())).thenThrow(new IllegalStateException("비밀 내용"));

        mvc.perform(get("/card/octocat"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("카드를 만들지 못했습니다")))
                .andExpect(content().string(not(containsString("비밀 내용"))));
    }

    @Test
    void 잘못된_아이디는_조회하지_않는다() throws Exception {
        mvc.perform(get("/card/{login}", "<script>"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("아이디를 확인해 주세요")));

        verifyNoInteractions(histories);
    }
}
