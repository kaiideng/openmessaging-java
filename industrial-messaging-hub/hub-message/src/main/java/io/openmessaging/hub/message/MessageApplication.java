package io.openmessaging.hub.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring Boot应用主类
 * 启动消息服务
 */
@SpringBootApplication(scanBasePackages = "io.openmessaging.hub")
@EntityScan(basePackages = "io.openmessaging.hub.message.entity")
@EnableJpaRepositories(basePackages = "io.openmessaging.hub.message.repository")
public class MessageApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MessageApplication.class, args);
    }
}