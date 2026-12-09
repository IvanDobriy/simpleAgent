package com.example.agent.trace;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;

import java.io.PrintStream;
import java.util.Map;

public final class AgentTrace implements ChatModelListener {
    private final ObjectMapper mapper;
    private final PrintStream out;

    public AgentTrace(ObjectMapper mapper, PrintStream out) {
        this.mapper = mapper;
        this.out = out;
    }

    @Override
    public void onRequest(ChatModelRequestContext context) {
        var request = context.chatRequest();
        for (var message : request.messages()) {
            if (message instanceof ToolExecutionResultMessage result) {
                write("tool.result", messageFields(result));
            }
        }
        var event = mapper.createObjectNode().put("model", request.modelName());
        var messages = event.putArray("messages");
        request.messages().forEach(message -> messages.add(messageFields(message)));
        var tools = event.putArray("tools");
        request.toolSpecifications().forEach(tool -> tools.add(tool.toJson()));
        write("model.request", event);
    }

    @Override
    public void onResponse(ChatModelResponseContext context) {
        var event = messageFields(context.chatResponse().aiMessage());
        event.put("finishReason", String.valueOf(context.chatResponse().finishReason()));
        write("model.response", event);
    }

    @Override
    public void onError(ChatModelErrorContext context) {
        write("model.error", Map.of("exception", context.error().getClass().getSimpleName()));
    }

    public void apiResponse(String method, String path, int status) {
        write("api.response", Map.of("method", method, "path", path, "status", status));
    }

    private ObjectNode messageFields(ChatMessage message) {
        var fields = mapper.createObjectNode().put("role", message.type().name());
        if (message instanceof SystemMessage system) {
            fields.put("text", system.text());
        } else if (message instanceof UserMessage user) {
            fields.put("text", user.singleText());
        } else if (message instanceof AiMessage assistant) {
            fields.put("text", assistant.text());
            var calls = fields.putArray("toolCalls");
            assistant.toolExecutionRequests().forEach(call -> calls.addObject()
                    .put("id", call.id()).put("name", call.name()).put("arguments", call.arguments()));
        } else if (message instanceof ToolExecutionResultMessage result) {
            fields.put("id", result.id()).put("name", result.toolName()).put("text", result.text());
        }
        return fields;
    }

    private void write(String event, Object payload) {
        try {
            out.println("TRACE " + event + " " + mapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            out.println("TRACE " + event + " serialization failed");
        }
    }
}
