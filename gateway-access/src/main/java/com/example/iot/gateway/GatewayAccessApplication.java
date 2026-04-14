package com.example.iot.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.iot")
public class GatewayAccessApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayAccessApplication.class, args);
    }
}
