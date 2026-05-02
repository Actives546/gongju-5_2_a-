package com.example.qakb.service;

import com.example.qakb.config.KnowledgeProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final KnowledgeProperties knowledgeProperties;
    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter = new TokenTextSplitter();

    public List<String> listDocuments() {
        List<String> documents = new ArrayList<>();
        File docDir = new File(knowledgeProperties.getDocPath());
        
        if (!docDir.exists()) {
            log.warn("文档目录不存在: {}", docDir.getAbsolutePath());
            return documents;
        }

        scanDirectory(docDir, documents, "");
        return documents;
    }

    private void scanDirectory(File dir, List<String> documents, String relativePath) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, documents, relativePath + file.getName() + "/");
            } else {
                String fileName = file.getName().toLowerCase();
                if (isSupportedFileType(fileName)) {
                    documents.add(relativePath + file.getName());
                }
            }
        }
    }

    private boolean isSupportedFileType(String fileName) {
        return knowledgeProperties.getSupportedTypes().stream()
                .anyMatch(type -> fileName.endsWith("." + type.toLowerCase()));
    }

    public void loadDocumentToVectorStore(String filePath) throws IOException {
        File docDir = new File(knowledgeProperties.getDocPath());
        File targetFile = new File(docDir, filePath);

        if (!targetFile.exists()) {
            throw new IOException("文档不存在: " + filePath);
        }

        log.info("开始加载文档到向量库: {}", filePath);

        String content = FileUtils.readFileToString(targetFile, StandardCharsets.UTF_8);
        
        Document document = new Document(content);
        document.getMetadata().put("source", filePath);
        document.getMetadata().put("filename", targetFile.getName());
        document.getMetadata().put("path", targetFile.getAbsolutePath());

        List<Document> chunks = textSplitter.apply(List.of(document));
        
        vectorStore.add(chunks);
        
        log.info("文档加载完成，共 {} 个文档块", chunks.size());
    }

    public void loadAllDocumentsToVectorStore() throws IOException {
        List<String> documents = listDocuments();
        int successCount = 0;
        int failCount = 0;

        for (String doc : documents) {
            try {
                loadDocumentToVectorStore(doc);
                successCount++;
            } catch (Exception e) {
                log.error("加载文档失败: {}", doc, e);
                failCount++;
            }
        }

        log.info("批量加载完成，成功: {}, 失败: {}", successCount, failCount);
    }
}
