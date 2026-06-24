package org.example.ragagent.tool;

import org.example.ragagent.config.AppProperties;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class FileQueryTool implements AgentTool {

    private final AppProperties appProperties;

    public FileQueryTool(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public String name() {
        return "file_query";
    }

    @Override
    public String description() {
        return "用于查询系统中已经上传或导入了哪些文件";
    }

    @Override
    public boolean canHandle(String question) {
        return question.contains("有哪些文档")
                || question.contains("上传了什么")
                || question.contains("导入了什么")
                || question.contains("文件列表");
    }

    @Override
    public ToolResult call(String input) {
        File dir = new File(appProperties.getDocument().getUploadDir());

        if (!dir.exists() || !dir.isDirectory()) {
            return ToolResult.success(
                    name(),
                    "当前没有上传目录",
                    Map.of("files", List.of())
            );
        }

        String[] files = dir.list();

        if (files == null || files.length == 0) {
            return ToolResult.success(
                    name(),
                    "当前没有已上传文件",
                    Map.of("files", List.of())
            );
        }

        List<String> fileList = Arrays.asList(files);

        return ToolResult.success(
                name(),
                String.join("\n", fileList),
                Map.of("files", fileList)
        );
    }
}
