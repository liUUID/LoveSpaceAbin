package com.uiam.file;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FilePlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(FilePlatformApplication.class, args);
        System.out.println("""
                
                ==========================================
                 UIAM 文件上传平台启动成功
                 Backend: http://localhost:8082
                 SSO 登录: 未登录自动跳转认证中心
                ==========================================
                """);
    }
}
