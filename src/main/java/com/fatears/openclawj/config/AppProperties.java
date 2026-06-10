package com.fatears.openclawj.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

/**
 * Application configuration properties under the "openclawj" prefix.
 */
@ConfigurationProperties(prefix = "openclawj")
public record AppProperties(AgentProperties agent) {

    @ConstructorBinding
    public AppProperties {
        if (agent == null) {
            agent = new AgentProperties("default", null);
        }
    }

    /**
     * Agent-related configuration.
     */
    public record AgentProperties(String defaultAgent, String agentsPath) {
    }
}
