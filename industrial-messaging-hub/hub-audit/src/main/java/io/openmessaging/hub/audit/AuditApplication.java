package io.openmessaging.hub.audit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring Boot应用主类
 * 启动审计服务
 */
@SpringBootApplication(scanBasePackages = "io.openmessaging.hub")
@EntityScan(basePackages = "io.openmessaging.hub.audit.entity")
@EnableJpaRepositories(basePackages = "io.openmessaging.hub.audit.repository")
public class AuditApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AuditApplication.class, args);
    }
}