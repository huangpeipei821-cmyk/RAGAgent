package org.example.ragagent.tool;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 实时时间工具 (Agent Tool)
 * 赋予 Agent 获取系统当前时间的能力。
 * 解决大语言模型因训练数据截止而“没有时间概念”的先天缺陷。
 */
@Component
public class TimeTool implements AgentTool {

    @Override
    public String name() {
        return "time";
    }

    /**
     * 工具描述
     * 极度重要：供大模型阅读，让它知道遇到时间类问题时可以主动调用这个工具。
     */
    @Override
    public String description() {
        return "用于查询当前日期、当前时间、今天星期几等实时信息";
    }

    /**
     * 触发路由校验
     * 拦截时间相关的关键词，判断当前输入是否交由该工具处理。
     */
    @Override
    public boolean canHandle(String question) {
        return question.contains("当前时间")
                || question.contains("现在几点")
                || question.contains("今天")
                || question.contains("日期")
                || question.contains("星期几");
    }

    /**
     * 核心执行逻辑
     * 获取宿主服务器的当前真实时间，格式化后返回给大模型。
     */
    @Override
    public ToolResult call(String input) {
        LocalDateTime now = LocalDateTime.now();

        String datetime = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String result = "当前时间是：" + datetime;

        return ToolResult.success(
                name(),
                result,
                Map.of("datetime", datetime)
        );
    }
}