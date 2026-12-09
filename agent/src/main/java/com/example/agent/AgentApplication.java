package com.example.agent;

import com.example.agent.cli.CommandProcessor;
import com.example.agent.client.UserApiClient;
import com.example.agent.config.AgentConfig;
import com.example.agent.output.ResultFormatter;
import com.example.agent.tools.UserApiTools;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Arrays;

public final class AgentApplication {
    public static void main(String[] args) {
        boolean verbose = args.length > 0 && args[0].equals("-v");
        String command = String.join(" ", Arrays.copyOfRange(args, verbose ? 1 : 0, args.length)).strip();
        if (command.isEmpty()) {
            System.err.println("Usage: user-api-agent [-v] <command>");
            System.exit(2);
            return;
        }

        AgentConfig config;
        try {
            config = AgentConfig.fromEnvironment(System.getenv());
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            System.exit(3);
            return;
        }

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        UserApiTools tools = new UserApiTools(new UserApiClient(config.userApiUrl(), mapper));
        ResultFormatter formatter = new ResultFormatter(mapper);
        int status = new CommandProcessor(config.assistant(tools), tools, formatter)
                .run(command, verbose, System.out);
        System.exit(status);
    }
}
