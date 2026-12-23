# render-springboot

A minimal Spring Boot 4 MVC application using Thymeleaf. The home page displays **hello render!**.

## Stack

- Java 21
- Spring Boot 4
- Gradle (Groovy DSL)
- Spring MVC + Thymeleaf
- Multi-stage Docker build

## Run locally

Requirements: JDK 21 and Gradle 9.

```bash
gradle bootRun
```

Open [http://localhost:8080](http://localhost:8080).

## Deploy to Render

1. In Render, create a **New → Web Service** and connect this repository.
2. Select **Docker** as the runtime. Render will build the root `Dockerfile`.
3. Leave the Docker build and start commands empty; the Dockerfile supplies both.
4. Create the service.

The application listens on Render's `PORT` environment variable and falls back to `8080` for local use.

No GitHub Actions workflow is required.
