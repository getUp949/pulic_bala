package com.balatro.community.controller;

import com.balatro.community.service.VectorDatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 调试控制器
 * 用于调试Qdrant连接和向量存储
 */
@RestController
@RequestMapping("/debug")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class DebugController {
    
    private static final Logger logger = LoggerFactory.getLogger(DebugController.class);
    
    @Autowired
    private VectorDatabaseService vectorDatabaseService;
    
    /**
     * 测试Qdrant连接
     */
    @GetMapping("/qdrant/status")
    public Map<String, Object> getQdrantStatus() {
        Map<String, Object> result = new HashMap<>();
        try {
            vectorDatabaseService.getCollectionStats();
            result.put("success", true);
            result.put("message", "Qdrant连接正常");
        } catch (Exception e) {
            logger.error("Qdrant连接测试失败", e);
            result.put("success", false);
            result.put("message", "Qdrant连接失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 测试向量存储
     */
    @PostMapping("/qdrant/test-vector")
    public Map<String, Object> testVectorStorage() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建一个简单的测试向量
            java.util.List<Float> testVector = new java.util.ArrayList<>();
            for (int i = 0; i < 1536; i++) {
                testVector.add((float) Math.random());
            }
            
            // 创建测试payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("content", "这是一个测试文档");
            payload.put("document_id", "test_" + System.currentTimeMillis());
            payload.put("timestamp", System.currentTimeMillis());
            
            // 存储测试向量
            vectorDatabaseService.storeVector("test_" + System.currentTimeMillis(), testVector, payload);
            
            result.put("success", true);
            result.put("message", "测试向量存储成功");
        } catch (Exception e) {
            logger.error("测试向量存储失败", e);
            result.put("success", false);
            result.put("message", "测试向量存储失败: " + e.getMessage());
        }
        return result;
    }
}






