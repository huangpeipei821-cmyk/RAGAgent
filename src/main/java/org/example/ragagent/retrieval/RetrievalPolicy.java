package org.example.ragagent.retrieval;

import org.example.ragagent.config.AppProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 检索策略控制类
 * 负责判断从向量数据库里召回的数据，相关性够不够高。
 * 核心作用：防止大模型基于低质量、不相干的背景资料胡编乱造（抑制幻觉）。
 */
@Component
public class RetrievalPolicy {

    private final AppProperties appProperties;

    public RetrievalPolicy(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    /**
     * 校验是否有足够的“证据”来回答用户问题
     * @param results 从 Milvus 数据库检索出的结果列表
     * @return true: 检索到的资料可用；false: 资料太差或什么都没搜到
     */
    public boolean hasEnoughEvidence(List<RetrievalResult> results) {
        // 如果数据库什么都没捞到，直接判定证据不足
        if (results == null || results.isEmpty()) {
            return false;
        }

        // 获取我们在全局配置里设定的相似度“及格线”（例如 0.72）
        double threshold = appProperties.getRetrieval().getSimilarityThreshold();

        // 只要有一条文本块的得分达到了及格线，就认为这批证据是有效的
        return results.stream()
                .anyMatch(result -> result.getScore() >= threshold);
    }
}