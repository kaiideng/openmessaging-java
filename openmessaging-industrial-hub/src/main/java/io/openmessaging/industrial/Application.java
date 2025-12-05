package io.openmessaging.industrial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 安全消息交换平台的Spring Boot应用主类
 */
@SpringBootApplication
public class Application extends SpringBootServletInitializer {

    /**
     * 应用程序的入口点
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("政务数据共享安全消息交换平台已成功启动！");
    }
}
