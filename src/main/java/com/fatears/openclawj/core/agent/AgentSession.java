package com.fatears.openclawj.core.agent;

import com.fatears.openclawj.core.session.SessionState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.List;

/**
 * Orchestrates a single conversation session.
 * <p>
 * Core responsibilities:
 * <ul>
 *   <li>Maintain session state (messages)</li>
 *   <li>Build prompts from state + system prompt</li>
 *   <li>Invoke LLM via ChatClient</li>
 *   <li>Handle tool calling loop (delegated to ChatClient for now)</li>
 * </ul>
 * <p>
 * Future enhancement: switch to {@link org.springframework.ai.chat.model.ChatModel}
 * for manual tool-calling loop implementation (learning exercise).
 */
public class AgentSession {

    private final ChatClient chatClient;
    private final AgentDef agentDef;
    private final SessionState state;

    public AgentSession(ChatClient chatClient, AgentDef agentDef) {
        this.chatClient = chatClient;
        this.agentDef = agentDef;
        this.state = new SessionState(agentDef.name());
    }

    /**
     * Sends a user message and returns the assistant's response.
     * <p>
     * This method implements the core chat loop:
     * <ol>
     *   <li>Add user message to state</li>
     *   <li>Build prompt from message history</li>
     *   <li>Call LLM (Spring AI handles tool-calling internally)</li>
     *   <li>Add assistant response to state</li>
     *   <li>Return content</li>
     * </ol>
     *
     * @param userMessage the user's input
     * @return the assistant's text response
     */
    public String chat(String userMessage) {
        // 1. Add user message to state
        state.addMessage(new UserMessage(userMessage));

        // 2. Build prompt with full message history
        List<Message> history = state.getMessages();

        // 3. Call LLM via ChatClient
        //    Spring AI automatically handles the tool-calling loop internally:
     //    if the model returns tool_calls, ChatClient executes them and
        //    re-invokes the model with results until a final text response is produced.
        String response = chatClient.prompt()
                .messages(history)
                .call()
                .content();

        // 4. Add assistant response to state
        //    Note: when tools are used, ChatClient's internal loop already
        //    consumed the tool messages; only the final assistant message
        //    is returned here. For full transparency, consider switching to
        //    ChatModel low-level API in a future iteration.
        state.addMessage(new AssistantMessage(response));

        return response;
    }

    public SessionState getState() {
        return state;
    }

    public AgentDef getAgentDef() {
        return agentDef;
    }
}
