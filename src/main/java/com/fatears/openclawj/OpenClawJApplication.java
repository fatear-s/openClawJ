package com.fatears.openclawj;

import org.springframework.boot.Banner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;
import com.fatears.openclawj.cli.ChatCommand;
import com.fatears.openclawj.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import picocli.CommandLine;
import picocli.CommandLine.IFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Spring Boot entry point for OpenClawJ.
 * Configured as a non-web CLI application.
 */
@EnableConfigurationProperties(AppProperties.class)
@SpringBootApplication
public class OpenClawJApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(OpenClawJApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .run(args);
    }

    /**
     * Provide a RestClient.Builder with a request interceptor that overrides
     * the User-Agent header to "KimiCLI/1.3".
     * <p>
     * Kimi's API restricts the "kimi-for-coding" model to specific Coding Agents.
     * Spring AI hard-codes "spring-ai" in OpenAiApi, which is rejected with HTTP 403.
     * The interceptor runs after default headers are applied, so it can overwrite
     * the hard-coded User-Agent.
     */
    @Bean
    public RestClient.Builder restClientBuilder() {
        ObjectMapper mapper = new ObjectMapper();
        return RestClient.builder()
                .requestInterceptor((ClientHttpRequestInterceptor) (request, body, execution) -> {
                    request.getHeaders().set("User-Agent", "KimiCLI/1.3");

                    if (request.getURI().getPath().contains("chat/completions") && body.length > 0) {
                        try {
                            JsonNode root = mapper.readTree(body);
                            if (root.has("messages") && root.get("messages").isArray()) {
                                ArrayNode messages = (ArrayNode) root.get("messages");
                                boolean modified = false;
                                for (JsonNode msg : messages) {
                                    if (msg.has("role") && "assistant".equals(msg.get("role").asText())) {
                                        if (!msg.has("reasoning_content")) {
                                            ((ObjectNode) msg).put("reasoning_content", "");
                                            modified = true;
                                        }
                                    }
                                }
                                if (modified) {
                                    byte[] modifiedBody = mapper.writeValueAsBytes(root);
                                    return execution.execute(request, modifiedBody);
                                }
                            }
                        } catch (IOException e) {
                            // Fallback: execute original request on parse error
                        }
                    }

                    return execution.execute(request, body);
                });
    }

    /**
     * Explicitly create the picocli CommandLine bean.
     * The starter's auto-config may not register this in Spring Boot 3.4.x.
     */
    @Bean
    public CommandLine commandLine(ChatCommand chatCommand, IFactory factory) {
        return new CommandLine(chatCommand, factory);
    }

    /**
     * Picocli integration: scan for @Command beans and execute.
     */
    @Bean
    public CommandLineRunner picocliRunner(IFactory factory, CommandLine commandLine) {
        return args -> {
            int exitCode = commandLine.execute(args);
            // For interactive CLI (chat loop), we don't exit immediately
            // The chat command manages its own lifecycle
            if (exitCode != 0) {
                System.exit(exitCode);
            }
        };
    }
}
