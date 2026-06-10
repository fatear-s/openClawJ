package com.fatears.openclawj.tools;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.TimeUnit;

/**
 * Built-in tools for file operations and shell execution.
 * <p>
 * These are plain Java methods that get wrapped into {@link org.springframework.ai.model.tool.ToolCallback}
 * instances by {@link com.fatears.openclawj.config.ToolConfig}.
 * <p>
 * Keeping tool logic separate from framework annotations makes testing easier
 * and mirrors the Python project's separation of concerns.
 */
@Component
public class BuiltinTools {

    private static final long BASH_TIMEOUT_SECONDS = 30;

    /**
     * Reads the contents of a file.
     *
     * @param path absolute path to the file
     * @return file contents as UTF-8 string
     * @throws IOException if the file cannot be read
     */
    public String read(String path) throws IOException {
        Path target = Path.of(path).toAbsolutePath().normalize();
        return Files.readString(target, StandardCharsets.UTF_8);
    }

    /**
     * Writes content to a file, creating it if necessary.
     *
     * @param path    absolute path to the file
     * @param content content to write
     * @return confirmation message
     * @throws IOException if the file cannot be written
     */
    public String write(String path, String content) throws IOException {
        Path target = Path.of(path).toAbsolutePath().normalize();
        Files.createDirectories(target.getParent());
        Files.writeString(target, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return "File written successfully: " + target;
    }

    /**
     * Replaces old text with new text in a file.
     *
     * @param path    absolute path to the file
     * @param oldText text to find
     * @param newText text to replace with
     * @return confirmation message
     * @throws IOException if the file cannot be read or written
     */
    public String edit(String path, String oldText, String newText) throws IOException {
        Path target = Path.of(path).toAbsolutePath().normalize();
        String content = Files.readString(target, StandardCharsets.UTF_8);
        if (!content.contains(oldText)) {
            return "Error: old_text not found in file";
        }
        String updated = content.replace(oldText, newText);
        Files.writeString(target, updated, StandardCharsets.UTF_8);
        return "File edited successfully: " + target;
    }

    /**
     * Executes a shell command and returns stdout.
     *
     * @param command the shell command to execute
     * @return command stdout (or stderr merged)
     * @throws Exception if execution fails or times out
     */
    public String bash(String command) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("sh", "-c", command);
        pb.directory(Path.of(System.getProperty("user.dir")).toFile());
        pb.redirectErrorStream(true);

        Process process = pb.start();
        boolean finished = process.waitFor(BASH_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        if (!finished) {
            process.destroyForcibly();
            return "Error: Command timed out after " + BASH_TIMEOUT_SECONDS + " seconds\nPartial output:\n" + output;
        }

        return output;
    }
}
