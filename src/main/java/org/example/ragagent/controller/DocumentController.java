package org.example.ragagent.controller;

import org.example.ragagent.common.ApiResponse;
import org.example.ragagent.document.DocumentImportService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentImportService documentImportService;

    public DocumentController(DocumentImportService documentImportService) {
        this.documentImportService = documentImportService;
    }

    @PostMapping("/upload")
    public ApiResponse<String> upload(@RequestParam("file") MultipartFile file) {
        String documentId = documentImportService.importMultipartFile(file);
        return ApiResponse.success(documentId);
    }

    @PostMapping("/import/path")
    public ApiResponse<String> importFromPath(@RequestParam String path) {
        String documentId = documentImportService.importFromPath(path);
        return ApiResponse.success(documentId);
    }
}