package com.balatro.community.service;

import com.balatro.community.mapper.PostMapper;
import com.balatro.community.mapper.CommentMapper;
import com.balatro.community.mapper.VoteMapper;
import com.balatro.community.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 社区统计服务
 */
@Service
public class StatsService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VoteMapper voteMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取社区总体统计信息
     */
    public Map<String, Object> getCommunityStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 基础统计
            long totalPosts = postMapper.selectCount(null);
            long totalComments = commentMapper.selectCount(null);
            long totalUsers = userMapper.selectCount(null);
            long totalVotes = voteMapper.selectCount(null);
            
            // 今日统计
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            long todayPosts = postMapper.countByDateRange(today, LocalDateTime.now());
            long todayComments = commentMapper.countByDateRange(today, LocalDateTime.now());
            long todayUsers = userMapper.countByDateRange(today, LocalDateTime.now());
            
            // 本周统计
            LocalDateTime weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
            long weekPosts = postMapper.countByDateRange(weekStart, LocalDateTime.now());
            long weekComments = commentMapper.countByDateRange(weekStart, LocalDateTime.now());
            long weekUsers = userMapper.countByDateRange(weekStart, LocalDateTime.now());
            
            // 本月统计
            LocalDateTime monthStart = today.withDayOfMonth(1);
            long monthPosts = postMapper.countByDateRange(monthStart, LocalDateTime.now());
            long monthComments = commentMapper.countByDateRange(monthStart, LocalDateTime.now());
            long monthUsers = userMapper.countByDateRange(monthStart, LocalDateTime.now());
            
            stats.put("success", true);
            stats.put("totalPosts", totalPosts);
            stats.put("totalComments", totalComments);
            stats.put("totalUsers", totalUsers);
            stats.put("totalVotes", totalVotes);
            
            // 时间统计
            Map<String, Object> timeStats = new HashMap<>();
            timeStats.put("today", Map.of(
                "posts", todayPosts,
                "comments", todayComments,
                "users", todayUsers
            ));
            timeStats.put("week", Map.of(
                "posts", weekPosts,
                "comments", weekComments,
                "users", weekUsers
            ));
            timeStats.put("month", Map.of(
                "posts", monthPosts,
                "comments", monthComments,
                "users", monthUsers
            ));
            stats.put("timeStats", timeStats);
            
            // 活跃度统计
            Map<String, Object> activityStats = new HashMap<>();
            activityStats.put("avgPostsPerDay", todayPosts);
            activityStats.put("avgCommentsPerDay", todayComments);
            activityStats.put("avgUsersPerDay", todayUsers);
            activityStats.put("commentsPerPost", totalPosts > 0 ? (double) totalComments / totalPosts : 0.0);
            activityStats.put("votesPerPost", totalPosts > 0 ? (double) totalVotes / totalPosts : 0.0);
            stats.put("activityStats", activityStats);
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }

    /**
     * 获取帖子统计信息
     */
    public Map<String, Object> getPostStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long totalPosts = postMapper.selectCount(null);
            long pinnedPosts = postMapper.countPinnedPosts();
            long hotPosts = postMapper.countHotPosts();
            
            // 按分类统计
            Map<String, Long> categoryStats = new HashMap<>();
            categoryStats.put("general", postMapper.countByCategory("general"));
            categoryStats.put("strategy", postMapper.countByCategory("strategy"));
            categoryStats.put("card-analysis", postMapper.countByCategory("card-analysis"));
            categoryStats.put("gameplay", postMapper.countByCategory("gameplay"));
            categoryStats.put("help", postMapper.countByCategory("help"));
            
            // 热门帖子（按投票分数排序）
            long topVotedPosts = postMapper.countTopVotedPosts();
            
            stats.put("success", true);
            stats.put("totalPosts", totalPosts);
            stats.put("pinnedPosts", pinnedPosts);
            stats.put("hotPosts", hotPosts);
            stats.put("topVotedPosts", topVotedPosts);
            stats.put("categoryStats", categoryStats);
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }

    /**
     * 获取用户统计信息
     */
    public Map<String, Object> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long totalUsers = userMapper.selectCount(null);
            long activeUsers = userMapper.countActiveUsers();
            LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
            long newUsers = userMapper.countNewUsers(weekAgo);
            
            // 用户活跃度统计
            Map<String, Object> activityStats = new HashMap<>();
            activityStats.put("totalUsers", totalUsers);
            activityStats.put("activeUsers", activeUsers);
            activityStats.put("newUsers", newUsers);
            activityStats.put("activeRate", totalUsers > 0 ? (double) activeUsers / totalUsers : 0.0);
            
            stats.put("success", true);
            stats.put("activityStats", activityStats);
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }

    /**
     * 获取评论统计信息
     */
    public Map<String, Object> getCommentStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long totalComments = commentMapper.selectCount(null);
            long topLevelComments = commentMapper.countTopLevelComments();
            long replies = commentMapper.countReplies();
            
            // 评论活跃度
            Map<String, Object> activityStats = new HashMap<>();
            activityStats.put("totalComments", totalComments);
            activityStats.put("topLevelComments", topLevelComments);
            activityStats.put("replies", replies);
            activityStats.put("avgRepliesPerComment", topLevelComments > 0 ? (double) replies / topLevelComments : 0.0);
            
            stats.put("success", true);
            stats.put("activityStats", activityStats);
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }

    /**
     * 获取投票统计信息
     */
    public Map<String, Object> getVoteStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long totalVotes = voteMapper.selectCount(null);
            long upvotes = voteMapper.countUpvotes();
            long downvotes = voteMapper.countDownvotes();
            
            // 投票分布
            Map<String, Object> voteDistribution = new HashMap<>();
            voteDistribution.put("totalVotes", totalVotes);
            voteDistribution.put("upvotes", upvotes);
            voteDistribution.put("downvotes", downvotes);
            voteDistribution.put("upvoteRate", totalVotes > 0 ? (double) upvotes / totalVotes : 0.0);
            voteDistribution.put("downvoteRate", totalVotes > 0 ? (double) downvotes / totalVotes : 0.0);
            
            stats.put("success", true);
            stats.put("voteDistribution", voteDistribution);
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }
}
