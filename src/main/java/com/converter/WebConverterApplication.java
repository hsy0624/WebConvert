package com.converter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Web格式转化工具 - 主启动类
 * <p>
 * 支持功能：
 * 1. 图片格式转换（PNG / JPG / WebP 互转）
 * 2. 音频格式转换（MP3 / WAV / FLAC 互转，依赖 FFmpeg）
 * 3. 用户注册与登录（Spring Security + JWT）
 * 4. 转换历史记录持久化（JPA + 数据库）
 * </p>
 *
 * @author converter
 */
@SpringBootApplication
public class WebConverterApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebConverterApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  Web格式转化工具已启动！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  H2控制台: http://localhost:8080/h2-console");
        System.out.println("===========================================");
    }
}
