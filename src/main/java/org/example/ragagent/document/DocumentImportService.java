package org.example.ragagent.document;

import org.example.ragagent.common.BusinessException;
import org.example.ragagent.config.AppProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 文档导入编排服务 (Ingestion Pipeline)
 * 作为知识库构建的总入口，串联文件读取、格式解析、文本切片以及向量化入库的完整流水线。
 */
@Service
public class DocumentImportService {

    private final AppProperties appProperties;
    private final DocumentParseService parseService;
    private final DocumentChunkService chunkService;
    // Spring AI 提供的向量数据库抽象接口，底层已配置为连接 Milvus
    private final VectorStore vectorStore;

    public DocumentImportService(
            AppProperties appProperties,
            DocumentParseService parseService,
            DocumentChunkService chunkService,
            VectorStore vectorStore
    ) {
        this.appProperties = appProperties;
        this.parseService = parseService;
        this.chunkService = chunkService;
        this.vectorStore = vectorStore;
    }

    /**
     * 处理前端接口（Controller层）上传的文件
     * 将网络文件流持久化到本地配置的 uploadDir 目录中，随后触发入库流水线。
     */
    public String importMultipartFile(MultipartFile multipartFile) {
        try {
            String uploadPath = appProperties.getDocument().getUploadDir();
            File uploadDir = new File(uploadPath);
            if (!uploadDir.isAbsolute()) {
                uploadDir = new File(System.getProperty("user.dir"), uploadPath);
            }
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String originalFilename = Objects.requireNonNull(multipartFile.getOriginalFilename());
            File targetFile = new File(uploadDir, originalFilename);

            multipartFile.transferTo(targetFile);

            return importFile(targetFile);
        } catch (Exception e) {
            throw new BusinessException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 处理服务器本地路径的文件导入
     * 通常用于后台批量初始化数据或定时任务。
     */
    public String importFromPath(String path) {
        File file = new File(path);

        if (!file.exists()) {
            throw new BusinessException("文件不存在: " + path);
        }

        return importFile(file);
    }

    /**
     * 核心入库流水线 (执行实际的 ETL 逻辑)
     * * @param file 已就绪的本地文件
     * @return 生成的文档全局唯一ID
     */
    private String importFile(File file) {
        // 1. 为文档分配全局唯一身份
        String documentId = UUID.randomUUID().toString();

        // 2. 调用脱壳服务，提取纯文本
        String text = parseService.parse(file);

        if (text == null || text.isBlank()) {
            throw new BusinessException("文档内容为空，无法导入");
        }

        // 3. 调用切片服务，将长文本转化为带元数据的 Chunk 列表
        List<Document> chunks = chunkService.splitToDocuments(
                documentId,
                file.getName(),
                text
        );

        // 4. 执行向量化与写入 (关键点)
        // vectorStore.add 会在底层自动调用大模型的 Embedding 接口将文本转为向量，然后存入 Milvus
        vectorStore.add(chunks);

        return documentId;
    }
}