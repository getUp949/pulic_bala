package com.balatro.community.service;

import com.google.gson.*;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Qdrant向量数据库服务
 * 负责向量的存储、检索和管理
 */
@Service
public class VectorDatabaseService {
    
    private static final Logger logger = LoggerFactory.getLogger(VectorDatabaseService.class);
    
    @Value("${qdrant.host}")
    private String host;
    
    @Value("${qdrant.port}")
    private int port;
    
    @Value("${qdrant.api-key}")
    private String apiKey;
    
    @Value("${qdrant.timeout}")
    private String timeout;
    
    @Value("${qdrant.collection.name}")
    private String collectionName;
    
    @Value("${qdrant.collection.vector-size}")
    private int vectorSize;
    
    @Value("${qdrant.collection.distance}")
    private String distance;
    
    private OkHttpClient httpClient;
    private String baseUrl;
    
    @PostConstruct
    public void init() {
        try {
            logger.info("初始化Qdrant客户端，连接到 {}:{}", host, port);
            
            this.baseUrl = "http://" + host + ":" + port;
            
            this.httpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .build();
            
            // 检查连接
            checkConnection();
            
            // 确保集合存在
            ensureCollectionExists();
            
        } catch (Exception e) {
            logger.error("初始化Qdrant客户端失败", e);
            throw new RuntimeException("初始化Qdrant客户端失败", e);
        }
    }
    
    @PreDestroy
    public void destroy() {
        if (httpClient != null) {
            httpClient.dispatcher().executorService().shutdown();
            httpClient.connectionPool().evictAll();
            logger.info("Qdrant客户端已关闭");
        }
    }
    
    /**
     * 检查连接
     */
    private void checkConnection() throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/")
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Qdrant连接失败: " + response.code());
            }
            logger.info("Qdrant连接成功");
        }
    }
    
    /**
     * 确保集合存在，如果不存在则创建
     */
    private void ensureCollectionExists() {
        try {
            // 检查集合是否存在
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.code() == 404) {
                    logger.info("集合 {} 不存在，正在创建...", collectionName);
                    createCollection();
                } else if (response.isSuccessful()) {
                    // 检查集合配置是否匹配当前设置
                    String responseBody = response.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    JsonObject result = jsonResponse.getAsJsonObject("result");
                    
                    // 检查是否使用命名向量配置
                    boolean hasNamedVectors = result.getAsJsonObject("config")
                            .getAsJsonObject("params")
                            .getAsJsonObject("vectors")
                            .has("params");
                    
                    if (hasNamedVectors) {
                        logger.info("检测到集合 {} 使用命名向量配置，正在删除并重新创建...", collectionName);
                        deleteCollection();
                        createCollection();
                    } else {
                        logger.info("集合 {} 已存在且配置正确", collectionName);
                    }
                } else {
                    throw new RuntimeException("检查集合存在性失败: " + response.code());
                }
            }
            
        } catch (Exception e) {
            logger.error("检查集合存在性时发生异常", e);
            throw new RuntimeException("检查集合存在性时发生异常", e);
        }
    }
    
    /**
     * 删除集合
     */
    private void deleteCollection() throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/collections/" + collectionName)
                .delete()
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "未知错误";
                throw new RuntimeException("删除集合失败: " + response.code() + " - " + errorBody);
            }
            logger.info("成功删除集合: {}", collectionName);
        }
    }
    
    /**
     * 创建集合
     */
    private void createCollection() throws IOException {
        JsonObject vectorParams = new JsonObject();
        vectorParams.addProperty("size", vectorSize);
        vectorParams.addProperty("distance", distance);
        
        // 使用未命名向量配置，直接使用 vectorParams
        JsonObject createRequest = new JsonObject();
        createRequest.add("vectors", vectorParams);
        
        RequestBody body = RequestBody.create(
                createRequest.toString(),
                MediaType.get("application/json; charset=utf-8")
        );
        
        Request request = new Request.Builder()
                .url(baseUrl + "/collections/" + collectionName)
                .put(body)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "未知错误";
                throw new RuntimeException("创建集合失败: " + response.code() + " - " + errorBody);
            }
            logger.info("成功创建集合: {}", collectionName);
        }
    }
    
    /**
     * 存储文档向量
     * @param id 文档ID
     * @param vector 向量
     * @param payload 元数据
     */
    public void storeVector(String id, List<Float> vector, Map<String, Object> payload) {
        try {
            logger.info("存储向量，ID: {}, 向量维度: {}", id, vector.size());
            
            // 先检查collection是否存在
            checkCollectionExists();
            
            JsonObject point = new JsonObject();
            point.addProperty("id", id);
            
            JsonArray vectorArray = new JsonArray();
            for (Float v : vector) {
                vectorArray.add(v);
            }
            point.add("vector", vectorArray);
            
            if (payload != null && !payload.isEmpty()) {
                JsonObject payloadJson = new JsonObject();
                for (Map.Entry<String, Object> entry : payload.entrySet()) {
                    payloadJson.addProperty(entry.getKey(), entry.getValue().toString());
                }
                point.add("payload", payloadJson);
            }
            
            JsonObject upsertRequest = new JsonObject();
            JsonArray points = new JsonArray();
            points.add(point);
            upsertRequest.add("points", points);
            
            String requestBody = upsertRequest.toString();
            logger.info("发送到Qdrant的请求体: {}", requestBody);
            
            RequestBody body = RequestBody.create(
                    requestBody,
                    MediaType.get("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points")
                    .put(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "无响应体";
                logger.info("Qdrant响应状态: {}, 响应内容: {}", response.code(), responseBody);
                
                if (!response.isSuccessful()) {
                    throw new RuntimeException("存储向量失败: " + response.code() + " - " + responseBody);
                }
                logger.info("成功存储向量，ID: {} 到集合: {}", id, collectionName);
                
                // 验证存储是否成功
                verifyVectorStored(id);
            }
            
        } catch (Exception e) {
            logger.error("存储向量时发生异常，ID: {}", id, e);
            throw new RuntimeException("存储向量时发生异常", e);
        }
    }
    
    /**
     * 批量存储文档向量
     * @param vectors 向量数据列表
     */
    public void storeVectors(List<VectorData> vectors) {
        try {
            logger.info("批量存储向量，数量: {}", vectors.size());
            
            JsonObject upsertRequest = new JsonObject();
            JsonArray points = new JsonArray();
            
            for (VectorData vd : vectors) {
                JsonObject point = new JsonObject();
                point.addProperty("id", vd.getId());
                
                JsonArray vectorArray = new JsonArray();
                for (Float v : vd.getVector()) {
                    vectorArray.add(v);
                }
                point.add("vector", vectorArray);
                
                if (vd.getPayload() != null && !vd.getPayload().isEmpty()) {
                    JsonObject payloadJson = new JsonObject();
                    for (Map.Entry<String, Object> entry : vd.getPayload().entrySet()) {
                        payloadJson.addProperty(entry.getKey(), entry.getValue().toString());
                    }
                    point.add("payload", payloadJson);
                }
                
                points.add(point);
            }
            
            upsertRequest.add("points", points);
            
            RequestBody body = RequestBody.create(
                    upsertRequest.toString(),
                    MediaType.get("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points")
                    .put(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    throw new RuntimeException("批量存储向量失败: " + response.code() + " - " + errorBody);
                }
                logger.info("成功批量存储向量，数量: {} 到集合: {}", vectors.size(), collectionName);
            }
            
        } catch (Exception e) {
            logger.error("批量存储向量时发生异常", e);
            throw new RuntimeException("批量存储向量时发生异常", e);
        }
    }
    
    /**
     * 相似性搜索
     * @param queryVector 查询向量
     * @param limit 返回结果数量限制
     * @param scoreThreshold 相似度阈值
     * @return 搜索结果
     */
    public List<SearchResult> searchSimilar(List<Float> queryVector, int limit, float scoreThreshold) {
        try {
            logger.info("执行相似性搜索，查询向量维度: {}, 限制: {}, 阈值: {}", 
                    queryVector.size(), limit, scoreThreshold);
            
            JsonObject searchRequest = new JsonObject();
            JsonArray vectorArray = new JsonArray();
            for (Float v : queryVector) {
                vectorArray.add(v);
            }
            searchRequest.add("vector", vectorArray);
            searchRequest.addProperty("limit", limit);
            searchRequest.addProperty("score_threshold", scoreThreshold);
            searchRequest.addProperty("with_payload", true);
            
            RequestBody body = RequestBody.create(
                    searchRequest.toString(),
                    MediaType.get("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points/search")
                    .post(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    throw new RuntimeException("相似性搜索失败: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                JsonArray resultArray = jsonResponse.getAsJsonArray("result");
                
                List<SearchResult> results = new ArrayList<>();
                for (JsonElement element : resultArray) {
                    JsonObject result = element.getAsJsonObject();
                    JsonElement idElement = result.get("id");
                    String id = idElement != null ? idElement.getAsString() : "unknown";
                    
                    JsonElement scoreElement = result.get("score");
                    float score = scoreElement != null ? scoreElement.getAsFloat() : 0.0f;
                    
                    Map<String, Object> payload = new HashMap<>();
                    if (result.has("payload")) {
                        JsonObject payloadJson = result.getAsJsonObject("payload");
                        for (Map.Entry<String, JsonElement> entry : payloadJson.entrySet()) {
                            if (entry.getValue() != null) {
                                payload.put(entry.getKey(), entry.getValue().getAsString());
                            }
                        }
                    }
                    
                    results.add(new SearchResult(id, score, payload));
                }
                
                logger.info("相似性搜索完成，返回结果数量: {}", results.size());
                return results;
            }
            
        } catch (Exception e) {
            logger.error("执行相似性搜索时发生异常", e);
            throw new RuntimeException("执行相似性搜索时发生异常", e);
        }
    }
    
    /**
     * 删除向量
     * @param id 向量ID
     */
    public void deleteVector(String id) {
        try {
            logger.info("删除向量，ID: {}", id);
            
            JsonObject deleteRequest = new JsonObject();
            JsonArray points = new JsonArray();
            points.add(id);
            deleteRequest.add("points", points);
            
            RequestBody body = RequestBody.create(
                    deleteRequest.toString(),
                    MediaType.get("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points/delete")
                    .post(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    throw new RuntimeException("删除向量失败: " + response.code() + " - " + errorBody);
                }
                logger.info("成功删除向量，ID: {} 从集合: {}", id, collectionName);
            }
            
        } catch (Exception e) {
            logger.error("删除向量时发生异常，ID: {}", id, e);
            throw new RuntimeException("删除向量时发生异常", e);
        }
    }
    
    /**
     * 获取集合信息
     * @return 集合信息
     */
    public CollectionInfo getCollectionInfo() {
        try {
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    throw new RuntimeException("获取集合信息失败: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                JsonObject result = jsonResponse.getAsJsonObject("result");
                
                // 安全获取向量大小，处理可能为null的情况
                int vectorSize = 0;
                try {
                    JsonObject config = result.getAsJsonObject("config");
                    if (config != null) {
                        JsonObject params = config.getAsJsonObject("params");
                        if (params != null) {
                            JsonObject vectors = params.getAsJsonObject("vectors");
                            if (vectors != null) {
                                JsonElement sizeElement = vectors.get("size");
                                if (sizeElement != null) {
                                    vectorSize = sizeElement.getAsInt();
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.warn("获取向量大小时发生异常，使用默认值0", e);
                    vectorSize = 0;
                }
                
                // 安全获取向量计数，处理可能为null的情况
                JsonElement vectorsCountElement = result.get("vectors_count");
                long vectorsCount = vectorsCountElement != null ? vectorsCountElement.getAsLong() : 0L;
                
                JsonElement indexedVectorsCountElement = result.get("indexed_vectors_count");
                long indexedVectorsCount = indexedVectorsCountElement != null ? indexedVectorsCountElement.getAsLong() : 0L;
                
                return new CollectionInfo(vectorSize, vectorsCount, indexedVectorsCount);
            }
            
        } catch (Exception e) {
            logger.error("获取集合信息时发生异常", e);
            throw new RuntimeException("获取集合信息时发生异常", e);
        }
    }
    
    /**
     * 获取文档列表
     * @param page 页码
     * @param size 每页大小
     * @return 文档列表
     */
    public List<Map<String, Object>> getDocuments(int page, int size) {
        try {
            int offset = (page - 1) * size;
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points/scroll")
                    .post(RequestBody.create(
                            "{\"limit\": " + size + ", \"offset\": " + offset + "}",
                            MediaType.get("application/json; charset=utf-8")
                    ))
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    throw new RuntimeException("获取文档列表失败: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                JsonArray points = jsonResponse.getAsJsonObject("result").getAsJsonArray("points");
                
                List<Map<String, Object>> documents = new ArrayList<>();
                for (int i = 0; i < points.size(); i++) {
                    JsonObject point = points.get(i).getAsJsonObject();
                    JsonElement idElement = point.get("id");
                    String id = idElement != null ? idElement.getAsString() : "unknown";
                    JsonObject payload = point.getAsJsonObject("payload");
                    
                    Map<String, Object> doc = new HashMap<>();
                    doc.put("document_id", id);
                    
                    if (payload != null) {
                        if (payload.has("content")) {
                            JsonElement contentElement = payload.get("content");
                            if (contentElement != null) {
                                doc.put("content", contentElement.getAsString());
                            }
                        }
                        if (payload.has("filename")) {
                            JsonElement filenameElement = payload.get("filename");
                            if (filenameElement != null) {
                                doc.put("filename", filenameElement.getAsString());
                            }
                        }
                        if (payload.has("type")) {
                            JsonElement typeElement = payload.get("type");
                            if (typeElement != null) {
                                doc.put("type", typeElement.getAsString());
                            }
                        }
                        if (payload.has("size")) {
                            JsonElement sizeElement = payload.get("size");
                            if (sizeElement != null) {
                                doc.put("size", sizeElement.getAsLong());
                            }
                        }
                        if (payload.has("uploadTime")) {
                            JsonElement uploadTimeElement = payload.get("uploadTime");
                            if (uploadTimeElement != null) {
                                doc.put("uploadTime", uploadTimeElement.getAsLong());
                            }
                        }
                        if (payload.has("timestamp")) {
                            JsonElement timestampElement = payload.get("timestamp");
                            if (timestampElement != null) {
                                doc.put("timestamp", timestampElement.getAsLong());
                            }
                        }
                    }
                    
                    documents.add(doc);
                }
                
                return documents;
            }
            
        } catch (Exception e) {
            logger.error("获取文档列表时发生异常", e);
            throw new RuntimeException("获取文档列表时发生异常", e);
        }
    }
    
    /**
     * 获取文档总数
     * @return 文档总数
     */
    public long getDocumentCount() {
        try {
            CollectionInfo info = getCollectionInfo();
            return info.getVectorsCount();
        } catch (Exception e) {
            logger.error("获取文档总数时发生异常", e);
            return 0;
        }
    }
    
    /**
     * 向量数据类
     */
    public static class VectorData {
        private String id;
        private List<Float> vector;
        private Map<String, Object> payload;
        
        public VectorData(String id, List<Float> vector, Map<String, Object> payload) {
            this.id = id;
            this.vector = vector;
            this.payload = payload;
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public List<Float> getVector() { return vector; }
        public void setVector(List<Float> vector) { this.vector = vector; }
        public Map<String, Object> getPayload() { return payload; }
        public void setPayload(Map<String, Object> payload) { this.payload = payload; }
    }
    
    /**
     * 搜索结果类
     */
    public static class SearchResult {
        private String id;
        private float score;
        private Map<String, Object> payload;
        
        public SearchResult(String id, float score, Map<String, Object> payload) {
            this.id = id;
            this.score = score;
            this.payload = payload;
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public float getScore() { return score; }
        public void setScore(float score) { this.score = score; }
        public Map<String, Object> getPayload() { return payload; }
        public void setPayload(Map<String, Object> payload) { this.payload = payload; }
    }
    
    /**
     * 集合信息类
     */
    public static class CollectionInfo {
        private int vectorSize;
        private long vectorsCount;
        private long indexedVectorsCount;
        
        public CollectionInfo(int vectorSize, long vectorsCount, long indexedVectorsCount) {
            this.vectorSize = vectorSize;
            this.vectorsCount = vectorsCount;
            this.indexedVectorsCount = indexedVectorsCount;
        }
        
        // Getters and Setters
        public int getVectorSize() { return vectorSize; }
        public void setVectorSize(int vectorSize) { this.vectorSize = vectorSize; }
        public long getVectorsCount() { return vectorsCount; }
        public void setVectorsCount(long vectorsCount) { this.vectorsCount = vectorsCount; }
        public long getIndexedVectorsCount() { return indexedVectorsCount; }
        public void setIndexedVectorsCount(long indexedVectorsCount) { this.indexedVectorsCount = indexedVectorsCount; }
    }
    
    /**
     * 验证向量是否成功存储
     */
    private void verifyVectorStored(String id) {
        try {
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName + "/points/" + id)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "无响应体";
                logger.info("验证向量存储，ID: {}, 响应状态: {}, 响应内容: {}", id, response.code(), responseBody);
                
                if (response.isSuccessful()) {
                    logger.info("向量 {} 验证存储成功", id);
                } else {
                    logger.warn("向量 {} 验证存储失败: {}", id, responseBody);
                }
            }
        } catch (Exception e) {
            logger.error("验证向量存储时发生异常，ID: {}", id, e);
        }
    }
    
    /**
     * 检查集合是否存在
     */
    private void checkCollectionExists() {
        try {
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "无响应体";
                logger.info("检查集合存在性，集合: {}, 响应状态: {}, 响应内容: {}", collectionName, response.code(), responseBody);
                
                if (response.code() == 404) {
                    logger.warn("集合 {} 不存在！", collectionName);
                    throw new RuntimeException("集合 " + collectionName + " 不存在");
                } else if (!response.isSuccessful()) {
                    logger.error("检查集合存在性失败: {}", responseBody);
                    throw new RuntimeException("检查集合存在性失败: " + response.code());
                }
            }
        } catch (Exception e) {
            logger.error("检查集合存在性时发生异常", e);
            throw new RuntimeException("检查集合存在性时发生异常", e);
        }
    }
    
    /**
     * 获取集合统计信息（用于调试）
     */
    public void getCollectionStats() {
        try {
            Request request = new Request.Builder()
                    .url(baseUrl + "/collections/" + collectionName)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "无响应体";
                logger.info("集合统计信息，集合: {}, 响应状态: {}, 响应内容: {}", collectionName, response.code(), responseBody);
            }
        } catch (Exception e) {
            logger.error("获取集合统计信息时发生异常", e);
        }
    }
}