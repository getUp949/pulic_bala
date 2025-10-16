package com.balatro.community.config;

import com.balatro.community.interceptor.AuthInterceptor;
import com.balatro.community.interceptor.RequestLoggingInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.path:uploads/}")
    private String uploadPath;
    
    @Autowired
    private AuthInterceptor authInterceptor;

    //拦截获取图片等动态资源的请求
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射
        registry.addResourceHandler("/api/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }
    @Autowired
    private RequestLoggingInterceptor requestLoggingInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加认证拦截器 - 优先级高，先执行
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**") // 拦截所有API路径
                .excludePathPatterns("/error", "/uploads/**"); // 排除错误页面和静态资源

        // 添加请求日志拦截器 - 优先级低，后执行
        registry.addInterceptor(requestLoggingInterceptor)
                .addPathPatterns("/**") // 拦截所有路径
                .excludePathPatterns("/error"); // 排除错误页面
    }
}