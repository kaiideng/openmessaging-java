package io.openmessaging.industrial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工业互联网设备协同消息枢纽的Spring Boot启动类
 */
@SpringBootApplication(scanBasePackages = "io.openmessaging.industrial")
public class IndustrialHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(IndustrialHubApplication.class, args);
    }
}
