package com.shanyangcode.aiservice.ai;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiConversationHistory {
    private final JdbcTemplate jdbc;

    @PostConstruct
    public void initialize() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS ai_conversation_message (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, user_id BIGINT NOT NULL, session_id BIGINT NOT NULL, role VARCHAR(16) NOT NULL, content TEXT NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        jdbc.execute("CREATE INDEX IF NOT EXISTS ai_conversation_message_session_idx ON ai_conversation_message(user_id, session_id, id)");
    }

    @Transactional
    public void record(Long userId, Long sessionId, String question, String answer) {
        jdbc.update("INSERT INTO ai_conversation_message(user_id,session_id,role,content) VALUES (?,?,'user',?)", userId, sessionId, question);
        jdbc.update("INSERT INTO ai_conversation_message(user_id,session_id,role,content) VALUES (?,?,'assistant',?)", userId, sessionId, answer);
    }

    public List<Map<String,String>> list(Long userId, Long sessionId) {
        return jdbc.query("SELECT * FROM (SELECT id,role,content,created_at FROM ai_conversation_message WHERE user_id=? AND session_id=? ORDER BY id DESC LIMIT 500) recent ORDER BY id", (rs,row) -> Map.of("id", "ai-" + rs.getLong("id"), "role", rs.getString("role"), "content", rs.getString("content"), "createdAt", rs.getTimestamp("created_at").toInstant().toString()), userId, sessionId);
    }
}
