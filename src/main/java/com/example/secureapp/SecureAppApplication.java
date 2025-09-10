package com.example.secureapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.secureapp")
public class SecureAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecureAppApplication.class, args);
    }
}
