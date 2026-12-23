package com.example.renderspringboot;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LunchController {

    private final GroqLunchService lunchService;

    public LunchController(GroqLunchService lunchService) {
        this.lunchService = lunchService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/api/recommend")
    @ResponseBody
    public ResponseEntity<Map<String, String>> recommend(@RequestBody LunchRequest request) {
        try {
            return ResponseEntity.ok(Map.of("recommendation", lunchService.recommend(request)));
        } catch (GroqLunchService.MissingGroqApiKeyException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", "서버에 GROQ_API_KEY 환경변수가 설정되지 않았어요."));
        } catch (GroqLunchService.GroqApiException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Groq API 요청에 실패했어요. API 키와 사용량 제한을 확인해 주세요."));
        } catch (GroqLunchService.GroqResponseException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "AI 응답을 읽지 못했어요. 잠시 후 다시 시도해 주세요."));
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "메뉴 추천 중 오류가 발생했어요. 잠시 후 다시 시도해 주세요."));
        }
    }

    public record LunchRequest(String mood, String preference, String budget, String avoid) {}
}
