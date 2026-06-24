package org.example.ragagent.agent;

import java.time.LocalDateTime;
import java.util.Map;

public class AgentTraceStep {
    /**
     * Agent 执行链路追踪步骤 (Trace Step)
     * 用于记录 Agent 处理过程中每一个执行环节的元数据，充当系统的“黑匣子”。
     * 方便后台开发者回溯 Agent 的思考过程、检查工具输入输出的正确性。
     */
    private int step;
    private String type;
    private String summary;
    private String toolName;
    private Map<String, Object> input;
    private Map<String, Object> output;
    private LocalDateTime createdAt = LocalDateTime.now();

    public AgentTraceStep() {
    }

    public AgentTraceStep(
            int step,
            String type,
            String summary,
            String toolName,
            Map<String, Object> input,
            Map<String, Object> output
    ) {
        this.step = step;
        this.type = type;
        this.summary = summary;
        this.toolName = toolName;
        this.input = input;
        this.output = output;
    }

    public int getStep() {
        return step;
    }

    public String getType() {
        return type;
    }

    public String getSummary() {
        return summary;
    }

    public String getToolName() {
        return toolName;
    }

    public Map<String, Object> getInput() {
        return input;
    }

    public Map<String, Object> getOutput() {
        return output;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}