package com.gitsdaq.card;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.net.URI;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

// GitHub README는 카드 안의 외부 이미지를 막으므로 사진을 data URI로 바꿔 카드에 넣는다
@Component
public class AvatarClient {

    private static final Logger log = LoggerFactory.getLogger(AvatarClient.class);

    private static final String HOST = "avatars.githubusercontent.com";
    // 60px로 보여주므로 고해상도 화면에 맞춰 두 배로 받는다
    private static final int SIZE = 120;
    private static final int MAX_BYTES = 300_000;
    private static final Set<String> IMAGE_TYPES = Set.of("image/png", "image/jpeg", "image/gif", "image/webp");

    private final RestClient restClient;
    private final Cache<String, String> dataUris = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(300)
            .build();

    public AvatarClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    // 사진 때문에 카드가 실패하지 않도록 받지 못하면 비워 둔다. 실패한 결과는 저장하지 않는다
    public Optional<String> dataUri(String avatarUrl) {
        try {
            return Optional.ofNullable(dataUris.get(avatarUrl, this::load));
        } catch (RuntimeException e) {
            log.warn("프로필 사진을 받지 못했습니다: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String load(String avatarUrl) {
        URI uri = UriComponentsBuilder.fromUriString(avatarUrl).replaceQueryParam("s", SIZE).build().toUri();
        if (!"https".equals(uri.getScheme()) || !HOST.equals(uri.getHost())) {
            throw new IllegalArgumentException("GitHub 프로필 사진 주소가 아닙니다.");
        }
        ResponseEntity<byte[]> response = restClient.get().uri(uri).retrieve().toEntity(byte[].class);
        MediaType type = response.getHeaders().getContentType();
        byte[] image = response.getBody();
        if (type == null || !IMAGE_TYPES.contains(type.getType() + "/" + type.getSubtype())
                || image == null || image.length > MAX_BYTES) {
            throw new IllegalArgumentException("카드에 넣을 수 없는 사진입니다.");
        }
        return "data:%s/%s;base64,%s".formatted(
                type.getType(), type.getSubtype(), Base64.getEncoder().encodeToString(image));
    }
}
