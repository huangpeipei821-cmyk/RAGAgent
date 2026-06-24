package org.example.ragagent.document;

import org.example.ragagent.common.BusinessException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
/**
 * 文档解析服务
 * 负责把用户上传的文件内容提取成纯文本。
 * 作用：这是 RAG 知识库构建的第一步，把复杂文件变成大模型和向量数据库能处理的纯文字。
 */
@Service
public class DocumentParseService {
    /**
     * 解析入口，根据文件后缀名自动分发给不同的解析方法
     *
     * @param file 待解析的文件
     * @return 提取出的纯文本字符串
     */
    public String parse(File file) {
        String fileName = file.getName().toLowerCase();

        if (fileName.endsWith(".pdf")) {
            return parsePdf(file);
        }

        if (fileName.endsWith(".md") || fileName.endsWith(".markdown")) {
            return parseMarkdown(file);
        }

        throw new BusinessException("仅支持 PDF / Markdown 文件");
    }
    /**
     * 解析 PDF 文件
     * 使用 Apache PDFBox 库（PDFTextStripper）逐页读取并剥离出文字。
     */
    private String parsePdf(File file) {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (Exception e) {
            throw new BusinessException("PDF 解析失败: " + e.getMessage(), e);
        }
    }
    /**
     * 解析 Markdown 文件
     * 作用：把文本里的 #、*、> 等排版符号过滤掉，防止这些符号干扰大模型理解。
     * 使用 commonmark 库将 Markdown 语法渲染为纯文本（TextContentRenderer）。
     */
    private String parseMarkdown(File file) {
        try {
            String markdown = Files.readString(file.toPath(), StandardCharsets.UTF_8);

            Parser parser = Parser.builder().build();
            TextContentRenderer renderer = TextContentRenderer.builder().build();

            return renderer.render(parser.parse(markdown));
        } catch (Exception e) {
            throw new BusinessException("Markdown 解析失败: " + e.getMessage(), e);
        }
    }
}