package com.practice.bioservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class BioServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BioServiceApplication.class, args);
    }
}
