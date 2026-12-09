# syntax=docker/dockerfile:1
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /workspace
COPY --chmod=755 gradlew ./
COPY gradle/ gradle/
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY src/ src/
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    ./gradlew --no-daemon installDist

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
COPY --from=build /workspace/build/install/user-api-agent/ /app/
USER 10001:10001
ENTRYPOINT ["/app/bin/user-api-agent"]
