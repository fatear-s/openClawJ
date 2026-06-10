package com.fatears.openclawj.core.agent;

/**
 * Agent definition loaded from an agent.md file.
 * Mirrors the Python project's AgentDef concept.
 *
 * @param name          Agent identifier
 * @param description   Short description from frontmatter
 * @param allowSkills   Whether skills are enabled for this agent
 * @param systemPrompt  The markdown body serving as the system prompt
 */
public record AgentDef(
        String name,
        String description,
        boolean allowSkills,
        String systemPrompt
) {
}
