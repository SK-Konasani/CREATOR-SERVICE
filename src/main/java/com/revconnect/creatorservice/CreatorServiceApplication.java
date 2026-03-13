package com.revconnect.creatorservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@org.springframework.cloud.client.discovery.EnableDiscoveryClient
@EnableFeignClients
public class CreatorServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreatorServiceApplication.class, args);
    }
}
