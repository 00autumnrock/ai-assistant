package com.shanyangcode.aiservice.ai;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.ArrayList;
import java.util.List;

/** Keep a trimmed window valid for providers that require a user message first. */
public class ConversationChatMemory implements ChatMemory {
    private final ChatMemory delegate;
    public ConversationChatMemory(ChatMemory delegate) { this.delegate = delegate; }
    @Override public Object id() { return delegate.id(); }
    @Override public void add(ChatMessage message) { delegate.add(message); }
    @Override public void clear() { delegate.clear(); }
    @Override public List<ChatMessage> messages() {
        var messages = new ArrayList<>(delegate.messages());
        int start = 0;
        while (start < messages.size() && messages.get(start) instanceof SystemMessage) start++;
        while (start < messages.size() && !(messages.get(start) instanceof UserMessage)) messages.remove(start);
        return messages;
    }
}
