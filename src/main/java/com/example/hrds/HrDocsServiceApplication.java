package com.example.hrds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class HrDocsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrDocsServiceApplication.class, args);
    }
}
