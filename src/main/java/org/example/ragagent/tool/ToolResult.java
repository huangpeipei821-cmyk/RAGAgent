package org.example.ragagent.tool;

import java.util.Map;

/**
 * 工具执行结果封装类 (DTO)
 * 用于统一包装 Agent 调用外部工具（如：计算器、网络搜索）后的返回结果。
 * 最终这个结果会被拼接到提示词中，作为大模型继续思考的依据。
 */
public class ToolResult {

    /**
     * 工具是否执行成功
     */
    private boolean success;

    /**
     * 调用的工具名称（如："calculator", "web_search"）
     */
    private String toolName;

    /**
     * 工具返回的纯文本结果（直接喂给大模型阅读的内容）
     */
    private String result;

    /**
     * 工具返回的原始结构化数据（保留执行现场，方便后台日志记录或复杂逻辑校验）
     */
    private Map<String, Object> raw;

    /**
     * 快捷方法：构建工具调用成功返回对象
     * @param toolName 工具名称
     * @param result   给大模型看的文本结果
     * @param raw      底层的原始数据
     */
    public static ToolResult success(String toolName, String result, Map<String, Object> raw) {
        ToolResult toolResult = new ToolResult();
        toolResult.success = true;
        toolResult.toolName = toolName;
        toolResult.result = result;
        toolResult.raw = raw;
        return toolResult;
    }

    /**
     * 快捷方法：构建工具调用失败返回对象
     * @param toolName 工具名称
     * @param result   报错提示或失败原因（大模型看到后会尝试换个参数重试）
     */
    public static ToolResult fail(String toolName, String result) {
        ToolResult toolResult = new ToolResult();
        toolResult.success = false;
        toolResult.toolName = toolName;
        toolResult.result = result;
        return toolResult;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getToolName() {
        return toolName;
    }

    public String getResult() {
        return result;
    }

    public Map<String, Object> getRaw() {
        return raw;
    }
}