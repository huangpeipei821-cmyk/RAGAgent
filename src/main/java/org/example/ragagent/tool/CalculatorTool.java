package org.example.ragagent.tool;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 算术计算工具 (Agent Tool)
 * 赋予 Agent 执行精确数学运算的能力，弥补大模型天生不擅长数值计算的缺陷。
 * 底层依赖 exp4j 表达式引擎进行求值。
 */
@Component
public class CalculatorTool implements AgentTool {

    @Override
    public String name() {
        return "calculator";
    }

    /**
     * 工具描述
     * 极度重要：大模型正是通过阅读这段描述，来自主决定何时该调用此工具。
     */
    @Override
    public String description() {
        return "用于数学表达式计算，例如 123 * 456、(12 + 8) / 2";
    }

    /**
     * 触发路由校验
     * 基于关键词和正则表达式拦截数学计算意图，判断当前输入是否交由该工具处理。
     */
    @Override
    public boolean canHandle(String question) {
        return question.contains("计算")
                || question.contains("等于多少")
                || question.matches(".*\\d+\\s*[+\\-*/%^]\\s*\\d+.*");
    }

    /**
     * 核心执行逻辑
     * * @param input 大模型传递过来的原始计算指令
     * @return 封装好的 ToolResult，包含计算结果或报错信息
     */
    @Override
    public ToolResult call(String input) {
        try {
            // 1. 提取纯净的数学表达式
            String expressionText = extractExpression(input);
            // 2. 利用 exp4j 构建并执行表达式
            Expression expression = new ExpressionBuilder(expressionText).build();
            double value = expression.evaluate();

            // 3. 返回成功结果，raw 字段保留了原始表达式和数值供后续溯源
            return ToolResult.success(
                    name(),
                    String.valueOf(value),
                    Map.of("expression", expressionText, "value", value)
            );
        } catch (Exception e) {
            return ToolResult.fail(name(), "计算失败: " + e.getMessage());
        }
    }

    /**
     * 表达式提取与清洗 (数据脱水)
     * 去除自然语言中的冗余词汇（如“请计算”、“是多少”），并通过正则匹配提取最长的合法数学表达式，
     * 防止大模型传入带有口语化描述的非标准算式导致 exp4j 引擎报错。
     */
    private String extractExpression(String input) {
        // 清洗常见口语前缀/后缀
        String cleaned = input
                .replace("计算", "")
                .replace("请", "")
                .replace("等于多少", "")
                .replace("是多少", "")
                .replace("的结果", "")
                .trim();

        // 匹配仅包含数字和合法数学运算符的字符串
        Pattern pattern = Pattern.compile("[0-9+\\-*/%^().\\s]+");
        Matcher matcher = pattern.matcher(cleaned);

        String longest = "";

        // 遍历所有匹配项，提取最长的一段作为最终表达式
        while (matcher.find()) {
            String candidate = matcher.group().trim();
            if (candidate.length() > longest.length()) {
                longest = candidate;
            }
        }

        if (longest.isBlank()) {
            return cleaned;
        }

        return longest;
    }
}