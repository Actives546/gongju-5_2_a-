package com.example.qakb.controller;

import com.example.qakb.common.Result;
import com.example.qakb.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/list")
    public Result<List<String>> listDocuments() {
        List<String> documents = documentService.listDocuments();
        return Result.success(documents);
    }

    @PostMapping("/load/{filePath}")
    public Result<Map<String, Object>> loadDocument(@PathVariable String filePath) {
        try {
            documentService.loadDocumentToVectorStore(filePath);
            
            Map<String, Object> result = new HashMap<>();
            result.put("filePath", filePath);
            result.put("status", "success");
            
            return Result.success(result);
        } catch (IOException e) {
            log.error("加载文档失败: {}", filePath, e);
            return Result.error("加载文档失败: " + e.getMessage());
        }
    }

    @PostMapping("/load-all")
    public Result<Map<String, Object>> loadAllDocuments() {
        try {
            List<String> documents = documentService.listDocuments();
            documentService.loadAllDocumentsToVectorStore();
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalDocuments", documents.size());
            result.put("status", "success");
            
            return Result.success(result);
        } catch (IOException e) {
            log.error("批量加载文档失败", e);
            return Result.error("批量加载文档失败: " + e.getMessage());
        }
    }
}
