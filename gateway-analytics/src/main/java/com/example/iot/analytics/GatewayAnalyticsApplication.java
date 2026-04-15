package com.example.iot.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.iot")
public class GatewayAnalyticsApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayAnalyticsApplication.class, args);
    }
}
