package com.finance.messaging.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.finance.messaging")
public class FinanceMessagingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceMessagingApplication.class, args);
    }
}