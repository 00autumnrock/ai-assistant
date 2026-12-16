# 知言 · AI 助手

用 Java 17、Spring Boot 和 LangChain4j 实现技术文档问答。用户可以追问、让助手把对话整理成问答写回知识库，也可以调用邮件和联网搜索工具。

## 一次提问如何找到依据

如果问题同时提到具体类名和一个模糊的故障现象，BM25 可以找到类名，向量检索则用来匹配意思相近的表述。两路共用 ParadeDB 中的文档片段。

1. 按 Markdown 三级标题切分问答，保留来源文件名。用 text-embedding-v4 生成 1024 维向量。
2. [混合检索](AiService/src/main/java/com/shanyangcode/aiservice/rag/retriever/HybridContentRetriever.java)从 pgvector 和 BM25 各取最多 20 条。按名次计算 RRF 分数，参数 k 为 60，合并去重后保留最多 20 条。
3. [精排](AiService/src/main/java/com/shanyangcode/aiservice/rag/retriever/RerankingContentRetriever.java)调用 qwen3-rerank，取分数达到 0.2 的前 5 条。全部低于阈值时仍取分数最高的 5 条。精排请求失败时沿用融合顺序。

[知识整理流程](AiService/src/main/resources/skills/kb-curator/SKILL.md)约定写入前先检索已有条目。遇到相同问题的新答案，先让用户确认如何处理。

## 检索实验

对同一组 164 道完全可答题，分别统计第一条命中、前五条至少命中一组证据、前五条找全所有证据组的题数。一个证据组内允许多个等价片段。

| 方案 | 首条命中 | 前五命中 | 前五找全 |
| --- | ---: | ---: | ---: |
| A 向量 | 145 | 160 | 139 |
| B 向量 + BM25 + RRF | 145 | 163 | 140 |
| D 向量 + 精排 | 148 | 162 | 147 |
| C 向量 + BM25 + RRF + 精排 | 149 | 164 | 151 |

单看前五命中，C 覆盖了所有问题。但仍有 13 题缺少部分依据。固定混合召回后加入精排，找全题数从 140 增至 151。

## 生成质量和代价

用随机种子 42 分层抽取 45 道单片段题和 15 道多片段题，比较同一问题在 A 和 C 下的回答。Ragas 的 60 对评分均值如下。

| 指标 | A | C |
| --- | ---: | ---: |
| 上下文精确率 | 0.8325 | 0.9102 |
| 上下文召回率 | 0.8403 | 0.8778 |
| 忠实度 | 0.8853 | 0.9264 |
| 答案相关性 | 0.8332 | 0.8494 |
| 答案正确性 | 0.6910 | 0.7235 |
| 平均输入 Token | 766 | 922 |

另测 15 道无依据问题，A、C 分别正确拒答 14、15 道。样本较少，结果仅代表本轮测试。自动评分受裁判模型影响。

### 在本地核对

在仓库根目录用 Python 3 运行 `python evaluation/replay.py`。脚本读取匿名片段编号和逐题分数，无需 API Key。实验库含 746 条主文档片段和 12 条其他片段。仓库仅附[示例文档](AiService/src/main/resources/docs/KnowChat.md)，可复算上述检索表和配对均值，无法用示例库重现原始问答。

## 开发环境

- JDK 17、Maven 3.9。在根目录运行 `mvn -pl AiService -am test-compile`。
- 准备 Redis、ParadeDB（pgvector 与 pg_search）、Nacos 和模型服务。参考[开发配置](AiService/src/main/resources/application-dev.yml)设置端口和数据库，向量表需配置中文 BM25 索引。
- 将 [.env.example](.env.example) 中的变量配置到系统或 IDE，按需设置 RAG_DOCS_PATH。以仓库根目录作为工作目录启动 AiServiceApplication。
- 本地评测接口为 `POST /api/ai/eval/rag`，请求体示例为 `{"question":"如何比较两种检索策略？"}`。返回问题、回答和参考片段。其余[诊断接口](AiService/src/main/java/com/shanyangcode/aiservice/ragas)用于开发环境。调用模型会产生费用，请勿将评测接口直接暴露到公网。
