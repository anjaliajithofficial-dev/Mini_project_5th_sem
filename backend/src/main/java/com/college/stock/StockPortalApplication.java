package com.college.stock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StockPortalApplication {
    public static void main(String[] args) {
        SpringApplication.run(StockPortalApplication.class, args);
    }
}