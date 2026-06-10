package com.fatears.openclawj.cli;

import com.fatears.openclawj.config.AppProperties;
import com.fatears.openclawj.core.agent.Agent;
import com.fatears.openclawj.core.agent.AgentSession;
import org.fusesource.jansi.Ansi;
import org.fusesource.jansi.AnsiConsole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Main CLI command. Running the application enters an interactive chat loop.
 */
@Component
@Command(
        name = "openclawj",
        mixinStandardHelpOptions = true,
        version = "openClawJ 0.1.0",
        description = "OpenClawJ - An AI Agent CLI built with Spring AI"
)
public class ChatCommand implements Runnable {

    @Option(names = {"-a", "--agent"}, description = "Agent definition to use", defaultValue = "")
    private String agentName;

    @Autowired
    private Agent agent;

    @Autowired
    private AppProperties appProperties;

    @Override
    public void run() {
        AnsiConsole.systemInstall();

        String selectedAgent = agentName.isBlank()
                ? appProperties.agent().defaultAgent()
                : agentName;

        System.out.println(Ansi.ansi()
                .fg(Ansi.Color.CYAN)
                .a("╔══════════════════════════════════════╗").newline()
                .a("║     Welcome to OpenClawJ v0.1.0      ║").newline()
                .a("╚══════════════════════════════════════╝")
                .reset().newline()
                .fg(Ansi.Color.YELLOW)
                .a("Agent: ").a(selectedAgent).newline()
                .a("Type 'exit' or 'quit' to leave.").newline()
                .reset());

        try {
            AgentSession session = agent.newSession(selectedAgent);
            runChatLoop(session);
        } catch (IOException e) {
            System.err.println(Ansi.ansi().fg(Ansi.Color.RED)
                    .a("Failed to load agent: ").a(e.getMessage())
                    .reset());
        } finally {
            AnsiConsole.systemUninstall();
        }
    }

    private void runChatLoop(AgentSession session) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print(Ansi.ansi().fg(Ansi.Color.GREEN).a("> ").reset());
            System.out.flush();

            String input;
            try {
                input = reader.readLine();
            } catch (IOException e) {
                System.err.println("Error reading input: " + e.getMessage());
                break;
            }

            if (input == null) {
                break; // EOF
            }

            String trimmed = input.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            if (isExitCommand(trimmed)) {
                System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("Goodbye!").reset());
                break;
            }

            if (isSlashCommand(trimmed)) {
                handleSlashCommand(trimmed);
                continue;
            }

            try {
                String response = session.chat(trimmed);
                System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a(response).reset().newline());
            } catch (Exception e) {
                System.out.println(Ansi.ansi().fg(Ansi.Color.RED)
                        .a("Error: ").a(e.getMessage())
                        .reset().newline());
            }
        }
    }

    private boolean isExitCommand(String input) {
        return "exit".equalsIgnoreCase(input)
                || "quit".equalsIgnoreCase(input)
                || "q".equalsIgnoreCase(input);
    }

    private boolean isSlashCommand(String input) {
        return input.startsWith("/");
    }

    private void handleSlashCommand(String input) {
        String[] parts = input.substring(1).split("\\s+", 2);
        String cmd = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        switch (cmd) {
            case "help" -> System.out.println(Ansi.ansi().fg(Ansi.Color.YELLOW)
                    .a("Available commands:").newline()
                    .a("  /help      Show this help message").newline()
                    .a("  /session   Show session info").newline()
                    .a("  /clear     Clear screen").newline()
                    .a("  exit       Quit the application").newline()
                    .reset());
            case "session" -> System.out.println(Ansi.ansi().fg(Ansi.Color.YELLOW)
                    .a("Session active.").newline()
                    .reset());
            case "clear" -> System.out.print("\033[H\033[2J");
            default -> System.out.println(Ansi.ansi().fg(Ansi.Color.RED)
                    .a("Unknown command: /").a(cmd).newline()
                    .a("Type /help for available commands.").newline()
                    .reset());
        }
    }
}
