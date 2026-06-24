package org.example.ragagent.llm;

import org.example.ragagent.retrieval.RetrievalResult;
import org.example.ragagent.tool.ToolResult;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 提示词工程服务 (Prompt Engineering)
 * 负责将用户问题、检索到的文档块和工具执行结果，按照预定格式拼接成完整的提示词（Prompt）。
 * 通过强指令设定约束大模型的输出行为，抑制幻觉并强制要求提供引用出处。
 */
@Service
public class PromptTemplateService {

    /**
     * 构建核心 RAG 问答提示词
     *
     * @param question         用户提问
     * @param retrievalResults 向量数据库召回的文档片段
     * @param toolResults      外部工具调用的结果
     * @return 注入了严格规则和上下文数据的完整字符串，可直接发送给大模型
     */
    public String buildAnswerPrompt(
            String question,
            List<RetrievalResult> retrievalResults,
            List<ToolResult> toolResults
    ) {
        String context = buildRetrievalContext(retrievalResults);
        String tools = buildToolContext(toolResults);

        return """
                你是一个严谨的 RAG 知识库问答 Agent。

                你只能根据【文档片段】和【工具结果】回答问题。

                回答规则：
                1. 如果文档片段和工具结果中没有足够依据，请回答：“根据当前资料无法确定。”
                2. 不要编造事实。
                3. 不要编造来源。
                4. 如果使用了文档内容，必须标注来源。
                5. 来源格式：[来源：文件名, chunkId=xxx]
                6. 如果使用了工具结果，需要说明使用了哪个工具。
                7. 回答要简洁、准确、结构清晰。
                8. 不要使用 Markdown 格式符号，不要输出 #、*、**、### 这类标题或加粗标记。
                9. 标题请直接使用普通文本，例如“AI Agent是什么？”；列表请使用“1.”、“2.”。

                用户问题：
                %s

                文档片段：
                %s

                工具结果：
                %s

                请给出最终答案：
                """.formatted(question, context, tools);
    }

    /**
     * 构建基础的直接问答提示词
     * 用于系统判断无需检索或调用工具时的简单对话场景。
     */
    public String buildDirectAnswerPrompt(String question) {
        return """
                你是一个有帮助的 AI 助手。

                请回答用户问题。
                如果问题需要外部知识或实时信息，而当前没有提供，请说明无法确定。
                不要使用 Markdown 格式符号，不要输出 #、*、**、### 这类标题或加粗标记。
                标题请直接使用普通文本，列表请使用“1.”、“2.”。

                用户问题：
                %s
                """.formatted(question);
    }

    /**
     * 辅助方法：将检索结果列表格式化为便于大模型阅读的文本块
     */
    private String buildRetrievalContext(List<RetrievalResult> results) {
        if (results == null || results.isEmpty()) {
            return "无";
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < results.size(); i++) {
            RetrievalResult result = results.get(i);

            // 将元数据（文件名、ID）连同正文一起注入，以便大模型生成引用标注
            builder.append("[文档片段 ").append(i + 1).append("]\n")
                    .append("文件名：").append(result.getMetadata().get("fileName")).append("\n")
                    .append("chunkId：").append(result.getMetadata().get("chunkId")).append("\n")
                    .append("score：").append(result.getScore()).append("\n")
                    .append("内容：\n")
                    .append(result.getContent())
                    .append("\n\n");
        }

        return builder.toString();
    }

    /**
     * 辅助方法：将工具执行结果格式化为便于大模型阅读的文本块
     */
    private String buildToolContext(List<ToolResult> results) {
        if (results == null || results.isEmpty()) {
            return "无";
        }

        StringBuilder builder = new StringBuilder();

        for (ToolResult result : results) {
            builder.append("[工具调用]\n")
                    .append("工具名称：").append(result.getToolName()).append("\n")
                    .append("是否成功：").append(result.isSuccess()).append("\n")
                    .append("结果：").append(result.getResult()).append("\n\n");
        }

        return builder.toString();
    }
}