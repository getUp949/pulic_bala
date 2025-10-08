package com.balatro.community.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 登录验证注解
 * 标记在需要登录才能访问的方法上
 * 
 * @author Balatro Community
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginRequired {
    
    /**
     * 是否需要管理员权限
     * 默认为 false，只需要普通用户登录
     * 设置为 true 时，需要管理员权限
     */
    boolean admin() default false;
    
    /**
     * 权限描述，用于日志记录
     */
    String description() default "";
}
