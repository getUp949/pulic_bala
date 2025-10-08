package com.balatro.community.config;

import com.balatro.community.interceptor.AuthInterceptor;
import com.balatro.community.interceptor.RequestLoggingInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private RequestLoggingInterceptor requestLoggingInterceptor;
    
    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加认证拦截器 - 优先级高，先执行
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**") // 拦截所有API路径
                .excludePathPatterns("/error"); // 排除错误页面
        
        // 添加请求日志拦截器 - 优先级低，后执行
        registry.addInterceptor(requestLoggingInterceptor)
                .addPathPatterns("/**") // 拦截所有路径
                .excludePathPatterns("/error"); // 排除错误页面
    }
}