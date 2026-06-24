package org.example.ragagent.document;

import org.example.ragagent.config.AppProperties;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 文本切片服务 (Chunking)
 * 将长文本按照指定大小拆分为多个连续的文本块。
 * 并在相邻文本块之间保留固定字数的重叠区，以防止上下文语义断裂。
 */
@Service
public class DocumentChunkService {

    private final AppProperties appProperties;
    private final DocumentMetadataService metadataService;

    public DocumentChunkService(
            AppProperties appProperties,
            DocumentMetadataService metadataService
    ) {
        this.appProperties = appProperties;
        this.metadataService = metadataService;
    }

    /**
     * 主流程：将纯文本转换为标准 Document 对象列表
     *
     * @param documentId 文档唯一ID
     * @param fileName   原始文件名
     * @param text       待切分的完整纯文本
     * @return 包含文本内容与元数据的 Document 列表，可直接写入向量数据库
     */
    public List<Document> splitToDocuments(
            String documentId,
            String fileName,
            String text
    ) {
        // 1. 获取切分后的纯文本字符串列表
        List<String> chunks = splitText(text);
        List<Document> documents = new ArrayList<>();

        // 2. 为每个文本块生成对应的元数据并封装
        for (int i = 0; i < chunks.size(); i++) {
            String chunkId = documentId + "-" + i;
            Map<String, Object> metadata = metadataService.createMetadata(
                    documentId,
                    fileName,
                    chunkId,
                    i
            );

            documents.add(new Document(chunks.get(i), metadata));
        }

        return documents;
    }

    /**
     * 核心切分逻辑
     * 优先按段落边界进行组合，最大化保留段落完整性。
     */
    private List<String> splitText(String text) {
        // 从全局配置中读取块大小和重叠区大小
        int chunkSize = appProperties.getDocument().getChunkSize();
        int chunkOverlap = appProperties.getDocument().getChunkOverlap();

        // 统一换行符格式
        String normalized = text
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .trim();

        // 按双换行符（即段落边界）进行初步分割
        List<String> paragraphs = Arrays.stream(normalized.split("\n\\s*\n"))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .toList();

        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String paragraph : paragraphs) {
            // 如果当前块加上新段落未超限，则继续拼接
            if (current.length() + paragraph.length() + 2 <= chunkSize) {
                current.append(paragraph).append("\n\n");
                continue;
            }

            // 如果即将超限，将已有的拼接内容作为一个独立的 Chunk 存入
            if (!current.isEmpty()) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }

            // 处理当前这个导致超限的段落
            if (paragraph.length() <= chunkSize) {
                current.append(paragraph).append("\n\n");
            } else {
                // 如果单段落本身就超过了 chunkSize，触发兜底硬切分
                chunks.addAll(splitLongText(paragraph, chunkSize));
            }
        }

        if (!current.isEmpty()) {
            chunks.add(current.toString().trim());
        }

        // 最后一步：为所有切好的 Chunk 追加重叠区数据
        return addOverlap(chunks, chunkOverlap);
    }

    /**
     * 兜底切分策略
     * 针对没有明显换行符的超长单段落，强制按字符长度进行截断。
     */
    private List<String> splitLongText(String text, int chunkSize) {
        List<String> result = new ArrayList<>();
        int start = 0;

        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            result.add(text.substring(start, end));
            start = end;
        }

        return result;
    }

    /**
     * 重叠区处理逻辑
     * 将前一个文本块末尾的 N 个字符，追加到当前文本块的头部。
     */
    private List<String> addOverlap(List<String> chunks, int chunkOverlap) {
        if (chunkOverlap <= 0 || chunks.size() <= 1) {
            return chunks;
        }

        List<String> result = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            String current = chunks.get(i);

            if (i > 0) {
                // 截取上一个 chunk 的尾部数据
                String previous = chunks.get(i - 1);
                String overlap = previous.substring(Math.max(0, previous.length() - chunkOverlap));
                // 拼接到当前 chunk 的头部
                current = overlap + "\n" + current;
            }

            result.add(current);
        }

        return result;
    }
}
