package com.example.agent.output;

import com.example.agent.client.ApiException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ResultFormatter {
    private final ObjectMapper mapper;

    public ResultFormatter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public String success(String action, String body, boolean verbose) {
        return format("success", action, json(body, verbose), "none");
    }

    public String error(String action, String message) {
        return format("error", action, "{}", oneLine(message));
    }

    public String describe(ApiException exception) {
        if (exception.statusCode() < 0) {
            return exception.getMessage();
        }
        String body = json(exception.getMessage(), false);
        return "HTTP " + exception.statusCode() + (body.isEmpty() ? "" : ": " + body);
    }

    private String json(String body, boolean verbose) {
        if (body == null || body.isBlank()) {
            return "";
        }

        try {
            var tree = mapper.readTree(body);
            if (verbose) {
                return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree).replace("\n", "\n  ");
            }
            return oneLine(mapper.writeValueAsString(tree));
        } catch (JsonProcessingException e) {
            return oneLine(body);
        }
    }

    private static String format(String status, String action, String data, String errors) {
        return "Status: " + status + "\nAction: " + oneLine(action) + "\nData: " + data + "\nErrors: " + errors;
    }

    private static String oneLine(String value) {
        return value.replace("\r\n", "\\n").replace("\n", "\\n").replace("\r", "\\n")
                .replace("\u2028", "\\u2028").replace("\u2029", "\\u2029").replace("\u0085", "\\u0085");
    }
}
