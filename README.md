# 오늘의 한 끼 — Lunch Picker

Spring Boot 4 + Thymeleaf로 만든 AI 점심 메뉴 추천 웹 앱입니다. 사용자의 기분, 음식 종류, 예산, 제외 재료를 바탕으로 Groq의 GPT-OSS 120B 모델이 점심 메뉴 3가지를 추천합니다.

## Stack

- Java 21
- Spring Boot 4 / Spring MVC
- Thymeleaf
- Gradle (Groovy DSL)
- Groq OpenAI-compatible Chat Completions API
- Docker multi-stage build

## Run locally

JDK 21과 Gradle 9가 필요합니다.

Windows PowerShell:
```powershell
$env:GROQ_API_KEY="gsk_..."
gradle bootRun
```

macOS / Linux:
```bash
export GROQ_API_KEY="gsk_..."
gradle bootRun
```

브라우저에서 http://localhost:8080 을 엽니다.

## Render deployment

1. Render에서 이 저장소로 Docker 기반 Web Service를 생성합니다.
2. Environment 탭에 `GROQ_API_KEY`를 Secret 환경변수로 등록합니다.
3. 배포를 진행합니다. 서버가 Render의 `PORT` 환경변수에 맞춰 실행됩니다.

API 키는 서버 환경변수로만 사용하며 브라우저에 전달하지 않습니다.

## Groq API

- Base URL: `https://api.groq.com/openai/v1`
- Endpoint: `POST /chat/completions`
- Model: `openai/gpt-oss-120b`

Spring AI나 별도 Groq SDK를 사용하지 않고 Spring의 HTTP 클라이언트(`RestClient`)로 OpenAI 호환 HTTP API를 직접 호출합니다.
