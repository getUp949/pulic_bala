package com.balatro.community.interceptor;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.service.RedisService;
import com.balatro.community.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证拦截器
 */
@Component
public class  AuthInterceptor implements HandlerInterceptor {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthInterceptor.class);
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisService redisService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = getClientIpAddress(request);
        
        logger.info("🔐 AuthInterceptor 拦截请求: {} {} from IP: {}", method, requestPath, clientIp);
        
        // 设置CORS头
        setCorsHeaders(response);
        
        // 处理预检请求
        if ("OPTIONS".equals(method)) {
            logger.info("✅ 处理OPTIONS预检请求: {}", requestPath);
            response.setStatus(HttpServletResponse.SC_OK);
            return false;
        }
        
        // 检查是否需要登录验证
        LoginRequired loginRequired = getLoginRequiredAnnotation(handler);
        if (loginRequired == null) {
            logger.info("✅ 无需登录验证，直接放行: {} {}", method, requestPath);
            return true;
        }
        
        logger.info("🔍 需要登录验证: {} {} (描述: {})", method, requestPath, 
                   loginRequired.description().isEmpty() ? "无" : loginRequired.description());
        
        // 获取Authorization头
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("❌ 未提供认证token: {} {}", method, requestPath);
            sendErrorResponse(response, "未提供认证token", 401);
            return false;
        }
        
        logger.info("🔑 找到Authorization头，开始验证token");
        
        // 提取token
        String token = jwtUtil.extractTokenFromHeader(authHeader);
        if (token == null) {
            logger.warn("❌ 无效的token格式: {} {}", method, requestPath);
            sendErrorResponse(response, "无效的token格式", 401);
            return false;
        }
        
        logger.info("🔍 提取到token，开始验证JWT");
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            logger.warn("❌ JWT token验证失败: {} {}", method, requestPath);
            sendErrorResponse(response, "token已过期或无效", 401);
            return false;
        }
        
        logger.info("✅ JWT token验证通过，检查Redis中的token");
        
        // 检查Redis中的token
        if (!redisService.isTokenValid(token)) {
            logger.warn("❌ Redis中token已失效: {} {}", method, requestPath);
            sendErrorResponse(response, "token已失效", 401);
            return false;
        }
        
        logger.info("✅ Redis中token有效，获取用户信息");
        
        // 获取用户信息
        Long userId = redisService.getUserIdByToken(token);
        if (userId == null) {
            logger.warn("❌ 无法从token获取用户ID: {} {}", method, requestPath);
            sendErrorResponse(response, "用户信息不存在", 401);
            return false;
        }
        
        RedisService.UserInfo userInfo = redisService.getUserInfo(userId);
        if (userInfo == null) {
            logger.warn("❌ 用户信息已过期: userId={}, {} {}", userId, method, requestPath);
            sendErrorResponse(response, "用户信息已过期", 401);
            return false;
        }
        
        logger.info("✅ 用户信息获取成功: userId={}, username={}, role={}", 
                   userId, userInfo.getUsername(), userInfo.getRole());
        
        // 检查管理员权限
        if (loginRequired.admin() && !"ADMIN".equals(userInfo.getRole())) {
            logger.warn("❌ 权限不足: 需要ADMIN角色，当前角色={}, {} {}", 
                       userInfo.getRole(), method, requestPath);
            sendErrorResponse(response, "权限不足，需要管理员权限", 403);
            return false;
        }
        
        // 将用户信息存储到请求属性中
        request.setAttribute("userId", userId);
        request.setAttribute("username", userInfo.getUsername());
        request.setAttribute("role", userInfo.getRole());
        
        // 刷新token过期时间
        redisService.refreshToken(token);
        
        logger.info("✅ 认证成功，允许访问: {} {} (用户: {}, 管理员权限: {})", 
                   method, requestPath, userInfo.getUsername(), loginRequired.admin());
        return true;
    }
    
    /**
     * 获取LoginRequired注解
     */
    private LoginRequired getLoginRequiredAnnotation(Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return null;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        
        // 先检查方法上的注解
        LoginRequired loginRequired = method.getAnnotation(LoginRequired.class);
        if (loginRequired != null) {
            return loginRequired;
        }
        
        // 再检查类上的注解
        Class<?> clazz = handlerMethod.getBeanType();
        return clazz.getAnnotation(LoginRequired.class);
    }
    
    
    /**
     * 设置CORS头
     */
    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Max-Age", "3600");
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);
        errorResponse.put("timestamp", System.currentTimeMillis());
        
        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
    }
}
