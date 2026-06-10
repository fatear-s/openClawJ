package com.fatears.openclawj.core.session;

import org.springframework.ai.chat.messages.Message;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Pure state container for a chat session.
 * <p>
 * Mirrors the Python SessionState: holds session_id, agent reference, and messages.
 * Designed to be immutable-friendly: messages are stored in a list that can be
 * replaced (e.g., after context compaction).
 */
public class SessionState {

    private final String sessionId;
    private final String agentName;
    private final Instant createdAt;
    private List<Message> messages;

    public SessionState(String agentName) {
        this.sessionId = UUID.randomUUID().toString();
        this.agentName = agentName;
        this.createdAt = Instant.now();
        this.messages = new ArrayList<>();
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getAgentName() {
        return agentName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public void addMessage(Message message) {
        this.messages.add(message);
    }

    public void replaceMessages(List<Message> newMessages) {
        this.messages = new ArrayList<>(newMessages);
    }

    public int getMessageCount() {
        return messages.size();
    }

    @Override
    public String toString() {
        return "SessionState{" +
                "sessionId='" + sessionId + '\'' +
                ", agentName='" + agentName + '\'' +
                ", messageCount=" + messages.size() +
                ", createdAt=" + createdAt +
                '}';
    }
}
