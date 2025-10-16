package com.balatro.community.controller;

import com.balatro.community.service.RAGService;
import com.balatro.community.annotation.LoginRequired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * RAG系统REST API控制器
 * 提供文档管理、检索和问答功能
 */
@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class RAGController {
    
    private static final Logger logger = LoggerFactory.getLogger(RAGController.class);
    
    @Autowired
    private RAGService ragService;
    
    /**
     * 获取文档列表
     */
    @GetMapping("/documents")
    @LoginRequired(admin = true, description = "获取文档列表需要管理员权限")
    public ResponseEntity<Map<String, Object>> getDocuments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            logger.info("获取文档列表请求，页码: {}, 大小: {}", page, size);
            
            RAGService.DocumentListResult result = ragService.getDocuments(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("content", result.getDocuments());
            response.put("total", result.getTotal());
            response.put("page", page);
            response.put("size", size);
            response.put("totalPages", (int) Math.ceil((double) result.getTotal() / size));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取文档列表时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取文档列表失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 添加单个文档
     */
    @PostMapping("/documents")
    @LoginRequired(admin = true, description = "添加文档需要管理员权限")
    public ResponseEntity<Map<String, Object>> addDocument(@RequestBody DocumentRequest request) {
        try {
            logger.info("添加文档请求，ID: {}", request.getDocumentId());
            
            ragService.addDocument(
                    request.getDocumentId(),
                    request.getContent(),
                    request.getMetadata()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文档添加成功");
            response.put("documentId", request.getDocumentId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("添加文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "添加文档失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 批量添加文档
     */
    @PostMapping("/documents/batch")
    @LoginRequired(admin = true, description = "批量添加文档需要管理员权限")
    public ResponseEntity<Map<String, Object>> addDocuments(@RequestBody BatchDocumentRequest request) {
        try {
            logger.info("批量添加文档请求，数量: {}", request.getDocuments().size());
            
            List<RAGService.Document> documents = request.getDocuments().stream()
                    .map(doc -> new RAGService.Document(
                            doc.getDocumentId(),
                            doc.getContent(),
                            doc.getMetadata()
                    ))
                    .toList();
            
            ragService.addDocuments(documents);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "批量添加文档成功");
            response.put("count", documents.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("批量添加文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "批量添加文档失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 检索相关文档
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchDocuments(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int limit,
            @RequestParam(defaultValue = "0.7") float scoreThreshold) {
        try {
            logger.info("检索文档请求，查询: {}, 限制: {}, 阈值: {}", query, limit, scoreThreshold);
            
            List<RAGService.RetrievalResult> results = ragService.retrieveDocuments(query, limit, scoreThreshold);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("query", query);
            response.put("results", results);
            response.put("count", results.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("检索文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "检索文档失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 问答功能
     */
    @PostMapping("/qa")
    public ResponseEntity<Map<String, Object>> answerQuestion(@RequestBody QARequest request) {
        try {
            logger.info("问答请求，问题: {}", request.getQuestion());
            
            RAGService.QAResult result = ragService.answerQuestion(
                    request.getQuestion(),
                    request.getContextLimit()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("question", result.getQuestion());
            response.put("answer", result.getAnswer());
            response.put("contextDocs", result.getContextDocs());
            response.put("contextCount", result.getContextDocs().size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("问答处理时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "问答处理失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 文件上传添加文档
     */
    @PostMapping("/documents/upload")
    @LoginRequired(admin = true, description = "上传文档需要管理员权限")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "text") String type) {
        try {
            logger.info("上传文档请求，文件名: {}, 类型: {}", file.getOriginalFilename(), type);
            
            if (file.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "文件不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 读取文件内容
            String content = new String(file.getBytes(), "UTF-8");
            String documentId = UUID.randomUUID().toString();
            
            // 构建元数据
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("filename", file.getOriginalFilename());
            metadata.put("type", type);
            metadata.put("size", file.getSize());
            metadata.put("uploadTime", System.currentTimeMillis());
            
            // 添加文档
            ragService.addDocument(documentId, content, metadata);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文档上传成功");
            response.put("documentId", documentId);
            response.put("filename", file.getOriginalFilename());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("上传文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "上传文档失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 批量文件上传
     */
    @PostMapping("/documents/batch-upload")
    @LoginRequired(admin = true, description = "批量上传文档需要管理员权限")
    public ResponseEntity<Map<String, Object>> batchUploadDocuments(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "type", defaultValue = "text") String type) {
        try {
            logger.info("批量上传文档请求，文件数量: {}, 类型: {}", files.length, type);
            
            if (files.length == 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "请选择文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            List<RAGService.Document> documents = new java.util.ArrayList<>();
            
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String content = new String(file.getBytes(), "UTF-8");
                    String documentId = UUID.randomUUID().toString();
                    
                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("filename", file.getOriginalFilename());
                    metadata.put("type", type);
                    metadata.put("size", file.getSize());
                    metadata.put("uploadTime", System.currentTimeMillis());
                    
                    documents.add(new RAGService.Document(documentId, content, metadata));
                }
            }
            
            if (documents.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "没有有效的文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            ragService.addDocuments(documents);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "批量上传成功");
            response.put("count", documents.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("批量上传文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "批量上传失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/documents/{documentId}")
    @LoginRequired(admin = true, description = "删除文档需要管理员权限")
    public ResponseEntity<Map<String, Object>> removeDocument(@PathVariable String documentId) {
        try {
            logger.info("删除文档请求，ID: {}", documentId);
            
            ragService.removeDocument(documentId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文档删除成功");
            response.put("documentId", documentId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("删除文档时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除文档失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取系统统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        try {
            logger.info("获取系统统计信息请求");
            
            RAGService.RAGStats stats = ragService.getStats();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("stats", stats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取统计信息时发生异常", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "RAG系统运行正常");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 文档请求类
     */
    public static class DocumentRequest {
        private String documentId;
        private String content;
        private Map<String, Object> metadata;
        
        // Getters and Setters
        public String getDocumentId() { return documentId; }
        public void setDocumentId(String documentId) { this.documentId = documentId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }
    
    /**
     * 批量文档请求类
     */
    public static class BatchDocumentRequest {
        private List<DocumentRequest> documents;
        
        // Getters and Setters
        public List<DocumentRequest> getDocuments() { return documents; }
        public void setDocuments(List<DocumentRequest> documents) { this.documents = documents; }
    }
    
    /**
     * 问答请求类
     */
    public static class QARequest {
        private String question;
        private int contextLimit = 3;
        
        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public int getContextLimit() { return contextLimit; }
        public void setContextLimit(int contextLimit) { this.contextLimit = contextLimit; }
    }
}