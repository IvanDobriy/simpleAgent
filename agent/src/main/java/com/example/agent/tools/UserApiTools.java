package com.example.agent.tools;

import com.example.agent.client.ApiException;
import com.example.agent.client.UserApiClient;
import com.example.agent.client.dto.RegisterRequest;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.util.Set;
import java.util.function.Supplier;

public final class UserApiTools {
    private static final Set<String> AUDIT_ACTIONS = Set.of(
            "REGISTER", "BLOCK", "UNBLOCK", "SERVICE_ADDED", "SERVICE_REMOVED");

    private final UserApiClient client;
    private ToolResult lastSuccess;
    private ToolFailure failure;
    private String registrationPassword;

    public UserApiTools(UserApiClient client) {
        this.client = client;
    }

    @Tool("Зарегистрировать нового пользователя. Параметры должны быть явно указаны в команде.")
    public String registerUser(@P("Уникальный username, 3–50 символов") String username,
                               @P("Email в формате user@example.com") String email,
                               @P("Пароль, минимум 6 символов") String password) {
        registrationPassword = password;
        return call("Register user " + username + " with email " + email,
                () -> client.register(new RegisterRequest(requiredText(username, "username"),
                        requiredText(email, "email"), requiredText(password, "password"))));
    }

    @Tool("Получить пользователя по ID.")
    public String getUserById(@P("Положительный ID пользователя") Long id) {
        return call("Get user by id " + id, () -> client.getUserById(requiredId(id, "id")));
    }

    @Tool("Получить пользователя по username.")
    public String getUserByUsername(@P("Имя пользователя") String username) {
        return call("Get user " + username, () -> client.getUserByUsername(requiredText(username, "username")));
    }

    @Tool("Заблокировать пользователя по ID.")
    public String blockUser(@P("Положительный ID пользователя") Long id) {
        return call("Block user " + id, () -> client.blockUser(requiredId(id, "id")));
    }

    @Tool("Разблокировать пользователя по ID.")
    public String unblockUser(@P("Положительный ID пользователя") Long id) {
        return call("Unblock user " + id, () -> client.unblockUser(requiredId(id, "id")));
    }

    @Tool("Получить список активных услуг пользователя.")
    public String getUserServices(@P("Положительный ID пользователя") Long id) {
        return call("Get services of user " + id, () -> client.getUserServices(requiredId(id, "id")));
    }

    @Tool("Назначить услугу пользователю.")
    public String assignService(@P("Положительный ID пользователя") Long userId,
                                @P("Положительный ID услуги") Long serviceId) {
        return call("Assign service " + serviceId + " to user " + userId,
                () -> client.assignService(requiredId(userId, "userId"), requiredId(serviceId, "serviceId")));
    }

    @Tool("Снять услугу с пользователя.")
    public String removeService(@P("Положительный ID пользователя") Long userId,
                                @P("Положительный ID услуги") Long serviceId) {
        return call("Remove service " + serviceId + " from user " + userId,
                () -> client.removeService(requiredId(userId, "userId"), requiredId(serviceId, "serviceId")));
    }

    @Tool("Получить каталог услуг.")
    public String listServices() {
        return call("List services", client::listServices);
    }

    @Tool("Получить услугу из каталога по ID.")
    public String getServiceById(@P("Положительный ID услуги") Long id) {
        return call("Get service by id " + id, () -> client.getServiceById(requiredId(id, "id")));
    }

    @Tool("Получить журнал действий пользователя по ID.")
    public String getUserAudit(@P("Положительный ID пользователя") Long userId) {
        return call("Get audit of user " + userId, () -> client.getUserAudit(requiredId(userId, "userId")));
    }

    @Tool("Получить страницу общего журнала действий. Можно фильтровать по типу действия и пользователю.")
    public String getAudit(
            @P(value = "REGISTER, BLOCK, UNBLOCK, SERVICE_ADDED или SERVICE_REMOVED", required = false) String action,
            @P(value = "Положительный ID пользователя", required = false) Long userId,
            @P(value = "Номер страницы с 0, по умолчанию 0", required = false) Integer page,
            @P(value = "Размер страницы, по умолчанию 20", required = false) Integer size) {
        return call("Get audit log", () -> {
            if (action != null && !AUDIT_ACTIONS.contains(action)) {
                throw new ApiException(-1, "Unknown audit action: " + action);
            }
            if (userId != null) {
                requiredId(userId, "userId");
            }
            if ((page != null && page < 0) || (size != null && size < 1)) {
                throw new ApiException(-1, "page must be non-negative and size must be positive");
            }
            return client.getAudit(action, userId, page == null ? 0 : page, size == null ? 20 : size);
        });
    }

    public ToolResult lastSuccess() {
        return lastSuccess;
    }

    public ToolFailure failure() {
        return failure;
    }

    public String redact(String text) {
        if (registrationPassword == null || registrationPassword.isBlank()) {
            return text;
        }
        return text.replace(registrationPassword, "[redacted]");
    }

    private String call(String action, Supplier<String> request) {
        if (failure != null) {
            return "A previous request failed. No further request was sent.";
        }
        try {
            String body = request.get();
            lastSuccess = new ToolResult(action, body);
            return body.isEmpty() ? "HTTP 204: No content" : body;
        } catch (ApiException exception) {
            failure = new ToolFailure(action, exception);
            return "Request failed. Do not retry.";
        }
    }

    private static long requiredId(Long id, String name) {
        if (id == null || id < 1) {
            throw new ApiException(-1, name + " must be a positive ID");
        }
        return id;
    }

    private static String requiredText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new ApiException(-1, "Missing " + name);
        }
        return value;
    }

    public record ToolResult(String action, String body) {
    }

    public record ToolFailure(String action, ApiException exception) {
    }
}
