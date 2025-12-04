package org.openmessaging.financial.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 金融交易消息系统Web应用主类
 * 启动前端可视化界面服务
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "org.openmessaging.financial.web",
        "org.openmessaging.financial.broker.service",
        "org.openmessaging.financial.common"
})
public class FinancialWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialWebApplication.class, args);
    }
}