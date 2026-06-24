package org.example.ragagent.tool;



import org.example.ragagent.config.AppProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class WebSearchTool implements AgentTool {

    private final AppProperties appProperties;

    public WebSearchTool(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public String name() {
        return "web_search";
    }

    @Override
    public String description() {
        return "用于查询最新新闻、互联网实时信息、最新版本、最新政策等";
    }

    @Override
    public boolean canHandle(String question) {
        return question.contains("最新")
                || question.contains("新闻")
                || question.contains("实时")
                || question.contains("网上")
                || question.contains("搜索");
    }

    @Override
    public ToolResult call(String input) {
        if (!appProperties.getWebSearch().isEnabled()) {
            return ToolResult.fail(
                    name(),
                    "网页搜索工具未启用。请配置 rag.web-search.enabled=true 并接入真实搜索 API。"
            );
        }

        List<Map<String, String>> mockResults = List.of(
                Map.of(
                        "title", "网页搜索结果示例",
                        "url", "https://example.com",
                        "snippet", "这里是网页搜索摘要。实际项目中应替换为搜索 API 返回结果。"
                )
        );

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < mockResults.size(); i++) {
            Map<String, String> item = mockResults.get(i);
            builder.append(i + 1).append(". ")
                    .append(item.get("title")).append("\n")
                    .append(item.get("url")).append("\n")
                    .append(item.get("snippet")).append("\n\n");
        }

        return ToolResult.success(
                name(),
                builder.toString(),
                Map.of("results", mockResults)
        );
    }
}
