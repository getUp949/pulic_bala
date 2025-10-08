package com.balatro.community.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.User;
import com.balatro.community.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务类
 */
@Service
@Transactional
public class UserService extends ServiceImpl<UserMapper, User> {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
    /**
     * 注册新用户
     */
    public User registerUser(String username, String email, String password) {
        if (existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        if (existsByEmail(email)) {
            throw new RuntimeException("邮箱已存在");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setIsActive(true);
        
        save(user);
        return user;
    }
    
    /**
     * 根据ID查找用户
     */
    public User findById(Long id) {
        return getById(id);
    }
    
    /**
     * 根据用户名查找用户
     */
    public User findByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return getOne(queryWrapper);
    }
    
    /**
     * 根据邮箱查找用户
     */
    public User findByEmail(String email) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email);
        return getOne(queryWrapper);
    }
    
    /**
     * 根据用户名或邮箱查找用户
     */
    public User findByUsernameOrEmail(String usernameOrEmail) {
        return baseMapper.findByUsernameOrEmail(usernameOrEmail);
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(User user) {
        updateById(user);
        return user;
    }
    
    /**
     * 更新用户密码
     */
    public void updatePassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        updateById(user);
    }
    
    /**
     * 检查密码是否正确
     */
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * 检查用户名是否存在
     */
    public boolean existsByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return count(queryWrapper) > 0;
    }
    
    /**
     * 检查邮箱是否存在
     */
    public boolean existsByEmail(String email) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email);
        return count(queryWrapper) > 0;
    }
    
    /**
     * 搜索用户
     */
    public List<User> searchUsers(String keyword) {
        return baseMapper.findByUsernameContaining(keyword);
    }
    
    /**
     * 获取所有活跃用户
     */
    public List<User> getAllActiveUsers() {
        return baseMapper.findActiveUsers();
    }
    
    /**
     * 删除用户
     */
    public void deleteUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setIsActive(false);
        updateById(user);
    }
}


