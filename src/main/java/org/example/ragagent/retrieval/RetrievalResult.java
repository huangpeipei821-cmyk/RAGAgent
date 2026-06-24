package org.example.ragagent.retrieval;


import java.util.Map;

/**
 * 检索结果封装类 (DTO)
 * 用于装载从向量数据库（Milvus）中检索召回的相似文本块。
 * 包含：文本内容、来源标签和相关性得分。
 */
public class RetrievalResult {

    /**
     * 具体的文本内容（后续将直接作为背景知识拼接到 Prompt 中）
     */
    private String content;

    /**
     * 文本块的元数据标签
     */
    private Map<String, Object> metadata;

    /**
     * 相似度得分（分数越高，说明这段文本与用户的提问越相关）
     */
    private double score;

    public RetrievalResult() {
    }

    public RetrievalResult(String content, Map<String, Object> metadata, double score) {
        this.content = content;
        this.metadata = metadata;
        this.score = score;
    }

    public String getContent() {
        return content;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public double getScore() {
        return score;
    }
}
