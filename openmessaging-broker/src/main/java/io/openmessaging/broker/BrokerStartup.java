package io.openmessaging.broker;

import io.openmessaging.KeyValue;
import io.openmessaging.OMS;

import java.util.Scanner;

/**
 * Broker启动类
 * 提供命令行界面，让用户可以方便地启动、停止和管理Broker服务
 */
public class BrokerStartup {

    public static void main(String[] args) {
        System.out.println("OpenMessaging Broker Startup");
        System.out.println("Version: 1.0.0-beta");
        System.out.println();

        // 解析命令行参数
        KeyValue attributes = parseCommandLineArgs(args);

        // 创建Broker实例
        Broker broker = new BrokerImpl(attributes);

        // 启动Broker
        try {
            broker.start();
            System.out.println();
            System.out.println("Broker started successfully!");
            System.out.println("Broker ID: " + broker.brokerId());
            System.out.println("Broker Address: " + broker.brokerAddress());
            System.out.println();
            System.out.println("Type 'stop' to stop the broker.");
            System.out.println();

            // 等待用户输入
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("stop")) {
                    broker.stop();
                    System.out.println("Broker stopped successfully!");
                    break;
                } else {
                    System.out.println("Unknown command: " + input);
                    System.out.println("Type 'stop' to stop the broker.");
                }
            }

            scanner.close();
        } catch (Exception e) {
            System.err.println("Failed to start broker: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 解析命令行参数
     *
     * @param args 命令行参数
     * @return 属性配置
     */
    private static KeyValue parseCommandLineArgs(String[] args) {
        KeyValue attributes = OMS.newKeyValue();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--")) {
                String[] parts = arg.substring(2).split("=");
                if (parts.length == 2) {
                    attributes.put(parts[0], parts[1]);
                } else if (parts.length == 1) {
                    attributes.put(parts[0], "true");
                }
            }
        }

        return attributes;
    }
}
