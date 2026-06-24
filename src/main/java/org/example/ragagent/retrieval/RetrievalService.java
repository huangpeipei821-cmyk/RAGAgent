package org.example.ragagent.retrieval;

import org.example.ragagent.config.AppProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 核心检索服务 (Retrieval)
 * 负责接收用户的自然语言查询，构建向量检索请求，并从底层的 Milvus 数据库中召回相关文本块。
 */
@Service
public class RetrievalService {

    // Spring AI 的标准化向量存储接口
    private final VectorStore vectorStore;
    // 全局配置，用于读取检索相关的系统参数
    private final AppProperties appProperties;

    public RetrievalService(
            VectorStore vectorStore,
            AppProperties appProperties
    ) {
        this.vectorStore = vectorStore;
        this.appProperties = appProperties;
    }

    /**
     * 执行向量相似度检索
     * @param query 用户的提问文本
     * @return 标准化的检索结果列表 (RetrievalResult)
     */
    public List<RetrievalResult> retrieve(String query) {
        // 1. 构建标准查询请求，注入全局配置中的 Top-K 和相似度阈值拦截参数
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(appProperties.getRetrieval().getTopK())
                .similarityThreshold(appProperties.getRetrieval().getSimilarityThreshold())
                .build();

        // 2. 调用底层接口执行实际的向量匹配计算
        List<Document> documents = vectorStore.similaritySearch(request);

        if (documents == null) {
            return List.of();
        }

        // 3. 将底层的 Document 对象转换为业务层的 RetrievalResult DTO
        return documents.stream()
                .map(document -> new RetrievalResult(
                        document.getText(),
                        document.getMetadata(),
                        extractScore(document) // 提取并计算标准化得分
                ))
                .toList();
    }

    /**
     * 解析并转换检索匹配度得分
     * 针对底层框架返回指标差异进行兼容性处理。
     * 若直接返回相似度 score，则直接使用；若返回的是向量距离 distance，则转换为相似度 (1 - distance)。
     */
    private double extractScore(Document document) {
        Object score = document.getMetadata().get("score");

        if (score instanceof Number number) {
            return number.doubleValue();
        }

        Object distance = document.getMetadata().get("distance");

        if (distance instanceof Number number) {
            // 将距离指标转换为相似度指标
            return 1.0 - number.doubleValue();
        }

        return 0.0;
    }
}