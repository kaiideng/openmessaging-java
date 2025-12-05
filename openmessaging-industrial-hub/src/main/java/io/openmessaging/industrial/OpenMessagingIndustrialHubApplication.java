package io.openmessaging.industrial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OpenMessaging工业数据共享中心应用程序启动器
 */
@SpringBootApplication
public class OpenMessagingIndustrialHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenMessagingIndustrialHubApplication.class, args);
        System.out.println("OpenMessaging工业数据共享中心已成功启动！");
    }

}
