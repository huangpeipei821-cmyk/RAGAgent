package org.example.ragagent.tool;

public interface AgentTool {

    String name();

    String description();

    boolean canHandle(String question);

    ToolResult call(String input);
}