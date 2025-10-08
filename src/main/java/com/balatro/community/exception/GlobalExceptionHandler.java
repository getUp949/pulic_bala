package com.balatro.community.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        // 记录详细的异常信息，包括堆栈跟踪
        logger.error("🚨 全局异常处理器捕获到异常", ex);
        logger.error("📍 异常详情 - 请求路径: {}, 方法: {}, 异常类型: {}, 异常消息: {}", 
                request.getRequestURI(), 
                request.getMethod(), 
                ex.getClass().getSimpleName(), 
                ex.getMessage());
        
        // 记录异常发生的具体位置
        StackTraceElement[] stackTrace = ex.getStackTrace();
        if (stackTrace.length > 0) {
            StackTraceElement firstElement = stackTrace[0];
            logger.error("📍 异常发生位置 - 类: {}, 方法: {}, 行号: {}", 
                    firstElement.getClassName(), 
                    firstElement.getMethodName(), 
                    firstElement.getLineNumber());
        }
        
        // 记录完整的堆栈跟踪（前10行）
        logger.error("📚 异常堆栈跟踪:");
        for (int i = 0; i < Math.min(stackTrace.length, 10); i++) {
            StackTraceElement element = stackTrace[i];
            logger.error("   at {}.{}({}:{})", 
                    element.getClassName(), 
                    element.getMethodName(), 
                    element.getFileName(), 
                    element.getLineNumber());
        }
        
        Map<String, String> error = new HashMap<>();
        error.put("error", "服务器内部错误");
        error.put("message", ex.getMessage());
        error.put("path", request.getRequestURI());
        error.put("timestamp", String.valueOf(System.currentTimeMillis()));
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
