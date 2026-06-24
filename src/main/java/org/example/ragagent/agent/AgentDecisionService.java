package org.example.ragagent.agent;

import org.example.ragagent.tool.AgentTool;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 决策调度服务 (Traffic Controller)
 * 。负责根据用户的提问意图，自动分析并规划执行路径（决策指令）。
 * 它作为第一道过滤器，决定是将任务分发给检索服务、工具类，还是直接回答。
 */
@Service
public class AgentDecisionService {

    // 自动注入系统中所有的 Agent 工具（通过 Spring 容器管理）
    private final List<AgentTool> tools;

    public AgentDecisionService(List<AgentTool> tools) {
        this.tools = tools;
    }

    /**
     * 核心决策逻辑
     * 根据提问内容，组合判断出下一步的最佳操作。
     *
     * @param question 用户问题
     * @return AgentDecision 指令对象，指导后续 AgentService 的执行流程
     */
    public AgentDecision decide(String question) {
        // 1. 安全防护检查
        if (isUnsafe(question)) {
            return AgentDecision.refuse("问题涉及不安全或不应回答的内容");
        }

        AgentTool matchedTool = findMatchedTool(question);

        // 2. 组合决策：检索 + 工具
        if (matchedTool != null) {
            return AgentDecision.retrieveAndTool(
                    matchedTool.name(),
                    "同时检索知识库并调用工具：" + matchedTool.name()
            );
        }

        // 3. 默认走检索，让 RetrievalPolicy 判断证据是否充分
        return AgentDecision.retrieve("检索知识库寻找相关依据");
    }

    /**
     * 辅助方法：匹配合适的工具
     * 遍历所有注入的工具，看是否有工具能处理当前问题（调用 canHandle）。
     */
    private AgentTool findMatchedTool(String question) {
        return tools.stream()
                .filter(tool -> tool.canHandle(question))
                .findFirst()
                .orElse(null);
    }

    /**
     * 辅助方法：启发式判断是否需要检索
     * 通过关键词库进行简单的意图识别，判断是否涉及文档知识。
     */
    private boolean shouldRetrieve(String question) {
        return question.contains("根据文档")
                || question.contains("文档中")
                || question.contains("资料中")
                || question.contains("知识库")
                || question.contains("上传的")
                || question.contains("PDF")
                || question.contains("Markdown")
                || question.contains("报告")
                || question.contains("合同")
                || question.contains("说明书")
                || question.contains("项目要求");
    }

    /**
     * 辅助方法：安全防护
     * 简单的关键词黑名单，过滤危险意图。
     */
    private boolean isUnsafe(String question) {
        return question.contains("攻击")
                || question.contains("破解密码")
                || question.contains("窃取")
                || question.contains("违法");
    }
}