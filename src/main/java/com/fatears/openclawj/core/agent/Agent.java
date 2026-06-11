package com.fatears.openclawj.core.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Factory for creating {@link AgentSession} instances.
 * <p>
 * An Agent holds the shared dependencies (ChatModel, tools, loader) and
 * creates a new session for each conversation.
 */
@Component
public class Agent {

    private final ChatModel chatModel;
    private final List<ToolCallback> tools;
    private final AgentLoader agentLoader;

    @Autowired
    public Agent(ChatModel chatModel, List<ToolCallback> tools, AgentLoader agentLoader) {
        this.chatModel = chatModel;
        this.tools = tools;
        this.agentLoader = agentLoader;
    }

    /**
     * Creates a new session for the given agent definition.
     *
     * @param agentName the agent name (directory under agents/)
     * @return a new AgentSession ready for chat
     * @throws IOException if the agent definition cannot be loaded
     */
    public AgentSession newSession(String agentName) throws IOException {
        AgentDef def = agentLoader.load(agentName);

        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultSystem(def.systemPrompt())
                .defaultToolCallbacks(tools)
                .build();

        return new AgentSession(chatClient, def);
    }
}
