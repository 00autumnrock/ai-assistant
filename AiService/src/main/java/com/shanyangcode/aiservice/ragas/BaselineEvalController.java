package com.shanyangcode.aiservice.ragas;

import com.shanyangcode.aiservice.monitor.MonitorContext;
import com.shanyangcode.aiservice.monitor.MonitorContextHolder;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@org.springframework.context.annotation.Profile("dev")
@RestController
@RequestMapping("/eval")
public class BaselineEvalController {
    private static final Long EVAL_USER_ID = 0L;
    private static final Long EVAL_SESSION_ID = 0L;

    @org.springframework.beans.factory.annotation.Autowired
    @Qualifier("vectorContentRetriever")
    private ContentRetriever vector;
    @org.springframework.beans.factory.annotation.Autowired
    @Qualifier("hybridContentRetriever")
    private ContentRetriever hybrid;
    @org.springframework.beans.factory.annotation.Value("${rag.rerank-top-k:5}")
    private int topK;
    @Resource
    private ChatModel chatModel;
    @PostMapping("/baseline/{mode:vector|hybrid}")
    public Map<String , Object> evalRag(@org.springframework.web.bind.annotation.PathVariable("mode") String mode, @RequestBody Map<String , String> body){
        String question = body.get("question");
        MonitorContextHolder.setContext(MonitorContext.builder().userId(EVAL_USER_ID).sessionId(EVAL_SESSION_ID).build());
        try {
            ContentRetriever retriever = "vector".equals(mode) ? vector : hybrid;
            List<Content> contents = retriever.retrieve(Query.from(question)).stream().limit(topK).toList();
            List<String> contexts = contents.stream().map(c -> c.textSegment().text()).collect(Collectors.toList());
            String joinedContext = contexts.isEmpty()? "(未检索到任何资料)" : String.join("\n\n---\n\n", contexts);
            String prompt = """
                    你是"知言"知识库问答助手。请严格根据下面的【参考资料】回答用户问题，并遵守以下要求：
                    
                                        1.【忠于资料】只依据参考资料作答，不得编造、推测或补充资料中未提及的信息；若参考资料中找不到答案，直接回答「根据现有资料无法回答」，此时无需复述问题。
                                        2.【自包含】能作答时，先用一句话把问题所问的核心对象/主语复述进来，再给结论，让人单看这句答案就知道在回答什么：
                                           - 问"第五节课什么时候录的？" → 答"第五节课录制于 2026-1-28。"（不要只回"2026-1-28"）
                                           - 问"类型安全上有什么好处？" → 答"LangChain4j 在类型安全上的好处是编译期类型检查，可减少运行时错误。"
                                        3.【精炼】在自包含的前提下保持简洁，一般 1~3 句即可，不啰嗦、不堆砌无关内容。
                    
                                        【参考资料】
                                        %s
                    
                                        【用户问题】
                                        %s
                                        """.formatted(joinedContext, question);
            String answer = chatModel.chat(prompt);
            log.info("RAG 基线 [{}] - Q: {} | 命中上下文 {} 条", mode, question, contexts.size());
            return Map.of(
                    "mode", mode,
                    "question" , question,
                    "answer" , answer,
                    "contexts" , contexts
            );
        }finally {
            MonitorContextHolder.clearContext();
        }

    }
}
