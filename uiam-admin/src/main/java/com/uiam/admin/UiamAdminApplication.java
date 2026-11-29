package com.uiam.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UiamAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(UiamAdminApplication.class, args);
        System.out.println("""

            ==========================================
             UIAM admin backend started successfully
             Backend API: http://localhost:8080
             Admin web:   http://localhost:3000
            ==========================================
            """);
    }
}
