package org.example.ragagent.document;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 文档元数据服务
 * 给切分好的每个文本块打上“身份标签”（如：来源文件、段落序号等）。
 * 作用：存入向量数据库后，方便后续进行条件过滤检索，并在大模型给出回答时提供客观的文档引用出处。
 */
@Service
public class DocumentMetadataService {

    /**
     * 创建文本块的元数据字典
     * @param documentId 所属文档的唯一ID
     * @param fileName   源文件名称
     * @param chunkId    当前文本块的唯一ID
     * @param chunkIndex 当前文本块在原文档中的顺序位置
     * @return 包含所有元数据属性的 Map 集合，用于和向量数据一起存入 Milvus
     */
    public Map<String, Object> createMetadata(
            String documentId,
            String fileName,
            String chunkId,
            int chunkIndex
    ) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("documentId", documentId);
        metadata.put("fileName", fileName);
        metadata.put("chunkId", chunkId);
        metadata.put("chunkIndex", chunkIndex);
        // 自动识别文件类型并记录，方便后续分类统计或检索
        metadata.put("sourceType", detectSourceType(fileName));
        return metadata;
    }

    /**
     * 辅助方法：根据文件后缀名识别原始文件格式
     */
    private String detectSourceType(String fileName) {
        String lower = fileName.toLowerCase();

        if (lower.endsWith(".pdf")) {
            return "pdf";
        }

        if (lower.endsWith(".md") || lower.endsWith(".markdown")) {
            return "markdown";
        }

        return "unknown";
    }
}