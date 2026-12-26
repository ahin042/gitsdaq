package com.gitsdaq.github;

import com.gitsdaq.github.GitHubApiException.Reason;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitHubGraphQlClient {

    private static final Logger log = LoggerFactory.getLogger(GitHubGraphQlClient.class);

    record Response<T>(T data, List<Error> errors) {
    }

    record Error(String type, String message) {
    }

    private final RestClient restClient;
    private final GitHubProperties properties;

    public GitHubGraphQlClient(RestClient gitHubRestClient, GitHubProperties properties) {
        this.restClient = gitHubRestClient;
        this.properties = properties;
    }

    <T> T query(String query, Map<String, Object> variables, Class<T> dataType) {
        if (!properties.hasToken()) {
            throw new GitHubApiException(Reason.NOT_AUTHORIZED, "GITHUB_TOKEN이 설정되지 않았습니다.");
        }
        try {
            return requireData(request(query, variables, dataType));
        } catch (GitHubApiException e) {
            if (e.reason() != Reason.UNAVAILABLE) {
                throw e;
            }
            // 응답이 늦거나 끊긴 조회는 다시 하면 되는 때가 많아 한 번만 더 시도한다
            log.warn("GitHub 조회를 다시 시도합니다: {}", e.getMessage());
            return requireData(request(query, variables, dataType));
        }
    }

    private <T> Response<T> request(String query, Map<String, Object> variables, Class<T> dataType) {
        ParameterizedTypeReference<Response<T>> responseType = ParameterizedTypeReference.forType(
                ResolvableType.forClassWithGenerics(Response.class, dataType).getType());
        try {
            return restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("query", query, "variables", variables))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                        throw httpError(httpResponse);
                    })
                    .body(responseType);
        } catch (RestClientException e) {
            throw new GitHubApiException(Reason.UNAVAILABLE, "GitHub 응답을 받지 못했습니다.", e);
        }
    }

    private static GitHubApiException httpError(ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        HttpHeaders headers = response.getHeaders();
        boolean limited = status == 429
                || status == 403 && ("0".equals(headers.getFirst("x-ratelimit-remaining"))
                        || headers.getFirst(HttpHeaders.RETRY_AFTER) != null);
        if (limited) {
            return new GitHubApiException(Reason.RATE_LIMITED, "GitHub 호출 한도를 넘었습니다. HTTP " + status);
        }
        if (status == 401 || status == 403) {
            return new GitHubApiException(Reason.NOT_AUTHORIZED, "GitHub가 토큰을 거부했습니다. HTTP " + status);
        }
        return new GitHubApiException(Reason.UNAVAILABLE, "GitHub 오류 응답입니다. HTTP " + status);
    }

    // GraphQL은 실패해도 HTTP 200으로 응답하므로 errors를 따로 확인한다
    private static <T> T requireData(Response<T> response) {
        if (response == null) {
            throw new GitHubApiException(Reason.UNAVAILABLE, "GitHub 응답이 비어 있습니다.");
        }
        if (response.errors() != null && !response.errors().isEmpty()) {
            Error error = response.errors().getFirst();
            throw new GitHubApiException(graphQlReason(error.type()), "GitHub GraphQL 오류: " + error.message());
        }
        if (response.data() == null) {
            throw new GitHubApiException(Reason.UNAVAILABLE, "GitHub 응답에 데이터가 없습니다.");
        }
        return response.data();
    }

    private static Reason graphQlReason(String type) {
        return switch (type == null ? "" : type) {
            case "NOT_FOUND" -> Reason.USER_NOT_FOUND;
            case "RATE_LIMITED", "RATE_LIMIT" -> Reason.RATE_LIMITED;
            default -> Reason.UNAVAILABLE;
        };
    }
}
