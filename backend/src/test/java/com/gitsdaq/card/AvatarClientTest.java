package com.gitsdaq.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class AvatarClientTest {

    private static final String URL = "https://avatars.githubusercontent.com/u/1?v=4";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final AvatarClient avatars = new AvatarClient(builder);

    @Test
    void 작은_사진을_받아_data_URI로_바꾸고_저장한다() {
        server.expect(once(), requestTo(URL + "&s=120"))
                .andRespond(withSuccess(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG));

        assertThat(avatars.dataUri(URL)).contains("data:image/png;base64,AQID");
        assertThat(avatars.dataUri(URL)).contains("data:image/png;base64,AQID");
        server.verify();
    }

    @Test
    void 받지_못하면_비워_두고_다음에_다시_받는다() {
        server.expect(once(), anything()).andRespond(withServerError());
        server.expect(once(), anything()).andRespond(withSuccess(new byte[] {1}, MediaType.IMAGE_JPEG));

        assertThat(avatars.dataUri(URL)).isEmpty();
        assertThat(avatars.dataUri(URL)).isPresent();
    }

    @Test
    void 사진이_아닌_응답은_카드에_넣지_않는다() {
        server.expect(once(), anything())
                .andRespond(withSuccess("<svg/>", MediaType.valueOf("image/svg+xml")));

        assertThat(avatars.dataUri(URL)).isEmpty();
    }

    @Test
    void GitHub_사진_주소가_아니면_요청하지_않는다() {
        server.expect(never(), anything());

        assertThat(avatars.dataUri("https://example.com/a.png")).isEmpty();
        assertThat(avatars.dataUri("http://avatars.githubusercontent.com/u/1")).isEmpty();
        server.verify();
    }
}
