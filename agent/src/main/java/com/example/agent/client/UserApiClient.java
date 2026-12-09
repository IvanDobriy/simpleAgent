package com.example.agent.client;

import com.example.agent.client.dto.RegisterRequest;
import com.example.agent.trace.AgentTrace;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class UserApiClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final String baseUrl;
    private final ObjectMapper mapper;
    private final AgentTrace trace;

    public UserApiClient(URI baseUrl, ObjectMapper mapper, AgentTrace trace) {
        this.baseUrl = baseUrl.toString().replaceAll("/+$", "");
        this.mapper = mapper;
        this.trace = trace;
    }

    public String register(RegisterRequest request) {
        try {
            return send("POST", "/api/users/register", mapper.writeValueAsString(request));
        } catch (JsonProcessingException e) {
            throw new ApiException(-1, "Could not serialize registration");
        }
    }

    public String getUserById(long id) {
        return get("/api/users/" + id);
    }

    public String getUserByUsername(String username) {
        return get("/api/users?username=" + encode(username));
    }

    public String blockUser(long id) {
        return send("PATCH", "/api/users/" + id + "/block", null);
    }

    public String unblockUser(long id) {
        return send("PATCH", "/api/users/" + id + "/unblock", null);
    }

    public String getUserServices(long id) {
        return get("/api/users/" + id + "/services");
    }

    public String assignService(long userId, long serviceId) {
        return send("POST", "/api/users/" + userId + "/services/" + serviceId, null);
    }

    public String removeService(long userId, long serviceId) {
        return send("DELETE", "/api/users/" + userId + "/services/" + serviceId, null);
    }

    public String listServices() {
        return get("/api/services");
    }

    public String getServiceById(long id) {
        return get("/api/services/" + id);
    }

    public String getUserAudit(long userId) {
        return get("/api/users/" + userId + "/audit");
    }

    public String getAudit(String action, Long userId, int page, int size) {
        List<String> params = new ArrayList<>();
        if (action != null) {
            params.add("action=" + encode(action));
        }
        if (userId != null) {
            params.add("userId=" + userId);
        }
        params.add("page=" + page);
        params.add("size=" + size);
        return get("/api/audit?" + String.join("&", params));
    }

    private String get(String path) {
        return send("GET", path, null);
    }

    private String send(String method, String path, String json) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Accept", "application/json");
        if (json == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json));
        }

        try {
            HttpResponse<String> response = http.send(request.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (trace != null) {
                trace.apiResponse(method, path, response.statusCode());
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ApiException(response.statusCode(), response.body());
            }
            return response.body();
        } catch (ConnectException e) {
            throw new ApiException(-1, "Connection refused at " + baseUrl);
        } catch (HttpTimeoutException e) {
            throw new ApiException(-1, "Request timed out at " + baseUrl);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(-1, "Request interrupted");
        } catch (IOException e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            throw new ApiException(-1, "Request failed at " + baseUrl + ": " + message);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
