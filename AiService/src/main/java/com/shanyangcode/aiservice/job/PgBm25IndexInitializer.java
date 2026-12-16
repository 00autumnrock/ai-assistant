package com.shanyangcode.aiservice.job;

import com.shanyangcode.aiservice.common.ErrorCode;
import com.shanyangcode.aiservice.exeception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@Slf4j
public class PgBm25IndexInitializer implements CommandLineRunner {
    @Resource
    private JdbcTemplate jdbcTemplate;
    @Value("${pgvector.table}")
    private String table;
    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS pg_search");
            String indexName = table + "_bm25_idx";
            jdbcTemplate.execute("DROP INDEX IF EXISTS " + indexName);
            jdbcTemplate.execute("CREATE INDEX " + indexName + " ON " + table + " "
                    + "USING bm25(embedding_id , (text::pdb.chinese_compatible))"
                    + "WITH (key_field = 'embedding_id')"
            );
            log.info("BM25 索引创建完成：{}", indexName);
        }
     catch (Exception e) {
            log.error("创建 BM25 索引失败,请确认使用了paradeDB并能启用 pg_search 扩展", e);
     }
    }
}
