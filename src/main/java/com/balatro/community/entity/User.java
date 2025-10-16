package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体类
 */
@TableName("users")
@Data
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;
    
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @NotBlank(message = "密码不能为空")
    @TableField("password_hash")
    private String passwordHash;
    
    @TableField("avatar_url")
    private String avatarUrl;
    
    private String bio;
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField("is_active")
    private Boolean isActive = true;
    
    private String role = "USER";
    
    // 关联关系 - MyBatis-Plus中不需要在实体类中定义关联关系
    @TableField(exist = false)
    private List<Post> posts = new ArrayList<>();
    
    @TableField(exist = false)
    private List<Comment> comments = new ArrayList<>();
    
    @TableField(exist = false)
    private List<Vote> votes = new ArrayList<>();
    
    // 关注相关字段（非数据库字段）
    @TableField(exist = false)
    private int followingCount = 0;  // 关注数量
    
    @TableField(exist = false)
    private int followerCount = 0;   // 粉丝数量
    
    @TableField(exist = false)
    private boolean isFollowing = false;  // 当前用户是否已关注此用户
    
    // 构造函数
    public User() {}
    
    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                ", isActive=" + isActive +
                '}';
    }
}


