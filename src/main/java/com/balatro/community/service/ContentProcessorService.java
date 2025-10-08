package com.balatro.community.service;

import com.balatro.community.entity.Post;
import com.balatro.community.entity.Comment;
import com.balatro.community.mapper.PostMapper;
import com.balatro.community.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 内容处理器服务
 * 负责从数据库内容中提取、清理和预处理文本用于RAG
 */
@Service
public class ContentProcessorService {
    
    @Autowired
    private PostMapper postMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    /**
     * 内容类型枚举
     */
    public enum ContentType {
        POST("post"),
        COMMENT("comment"),
        POST_WITH_COMMENTS("post_with_comments");
        
        private final String value;
        
        ContentType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
    }
    
    /**
     * 内容质量评估结果
     */
    public static class ContentQuality {
        private final boolean isHighQuality;
        private final double score;
        private final String reason;
        
        public ContentQuality(boolean isHighQuality, double score, String reason) {
            this.isHighQuality = isHighQuality;
            this.score = score;
            this.reason = reason;
        }
        
        public boolean isHighQuality() { return isHighQuality; }
        public double getScore() { return score; }
        public String getReason() { return reason; }
    }
    
    /**
     * 处理所有帖子内容
     */
    public void processAllPosts() {
        try {
            List<Post> posts = postMapper.selectList(null);
            System.out.println("开始处理 " + posts.size() + " 个帖子...");
            
            for (Post post : posts) {
                processPost(post);
            }
            
            System.out.println("帖子处理完成");
        } catch (Exception e) {
            System.err.println("处理帖子时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理所有评论内容
     */
    public void processAllComments() {
        try {
            List<Comment> comments = commentMapper.selectList(null);
            System.out.println("开始处理 " + comments.size() + " 个评论...");
            
            for (Comment comment : comments) {
                processComment(comment);
            }
            
            System.out.println("评论处理完成");
        } catch (Exception e) {
            System.err.println("处理评论时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理单个帖子
     */
    public void processPost(Post post) {
        try {
            // 评估内容质量
            ContentQuality quality = evaluateContentQuality(post.getContent(), ContentType.POST);
            
            if (!quality.isHighQuality()) {
                System.out.println("跳过低质量帖子 " + post.getId() + ": " + quality.getReason());
                return;
            }
            
            // 清理和预处理内容
            String processedContent = preprocessContent(post.getContent());
            
            // 构建元数据
            Map<String, String> metadata = new HashMap<>();
            metadata.put("type", ContentType.POST.getValue());
            metadata.put("id", post.getId().toString());
            metadata.put("title", post.getTitle());
            metadata.put("category", post.getCategory());
            metadata.put("author_id", post.getAuthorId().toString());
            metadata.put("vote_score", post.getVoteScore().toString());
            metadata.put("comment_count", post.getCommentCount().toString());
            metadata.put("created_at", post.getCreatedAt().toString());
            metadata.put("quality_score", String.valueOf(quality.getScore()));
            
            // 存储到向量数据库
            embeddingService.embedAndStore(processedContent, buildMetadataString(metadata));
            
            System.out.println("已处理帖子: " + post.getTitle());
            
        } catch (Exception e) {
            System.err.println("处理帖子 " + post.getId() + " 时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理单个评论
     */
    public void processComment(Comment comment) {
        try {
            // 评估内容质量
            ContentQuality quality = evaluateContentQuality(comment.getContent(), ContentType.COMMENT);
            
            if (!quality.isHighQuality()) {
                System.out.println("跳过低质量评论 " + comment.getId() + ": " + quality.getReason());
                return;
            }
            
            // 清理和预处理内容
            String processedContent = preprocessContent(comment.getContent());
            
            // 构建元数据
            Map<String, String> metadata = new HashMap<>();
            metadata.put("type", ContentType.COMMENT.getValue());
            metadata.put("id", comment.getId().toString());
            metadata.put("post_id", comment.getPostId().toString());
            metadata.put("author_id", comment.getAuthorId().toString());
            metadata.put("parent_id", comment.getParentId() != null ? comment.getParentId().toString() : "");
            metadata.put("vote_score", comment.getVoteScore().toString());
            metadata.put("created_at", comment.getCreatedAt().toString());
            metadata.put("quality_score", String.valueOf(quality.getScore()));
            
            // 存储到向量数据库
            embeddingService.embedAndStore(processedContent, buildMetadataString(metadata));
            
            System.out.println("已处理评论: " + comment.getId());
            
        } catch (Exception e) {
            System.err.println("处理评论 " + comment.getId() + " 时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理帖子及其评论（组合内容）
     */
    public void processPostWithComments(Post post) {
        try {
            // 获取帖子的所有评论
            List<Comment> comments = commentMapper.findByParentOrderByCreatedAtAsc(post.getId());
            
            // 组合帖子和评论内容
            StringBuilder combinedContent = new StringBuilder();
            combinedContent.append("帖子标题: ").append(post.getTitle()).append("\n\n");
            combinedContent.append("帖子内容: ").append(post.getContent()).append("\n\n");
            
            if (!comments.isEmpty()) {
                combinedContent.append("相关评论:\n");
                for (Comment comment : comments) {
                    combinedContent.append("- ").append(comment.getContent()).append("\n");
                }
            }
            
            // 评估内容质量
            ContentQuality quality = evaluateContentQuality(combinedContent.toString(), ContentType.POST_WITH_COMMENTS);
            
            if (!quality.isHighQuality()) {
                System.out.println("跳过低质量组合内容 " + post.getId() + ": " + quality.getReason());
                return;
            }
            
            // 清理和预处理内容
            String processedContent = preprocessContent(combinedContent.toString());
            
            // 构建元数据
            Map<String, String> metadata = new HashMap<>();
            metadata.put("type", ContentType.POST_WITH_COMMENTS.getValue());
            metadata.put("post_id", post.getId().toString());
            metadata.put("title", post.getTitle());
            metadata.put("category", post.getCategory());
            metadata.put("comment_count", String.valueOf(comments.size()));
            metadata.put("created_at", post.getCreatedAt().toString());
            metadata.put("quality_score", String.valueOf(quality.getScore()));
            
            // 存储到向量数据库
            embeddingService.embedAndStore(processedContent, buildMetadataString(metadata));
            
            System.out.println("已处理组合内容: " + post.getTitle() + " (包含 " + comments.size() + " 个评论)");
            
        } catch (Exception e) {
            System.err.println("处理组合内容 " + post.getId() + " 时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 评估内容质量
     */
    public ContentQuality evaluateContentQuality(String content, ContentType type) {
        if (content == null || content.trim().isEmpty()) {
            return new ContentQuality(false, 0.0, "内容为空");
        }
        
        double score = 0.0;
        List<String> reasons = new ArrayList<>();
        
        // 长度评估
        int length = content.length();
        if (length < 10) {
            return new ContentQuality(false, 0.0, "内容过短");
        } else if (length < 50) {
            score += 0.3;
            reasons.add("内容较短");
        } else if (length < 200) {
            score += 0.6;
        } else {
            score += 0.8;
        }
        
        // 信息密度评估
        int wordCount = content.split("\\s+").length;
        if (wordCount > 5) {
            score += 0.2;
        }
        
        // 特殊内容过滤
        if (content.matches(".*[\\u4e00-\\u9fa5].*")) {
            score += 0.1; // 包含中文内容加分
        }
        
        // 垃圾内容过滤
        if (isSpamContent(content)) {
            return new ContentQuality(false, 0.0, "疑似垃圾内容");
        }
        
        // 根据内容类型调整评分
        switch (type) {
            case POST:
                if (length > 100) score += 0.2;
                break;
            case COMMENT:
                if (length > 20) score += 0.1;
                break;
            case POST_WITH_COMMENTS:
                if (length > 200) score += 0.3;
                break;
        }
        
        boolean isHighQuality = score >= 0.5;
        String reason = isHighQuality ? "质量良好" : String.join(", ", reasons);
        
        return new ContentQuality(isHighQuality, score, reason);
    }
    
    /**
     * 预处理内容
     */
    private String preprocessContent(String content) {
        if (content == null) return "";
        
        // 移除多余的空白字符
        String processed = content.replaceAll("\\s+", " ").trim();
        
        // 移除HTML标签（如果有）
        processed = processed.replaceAll("<[^>]+>", "");
        
        // 移除特殊字符但保留中文、英文、数字和基本标点
        processed = processed.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\s.,!?;:()\\-\\[\\]{}]", "");
        
        return processed;
    }
    
    /**
     * 检查是否为垃圾内容
     */
    private boolean isSpamContent(String content) {
        String lowerContent = content.toLowerCase();
        
        // 检查重复字符
        if (content.matches(".*(.)\\1{10,}.*")) {
            return true;
        }
        
        // 检查常见垃圾内容模式
        String[] spamPatterns = {
            "广告", "推广", "刷", "代练", "外挂", "作弊",
            "spam", "advertisement", "promotion"
        };
        
        for (String pattern : spamPatterns) {
            if (lowerContent.contains(pattern)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 构建元数据字符串
     */
    private String buildMetadataString(Map<String, String> metadata) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append(";");
        }
        return sb.toString();
    }
    
    /**
     * 获取内容统计信息
     */
    public Map<String, Object> getContentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long postCount = postMapper.selectCount(null);
            long commentCount = commentMapper.selectCount(null);
            long embeddingCount = embeddingService.getStoredSegmentsCount();
            
            stats.put("total_posts", postCount);
            stats.put("total_comments", commentCount);
            stats.put("processed_embeddings", embeddingCount);
            stats.put("processing_rate", postCount > 0 ? (double) embeddingCount / postCount : 0.0);
            
        } catch (Exception e) {
            System.err.println("获取内容统计信息失败: " + e.getMessage());
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }
}