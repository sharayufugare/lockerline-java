package com.lockerline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LockerLineApplication {
    public static void main(String[] args) {
        SpringApplication.run(LockerLineApplication.class, args);
    }
}