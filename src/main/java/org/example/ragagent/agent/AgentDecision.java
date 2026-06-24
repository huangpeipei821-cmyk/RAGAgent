package org.example.ragagent.agent;

/**
 * Agent 决策指令封装类
 * 定义了 Agent 对用户问题进行分析后，给出的执行路线规划。
 */
public class AgentDecision {

    // 动作类型 (如: DIRECT_ANSWER, RETRIEVE, CALL_TOOL 等)
    private String action;
    // 工具名称 (当 action 为 CALL_TOOL 时有效)
    private String toolName;
    // 决策理由 (大模型输出的思考过程，方便后台记录追踪)
    private String reason;

    public AgentDecision() {
    }

    public AgentDecision(String action, String toolName, String reason) {
        this.action = action;
        this.toolName = toolName;
        this.reason = reason;
    }

    // 静态工厂：直接回答
    public static AgentDecision direct(String reason) {
        return new AgentDecision("DIRECT_ANSWER", null, reason);
    }

    // 静态工厂：去向量数据库检索知识
    public static AgentDecision retrieve(String reason) {
        return new AgentDecision("RETRIEVE", null, reason);
    }

    // 静态工厂：去调用外部工具
    public static AgentDecision callTool(String toolName, String reason) {
        return new AgentDecision("CALL_TOOL", toolName, reason);
    }

    // 静态工厂：既检索又调工具（组合操作）
    public static AgentDecision retrieveAndTool(String toolName, String reason) {
        return new AgentDecision("RETRIEVE_AND_TOOL", toolName, reason);
    }

    // 静态工厂：拒绝回答（如问题违法或不合规）
    public static AgentDecision refuse(String reason) {
        return new AgentDecision("REFUSE", null, reason);
    }

    public String getAction() {
        return action;
    }

    public String getToolName() {
        return toolName;
    }

    public String getReason() {
        return reason;
    }
}