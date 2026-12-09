package com.example.agent.config;

import com.example.agent.ai.UserApiAssistant;
import com.example.agent.tools.UserApiTools;
import com.example.agent.trace.AgentTrace;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record AgentConfig(URI userApiUrl, URI modelUrl, String model, String apiKey) {
    public static AgentConfig fromEnvironment(Map<String, String> env) {
        URI modelUrl = httpUrl("OPENAI_BASE_URL", value(env, "OPENAI_BASE_URL", "http://localhost:11434/v1"));
        URI userApiUrl = httpUrl("USER_API_BASE_URL", value(env, "USER_API_BASE_URL", "http://localhost:8080"));
        boolean localOllama = modelUrl.getPort() == 11434
                && Set.of("localhost", "127.0.0.1", "[::1]", "host.docker.internal")
                        .contains(modelUrl.getHost().toLowerCase(Locale.ROOT));
        String apiKey = value(env, "OPENAI_API_KEY", localOllama ? "ollama" : "");
        if (apiKey.isEmpty()) {
            throw new IllegalArgumentException("OPENAI_API_KEY is required. Set it before running the agent.");
        }
        String defaultModel = localOllama ? "qwen3:4b-instruct" : "gpt-4o-mini";
        return new AgentConfig(userApiUrl, modelUrl, value(env, "OPENAI_MODEL", defaultModel), apiKey);
    }

    public UserApiAssistant assistant(UserApiTools tools, AgentTrace trace) {
        var modelClient = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(model)
                .baseUrl(modelUrl.toString())
                .timeout(Duration.ofSeconds(60));
        if (trace != null) {
            modelClient.listeners(List.of(trace));
        }
        return AiServices.builder(UserApiAssistant.class)
                .chatModel(modelClient.build())
                .tools(tools)
                .build();
    }

    private static URI httpUrl(String name, String value) {
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + " must be a valid HTTP(S) base URL.");
        }
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException(name + " must be a valid HTTP(S) base URL.");
        }
        return uri;
    }

    private static String value(Map<String, String> env, String name, String fallback) {
        String value = env.get(name);
        return value == null || value.isBlank() ? fallback : value.strip();
    }
}
