package com.shanyangcode.aiservice.ragas;

import com.shanyangcode.aiservice.rag.retriever.HybridContentRetriever;
import com.shanyangcode.aiservice.rag.retriever.RerankingContentRetriever;
import dev.langchain4j.model.scoring.ScoringModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import org.springframework.beans.factory.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Profile("dev")
@RestController
@RequestMapping("/eval")
public class EvidenceTraceController {
    @Autowired @Qualifier("vectorContentRetriever") private ContentRetriever vector;
    @Autowired @Qualifier("bm25ContentRetriever") private ContentRetriever bm25;
    @Autowired private ScoringModel model;
    @Value("${rag.recall-top-n:20}") private int n;
    @Value("${rag.rerank-top-k:5}") private int k;
    @Value("${rag.rerank-min-score:0.2}") private double min;

    private List<String> top(List<Content> hits) {
        return hits.stream().limit(k).map(c -> c.textSegment().text()).toList();
    }

    @PostMapping("/evidence-trace")
    public Map<String,Object> audit(@RequestBody Map<String,String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank() || question.length()>1000 || k!=5 || n!=20)
            throw new IllegalArgumentException("Check question and retrieval configuration");
        Query query = Query.from(question);
        long start = System.nanoTime();
        var a = vector.retrieve(query);
        long v = System.nanoTime();
        var keywords = bm25.retrieve(query);
        long m = System.nanoTime();
        var b = new HybridContentRetriever(q -> a, q -> keywords, n, 60).retrieve(query);
        long h = System.nanoTime();
        var out = new LinkedHashMap<String,Object>();
        out.put("status", b.size()<2 ? "skip" : "error");
        ScoringModel checked = (segments, text) -> {
            var response = model.scoreAll(segments,text);
            var scores = response.content();
            if (scores.size()!=segments.size() || scores.stream().anyMatch(x->x==null || !Double.isFinite(x)))
                throw new IllegalStateException("Invalid reranking scores");
            out.put("status", scores.stream().allMatch(x->x<min) ? "below_threshold" : "ok");
            out.put("scores", List.copyOf(scores)); return response;
        };
        var c = new RerankingContentRetriever(q -> b, checked,k,min).retrieve(query);
        long end = System.nanoTime();
        out.put("question",question);
        out.put("vector", a.stream().map(x -> x.textSegment().text()).toList());
        out.put("bm25", keywords.stream().map(x -> x.textSegment().text()).toList());
        out.put("rrf", b.stream().map(x -> x.textSegment().text()).toList());
        out.put("A",top(a));out.put("B",top(b));out.put("C",top(c));
        out.put("counts",List.of(a.size(),keywords.size(),b.size()));
        out.put("stageMs",List.of((v-start)/1e6,(m-v)/1e6,(h-m)/1e6,(end-h)/1e6));
        out.put("minScore",min);
        return out;
    }
}
