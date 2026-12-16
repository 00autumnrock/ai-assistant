package com.shanyangcode.aiservice.ai;

import com.shanyangcode.aiservice.skill.SkillTool;
import com.shanyangcode.aiservice.tool.EmailTool;
import com.shanyangcode.aiservice.tool.RagTool;
import com.shanyangcode.aiservice.tool.TimeTool;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import dev.langchain4j.service.AiServices;

import java.util.List;

@Configuration
public class AiChatService {
    @Resource
    private ChatModel chatModel;
    @Resource
    private McpToolProvider McpToolProvider;
    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;

    @Resource
    private RagTool ragTool;

    @Resource
    private EmailTool emailTool;

    @Resource
    private StreamingChatModel streamingChatModel;


    @Resource
    @Qualifier("rerankingContentRetriever")
    private ContentRetriever rerankingContentRetriever;

    @Resource
    private SkillTool skillTool;

    @Bean
    public AiChat aiChat() throws java.io.IOException {
        String systemPrompt = new org.springframework.core.io.ClassPathResource("system-prompt/chat-bot.txt")
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8) + "\n\n" + skillTool.catalog();

        return AiServices.builder(AiChat.class)
                .systemMessageProvider(memoryId -> systemPrompt)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)
                .contentRetriever(rerankingContentRetriever)
                .chatMemoryProvider(memoryId -> new ConversationChatMemory(MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .chatMemoryStore(redisChatMemoryStore)
                        .maxMessages(20)
                        .build()))
                .tools(new TimeTool() , ragTool , emailTool,skillTool)
                .toolProvider(McpToolProvider)
                .build();
    }
}
