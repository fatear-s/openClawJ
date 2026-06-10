package com.fatears.openclawj.core.agent;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Loads agent definitions from agent.md files.
 * <p>
 * Expected file format (YAML frontmatter + Markdown body):
 * <pre>
 * ---
 * name: default
 * description: A helpful assistant
 * allow_skills: false
 * ---
 *
 * You are a helpful assistant...
 * </pre>
 */
@Service
public class AgentLoader {

    private static final String AGENTS_BASE = "agents/";
    private static final String AGENT_FILE = "agent.md";

    /**
     * Loads an agent definition by name.
     *
     * @param agentName the agent directory name (e.g., "default")
     * @return the parsed AgentDef
     * @throws IOException if the file cannot be read
     */
    public AgentDef load(String agentName) throws IOException {
        String path = AGENTS_BASE + agentName + "/" + AGENT_FILE;
        Resource resource = new ClassPathResource(path);

        if (!resource.exists()) {
            throw new IOException("Agent definition not found: " + path);
        }

        String content = resource.getContentAsString(StandardCharsets.UTF_8);
        return parse(content, agentName);
    }

    /**
     * Parses agent.md content into an AgentDef.
     */
    private AgentDef parse(String content, String fallbackName) {
        String trimmed = content.trim();

        if (!trimmed.startsWith("---")) {
            // No frontmatter: entire content is the system prompt
            return new AgentDef(fallbackName, "No description", false, trimmed);
        }

        int frontmatterEnd = trimmed.indexOf("---", 3);
        if (frontmatterEnd == -1) {
            return new AgentDef(fallbackName, "No description", false, trimmed);
        }

        String frontmatter = trimmed.substring(3, frontmatterEnd).trim();
        String body = trimmed.substring(frontmatterEnd + 3).trim();

        // Simple key-value extraction from frontmatter
        String name = extractValue(frontmatter, "name", fallbackName);
        String description = extractValue(frontmatter, "description", "No description");
        boolean allowSkills = Boolean.parseBoolean(extractValue(frontmatter, "allow_skills", "false"));

        return new AgentDef(name, description, allowSkills, body);
    }

    private String extractValue(String yamlBlock, String key, String defaultValue) {
        for (String line : yamlBlock.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith(key + ":")) {
                String value = trimmed.substring(key.length() + 1).trim();
                return value.isEmpty() ? defaultValue : value;
            }
        }
        return defaultValue;
    }
}
