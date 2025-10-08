package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.balatro.community.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户数据访问层
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名或邮箱查找用户
     */
    @Select("SELECT * FROM users WHERE username = #{usernameOrEmail} OR email = #{usernameOrEmail}")
    User findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
    
    /**
     * 查找活跃用户
     */
    @Select("SELECT * FROM users WHERE is_active = true")
    List<User> findActiveUsers();
    
    /**
     * 根据用户名模糊查询
     */
    @Select("SELECT * FROM users WHERE username LIKE CONCAT('%', #{keyword}, '%') AND is_active = true")
    List<User> findByUsernameContaining(@Param("keyword") String keyword);
    
    /**
     * 统计指定时间范围内的用户数量
     */
    @Select("SELECT COUNT(*) FROM users WHERE created_at >= #{startTime} AND created_at <= #{endTime}")
    long countByDateRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计活跃用户数量
     */
    @Select("SELECT COUNT(*) FROM users WHERE is_active = true")
    long countActiveUsers();
    
    /**
     * 统计新用户数量（最近7天注册）
     */
    @Select("SELECT COUNT(*) FROM users WHERE created_at >= #{startTime}")
    long countNewUsers(@Param("startTime") LocalDateTime startTime);
}
