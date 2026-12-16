package com.shanyangcode.aiservice;

import com.shanyangcode.aiservice.ai.ConversationChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.AiMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConversationChatMemoryTest {
    @Test void windowEvictionStillStartsWithAUserTurn() {
        var memory = new ConversationChatMemory(MessageWindowChatMemory.withMaxMessages(3));
        memory.add(UserMessage.from("first"));
        memory.add(AiMessage.from("first answer"));
        memory.add(UserMessage.from("second"));
        memory.add(AiMessage.from("second answer"));
        assertEquals(2, memory.messages().size());
        assertInstanceOf(UserMessage.class, memory.messages().get(0));
        assertEquals("second", ((UserMessage)memory.messages().get(0)).singleText());
    }
}
