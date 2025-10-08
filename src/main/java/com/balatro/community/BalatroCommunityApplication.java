package com.balatro.community;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 小丑牌社区应用主类
 */
@SpringBootApplication
@EnableCaching
public class BalatroCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(BalatroCommunityApplication.class, args);
    }
}


