package com.example.agent.cli;

import com.example.agent.ai.UserApiAssistant;
import com.example.agent.output.ResultFormatter;
import com.example.agent.tools.UserApiTools;

import java.io.PrintStream;

public final class CommandProcessor {
    private final UserApiAssistant assistant;
    private final UserApiTools tools;
    private final ResultFormatter formatter;

    public CommandProcessor(UserApiAssistant assistant, UserApiTools tools, ResultFormatter formatter) {
        this.assistant = assistant;
        this.tools = tools;
        this.formatter = formatter;
    }

    public int run(String command, boolean verbose, PrintStream out) {
        String reply = null;
        RuntimeException modelError = null;
        try {
            reply = assistant.chat(command);
        } catch (RuntimeException exception) {
            modelError = exception;
        }

        if (tools.failure() != null) {
            var failure = tools.failure();
            String message = formatter.describe(failure.exception());
            String action = message.startsWith("Connection refused at ") ? command : failure.action();
            out.println(formatter.error(tools.redact(action), tools.redact(message)));
            return 1;
        }
        if (tools.lastSuccess() != null) {
            var result = tools.lastSuccess();
            String action = brief(reply) ? reply.strip() : result.action();
            out.println(formatter.success(tools.redact(action), result.body(), verbose));
            return 0;
        }

        if (modelError != null) {
            // Provider exceptions can quote credentials or the original prompt.
            out.println(formatter.error("Process user command",
                    "Model request failed (" + modelError.getClass().getSimpleName() + ")"));
        } else {
            out.println(formatter.error("Process user command",
                    "Agent could not determine which tool to use" + (brief(reply) && reply.startsWith("Missing: ") ? ". " + reply.strip() : "")));
        }
        return 1;
    }

    private static boolean brief(String text) {
        return text != null && !text.isBlank() && text.length() <= 160 && text.lines().count() == 1;
    }
}
