package com.example.renderspringboot;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class GroqLunchService {

    private static final String MODEL = "openai/gpt-oss-120b";

    private final String apiKey;
    private final RestClient restClient;

    public GroqLunchService(@Value("${GROQ_API_KEY:}") String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .build();
    }

    public String recommend(LunchController.LunchRequest request) {
        if (apiKey.isBlank()) {
            throw new MissingGroqApiKeyException();
        }

        String prompt = """
                오늘 점심 메뉴를 추천하는 친근하고 센스 있는 한국어 푸드 큐레이터다.
                사용자의 조건을 반영해 실제로 선택하기 쉬운 메뉴 3가지를 추천하라.
                다음 형식으로 간결하게 작성하라.

                🍽️ 오늘의 1순위: 메뉴명
                한 줄 소개

                1. 메뉴명 — 추천 이유
                2. 메뉴명 — 추천 이유
                3. 메뉴명 — 추천 이유

                곁들이면 좋은 것: ...
                오늘의 한마디: ...

                과장된 건강 효능이나 확인할 수 없는 식당 정보를 만들지 말 것.
                메뉴는 서로 충분히 다르게 고르고, 모든 답변은 자연스러운 한국어로 작성할 것.

                [사용자 조건]
                기분/상황: %s
                먹고 싶은 종류: %s
                예산: %s
                제외할 음식/재료: %s
                """.formatted(
                valueOrDefault(request.mood(), "든든하고 기분 좋은 점심"),
                valueOrDefault(request.preference(), "아무거나 좋음"),
                valueOrDefault(request.budget(), "1만 원 안팎"),
                valueOrDefault(request.avoid(), "없음"));

        Map<String, Object> payload = Map.of(
                "model", MODEL,
                "messages", List.of(
                        Map.of("role", "system", "content", "당신은 한국어 점심 메뉴 추천 전문가입니다. 요청한 형식을 지키고 메뉴 선택에 도움이 되는 구체적인 이유를 제시하세요."),
                        Map.of("role", "user", "content", prompt)),
                "temperature", 0.8,
                "max_tokens", 700);

        try {
            Map<?, ?> response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !(response.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
                throw new GroqResponseException();
            }

            Object first = choices.get(0);
            if (!(first instanceof Map<?, ?> choice) || !(choice.get("message") instanceof Map<?, ?> message)) {
                throw new GroqResponseException();
            }

            Object content = message.get("content");
            if (!(content instanceof String text) || text.isBlank()) {
                throw new GroqResponseException();
            }
            return text.trim();
        } catch (RestClientResponseException exception) {
            throw new GroqApiException(exception.getStatusCode().value());
        }
    }

    private String valueOrDefault(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String normalized = value.trim();
        return normalized.length() > 200 ? normalized.substring(0, 200) : normalized;
    }

    public static class MissingGroqApiKeyException extends RuntimeException {}
    public static class GroqResponseException extends RuntimeException {}
    public static class GroqApiException extends RuntimeException {
        private final int statusCode;
        public GroqApiException(int statusCode) { this.statusCode = statusCode; }
        public int getStatusCode() { return statusCode; }
    }
}
