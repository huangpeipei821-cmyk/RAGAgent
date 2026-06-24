package org.example.ragagent.agent;

import org.example.ragagent.llm.LlmService;
import org.example.ragagent.llm.PromptTemplateService;
import org.example.ragagent.retrieval.RetrievalPolicy;
import org.example.ragagent.retrieval.RetrievalResult;
import org.example.ragagent.retrieval.RetrievalService;
import org.example.ragagent.tool.AgentTool;
import org.example.ragagent.tool.ToolResult;
import org.example.ragagent.trace.TraceService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Agent 核心执行引擎 (Orchestrator)
 * 负责将决策规划、向量检索、工具调用、大模型生成以及链路追踪完整串联起来。
 * 构成了整个 RAG 系统的主业务流水线。
 */
@Service
public class AgentService {

    private final AgentDecisionService decisionService;
    private final RetrievalService retrievalService;
    private final RetrievalPolicy retrievalPolicy;
    private final LlmService llmService;
    private final PromptTemplateService promptTemplateService;
    private final TraceService traceService;
    private final List<AgentTool> tools;

    public AgentService(
            AgentDecisionService decisionService,
            RetrievalService retrievalService,
            RetrievalPolicy retrievalPolicy,
            LlmService llmService,
            PromptTemplateService promptTemplateService,
            TraceService traceService,
            List<AgentTool> tools
    ) {
        this.decisionService = decisionService;
        this.retrievalService = retrievalService;
        this.retrievalPolicy = retrievalPolicy;
        this.llmService = llmService;
        this.promptTemplateService = promptTemplateService;
        this.traceService = traceService;
        this.tools = tools;
    }

    /**
     * 核心处理流：响应用户的自然语言提问
     *
     * @param question 用户输入的原始问题
     * @return 包含最终回答、引用来源和执行轨迹的标准响应对象
     */
    public AgentResponse ask(String question) {
        // 1. 初始化链路追踪 (Trace)
        String traceId = UUID.randomUUID().toString();
        List<AgentTraceStep> traceSteps = new ArrayList<>();
        int step = 1;

        traceSteps.add(trace(step++, "USER_INPUT", "接收到用户问题", null, Map.of("question", question), Map.of()));

        // 2. 调用决策模块，规划当前请求的执行路径
        AgentDecision decision = decisionService.decide(question);

        traceSteps.add(trace(step++, "DECISION", decision.getReason(), null, Map.of("question", question),
                Map.of("action", decision.getAction(), "toolName", decision.getToolName() == null ? "" : decision.getToolName())));

        // 3. 安全与合规拦截
        if ("REFUSE".equals(decision.getAction())) {
            AgentResponse response = buildResponse(traceId, question, "抱歉，这个问题我不能回答。", true, List.of(), traceSteps);
            traceService.save(traceId, traceSteps);
            return response;
        }

        List<RetrievalResult> retrievalResults = new ArrayList<>();
        List<ToolResult> toolResults = new ArrayList<>();

        // 4. 根据决策，执行向量检索 (召回背景知识)
        if (shouldRetrieve(decision)) {
            retrievalResults = retrievalService.retrieve(question);
            traceSteps.add(trace(step++, "RETRIEVAL", "完成 Milvus 向量检索，返回 " + retrievalResults.size() + " 条结果",
                    null, Map.of("query", question), Map.of("resultCount", retrievalResults.size())));
        }

        // 5. 根据决策，调用外部工具 (获取系统或实时数据)
        if (shouldCallTool(decision)) {
            ToolResult toolResult = callTool(decision.getToolName(), question);
            toolResults.add(toolResult);
            traceSteps.add(trace(step++, "TOOL_CALL", "调用工具：" + toolResult.getToolName(), toolResult.getToolName(),
                    Map.of("input", question), Map.of("success", toolResult.isSuccess(), "result", toolResult.getResult())));
        }

        // 6. 质量兜底：检索证据不足时，降级为直接回答（让 LLM 用自身知识或工具结果）
        if (shouldRetrieve(decision) && !retrievalPolicy.hasEnoughEvidence(retrievalResults)) {
            String fallbackPrompt;
            String strategy;
            if (!toolResults.isEmpty()) {
                fallbackPrompt = promptTemplateService.buildAnswerPrompt(question, List.of(), toolResults);
                strategy = "tool_only";
            } else {
                fallbackPrompt = promptTemplateService.buildDirectAnswerPrompt(question);
                strategy = "direct_answer";
            }
            traceSteps.add(trace(step++, "FALLBACK", "检索证据不足，降级回答", null,
                    Map.of("question", question), Map.of("strategy", strategy)));

            String answer = llmService.chat(fallbackPrompt);
            traceSteps.add(trace(step, "FINAL_ANSWER", "生成最终回答", null,
                    Map.of("question", question), Map.of("answer", answer)));

            AgentResponse response = buildResponse(traceId, question, answer, false, toSources(retrievalResults), traceSteps);
            traceService.save(traceId, traceSteps);
            return response;
        }

        // 7. 将检索数据和工具结果组装为结构化的 Prompt
        String answerPrompt;
        if ("DIRECT_ANSWER".equals(decision.getAction())) {
            answerPrompt = promptTemplateService.buildDirectAnswerPrompt(question);
        } else {
            answerPrompt = promptTemplateService.buildAnswerPrompt(question, retrievalResults, toolResults);
        }
        traceSteps.add(trace(step++, "FINAL_PROMPT", "构造最终回答 Prompt", null, Map.of("question", question), Map.of("promptLength", answerPrompt.length())));

        // 8. 提交至大语言模型进行推理和文本生成
        String answer = llmService.chat(answerPrompt);
        traceSteps.add(trace(step, "FINAL_ANSWER", "生成最终回答", null, Map.of("question", question), Map.of("answer", answer)));

        // 9. 封装最终响应并持久化 Trace 日志
        AgentResponse response = buildResponse(traceId, question, answer, false, toSources(retrievalResults), traceSteps);
        traceService.save(traceId, traceSteps);

        return response;
    }

    private boolean shouldRetrieve(AgentDecision decision) {
        return "RETRIEVE".equals(decision.getAction()) || "RETRIEVE_AND_TOOL".equals(decision.getAction());
    }

    private boolean shouldCallTool(AgentDecision decision) {
        return "CALL_TOOL".equals(decision.getAction()) || "RETRIEVE_AND_TOOL".equals(decision.getAction());
    }

    /**
     * 动态路由并执行外部工具
     */
    private ToolResult callTool(String toolName, String question) {
        if (toolName != null && !toolName.isBlank()) {
            return tools.stream()
                    .filter(tool -> tool.name().equals(toolName))
                    .findFirst()
                    .map(tool -> tool.call(question))
                    .orElse(ToolResult.fail(toolName, "工具不存在: " + toolName));
        }

        return tools.stream()
                .filter(tool -> tool.canHandle(question))
                .findFirst()
                .map(tool -> tool.call(question))
                .orElse(ToolResult.fail("unknown", "没有可用工具处理该问题"));
    }

    /**
     * 将底层召回结果转换为供前端界面展示的规范化来源引用格式
     */
    private List<SourceReference> toSources(List<RetrievalResult> results) {
        if (results == null || results.isEmpty()) {
            return List.of();
        }

        return results.stream()
                .map(result -> {
                    SourceReference source = new SourceReference();
                    source.setDocumentId(String.valueOf(result.getMetadata().get("documentId")));
                    source.setFileName(String.valueOf(result.getMetadata().get("fileName")));
                    source.setChunkId(String.valueOf(result.getMetadata().get("chunkId")));
                    source.setScore(result.getScore());

                    Object chunkIndex = result.getMetadata().get("chunkIndex");
                    if (chunkIndex instanceof Number number) {
                        source.setChunkIndex(number.intValue());
                    }

                    String content = result.getContent();
                    if (content != null) {
                        // 前端展示时仅截取前 180 个字符作为摘要，避免返回报文过大
                        source.setSnippet(content.substring(0, Math.min(content.length(), 180)));
                    }

                    return source;
                })
                .toList();
    }

    private AgentResponse buildResponse(
            String traceId, String question, String answer, boolean refused,
            List<SourceReference> sources, List<AgentTraceStep> traceSteps
    ) {
        AgentResponse response = new AgentResponse();
        response.setTraceId(traceId);
        response.setQuestion(question);
        response.setAnswer(cleanMarkdownMarkers(answer));
        response.setRefused(refused);
        response.setSources(sources);
        response.setTraceSteps(traceSteps);
        return response;
    }

    private String cleanMarkdownMarkers(String answer) {
        if (answer == null || answer.isBlank()) {
            return answer;
        }

        return answer.lines()
                .map(line -> line
                        .replaceAll("^\\s{0,3}#{1,6}\\s*", "")
                        .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                        .replaceAll("__(.*?)__", "$1")
                        .replaceAll("(?<!\\*)\\*(?!\\*)(.*?)\\*(?!\\*)", "$1")
                        .replaceAll("`([^`]*)`", "$1")
                        .replaceAll("^\\s*[-*+]\\s+", ""))
                .reduce((left, right) -> left + "\n" + right)
                .orElse("")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private AgentTraceStep trace(
            int step, String type, String summary, String toolName,
            Map<String, Object> input, Map<String, Object> output
    ) {
        return new AgentTraceStep(step, type, summary, toolName, input, output);
    }
}