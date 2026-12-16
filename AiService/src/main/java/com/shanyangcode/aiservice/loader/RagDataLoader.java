package com.shanyangcode.aiservice.loader;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Order(1)
@Component
@Slf4j

public class RagDataLoader  implements CommandLineRunner {
    @Value("${rag.docs-path}")
    private String docsPath;
    @Resource
    private EmbeddingStoreIngestor embeddingStoreIngestor;
    @Resource
    private org.springframework.data.redis.core.StringRedisTemplate redis;
    @Resource
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    @Value("${pgvector.table}")
    private String table;

    @Override
    public void run(String... args) {
        log.info("RAG - 开始加载本地基础文档，路径：{}", docsPath);
        try {
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(docsPath);
            if (!documents.isEmpty()) {
                for (Document document : documents) {
                    String fileName = document.metadata().getString("file_name");
                    String hash = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                            .digest(document.text().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                    String key = "rag:document:" + table + ":" + fileName;
                    if (hash.equals(redis.opsForValue().get(key))) continue;
                    if (!table.matches("[a-zA-Z_][a-zA-Z0-9_]*")) throw new IllegalArgumentException("非法知识表名称");
                    jdbcTemplate.update("DELETE FROM " + table + " WHERE metadata::jsonb ->> 'file_name' = ?", fileName);
                    embeddingStoreIngestor.ingest(document);
                    redis.opsForValue().set(key, hash);
                }
                log.info("RAG - 本地文档加载完成，共加载 {} 个文档", documents.size());
            } else {
                log.warn("RAG - 指定路径下未发现文档");
            }
        } catch (Exception e) {
            log.error("RAG - 加载本地文档失败", e);
        }
    }

    }
