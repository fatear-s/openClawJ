package com.fatears.openclawj.config;

import com.fatears.openclawj.tools.BuiltinTools;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.util.List;

/**
 * Spring configuration for tool callbacks.
 * <p>
 * Wraps {@link BuiltinTools} methods into Spring AI {@link ToolCallback} instances
 * that can be registered with {@link org.springframework.ai.chat.client.ChatClient}.
 * <p>
 * <strong>Note:</strong> Spring AI 1.0.0.M6 API for creating tool callbacks may vary.
 * If {@code FunctionToolCallback.builder()} is unavailable in your exact version,
 * switch to manual {@link ToolCallback} implementations.
 */
@Configuration
public class ToolConfig {

    public record ReadInput(String path) {}
    public record WriteInput(String path, String content) {}
    public record EditInput(String path, String oldText, String newText) {}
    public record BashInput(String command) {}

    @Bean
    public ToolCallback readTool(BuiltinTools tools) {
        return org.springframework.ai.tool.function.FunctionToolCallback.builder("read", (ReadInput input) -> {
            try {
                return tools.read(input.path());
            } catch (IOException e) {
                return "Error reading file: " + e.getMessage();
            }
        })
                .description("Read the contents of a file at the given absolute path")
                .inputType(ReadInput.class)
                .build();
    }

    @Bean
    public ToolCallback writeTool(BuiltinTools tools) {
        return org.springframework.ai.tool.function.FunctionToolCallback.builder("write", (WriteInput input) -> {
            try {
                return tools.write(input.path(), input.content());
            } catch (IOException e) {
                return "Error writing file: " + e.getMessage();
            }
        })
                .description("Write content to a file at the given absolute path")
                .inputType(WriteInput.class)
                .build();
    }

    @Bean
    public ToolCallback editTool(BuiltinTools tools) {
        return org.springframework.ai.tool.function.FunctionToolCallback.builder("edit", (EditInput input) -> {
            try {
                return tools.edit(input.path(), input.oldText(), input.newText());
            } catch (IOException e) {
                return "Error editing file: " + e.getMessage();
            }
        })
                .description("Replace old_text with new_text in a file")
                .inputType(EditInput.class)
                .build();
    }

    @Bean
    public ToolCallback bashTool(BuiltinTools tools) {
        return org.springframework.ai.tool.function.FunctionToolCallback.builder("bash", (BashInput input) -> {
            try {
                return tools.bash(input.command());
            } catch (Exception e) {
                return "Error executing command: " + e.getMessage();
            }
        })
                .description("Execute a shell command and return its output")
                .inputType(BashInput.class)
                .build();
    }

    @Bean
    public List<ToolCallback> toolCallbacks(List<ToolCallback> callbacks) {
        return callbacks;
    }
}
