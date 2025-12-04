package io.openmessaging.broker;

import io.openmessaging.*;
import io.openmessaging.consumer.MessageListener;
import io.openmessaging.consumer.PushConsumer;
import io.openmessaging.message.Message;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.TransactionStateCheckListener;
import io.openmessaging.producer.TransactionalResult;

import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * 高性能消息交换服务启动类
 * 用于启动服务并提供简单的使用示例
 */
public class MessageExchangeServiceBootstrap {

    private static final String OMS_DRIVER_URL = "oms:rocketmq://localhost:9876/default_namespace";    
    private static final String TEST_QUEUE_NAME = "TEST_FINANCIAL_QUEUE";
    public static void main(String[] args) {
        try {
            // 启动高性能消息交换服务
            HighPerformanceMessageExchangeService service = startMessageExchangeService();

            // 演示1：发送普通消息
            System.out.println("\n=== 演示1：发送普通消息 ===");
            sendNormalMessage(service);

            // 演示2：发送事务消息
            System.out.println("\n=== 演示2：发送事务消息 ===");
            sendTransactionalMessage(service);

            // 演示3：消费消息
            System.out.println("\n=== 演示3：消费消息 ===");
            consumeMessage(service);

            // 等待用户输入，然后停止服务
            System.out.println("\n\n服务已启动，按回车键停止服务...");
            System.in.read();

            // 停止服务
            service.shutdown();
            System.out.println("服务已停止。");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 启动高性能消息交换服务
     */
    private static HighPerformanceMessageExchangeService startMessageExchangeService() {
        // 获取OMS消息访问点
        MessagingAccessPoint messagingAccessPoint = OMS.getMessagingAccessPoint(OMS_DRIVER_URL);

        // 创建高性能消息交换服务
        HighPerformanceMessageExchangeService service = new HighPerformanceMessageExchangeService(messagingAccessPoint);

        // 启动服务
        service.startup();

        return service;
    }

    /**
     * 发送普通消息
     */
    private static void sendNormalMessage(HighPerformanceMessageExchangeService service) {
        // 创建高性能生产者
        Producer producer = service.createHighPerformanceProducer();

        // 启动生产者
        producer.startup();

        try {
            // 创建消息
            String messageBody = "这是一条普通的金融交易消息";
            Message message = producer.createBytesMessage(TEST_QUEUE_NAME, messageBody.getBytes(Charset.forName("UTF-8")));

            // 发送消息
            producer.send(message);
            System.out.println("普通消息发送成功：" + messageBody);

        } catch (Exception e) {
            System.err.println("普通消息发送失败：" + e.getMessage());
        } finally {
            // 关闭生产者
            producer.shutdown();
        }
    }

    /**
     * 发送事务消息
     */
    private static void sendTransactionalMessage(HighPerformanceMessageExchangeService service) {
        // 创建事务状态检查监听器
        TransactionStateCheckListener listener = transactionId -> {
            // 这里应该实现事务状态的检查逻辑
            // 例如，查询本地数据库或其他持久化存储
            System.out.println("检查事务状态：" + transactionId);
            return HighPerformanceMessageExchangeService.TransactionState.COMMITTED;
        };

        // 创建支持事务的高性能生产者
        Producer producer = service.createHighPerformanceTransactionalProducer(listener);

        // 启动生产者
        producer.startup();

        try {
            // 开始事务
            String transactionId = service.beginTransaction();
            System.out.println("开始事务：" + transactionId);

            // 创建事务消息
            String messageBody = "这是一条事务性的金融交易消息";
            Message message = producer.createBytesMessage(TEST_QUEUE_NAME, messageBody.getBytes(Charset.forName("UTF-8")));

            // 发送准备消息
            TransactionalResult result = producer.prepare(message);
            System.out.println("准备消息发送成功：" + messageBody);

            // 执行本地事务（例如，更新数据库）
            boolean localTransactionSuccess = executeLocalTransaction();

            if (localTransactionSuccess) {
                // 本地事务执行成功，提交事务
                result.commit();
                service.commitTransaction(transactionId);
                System.out.println("事务提交成功：" + transactionId);
            } else {
                // 本地事务执行失败，回滚事务
                result.rollback();
                service.rollbackTransaction(transactionId);
                System.out.println("事务回滚成功：" + transactionId);
            }

        } catch (Exception e) {
            System.err.println("事务消息发送失败：" + e.getMessage());
        } finally {
            // 关闭生产者
            producer.shutdown();
        }
    }

    /**
     * 执行本地事务
     */
    private static boolean executeLocalTransaction() {
        try {
            // 这里应该实现本地事务的逻辑
            // 例如，更新数据库中的交易记录
            System.out.println("执行本地事务...");

            // 模拟本地事务执行成功
            return true;

        } catch (Exception e) {
            System.err.println("本地事务执行失败：" + e.getMessage());
            return false;
        }
    }

    /**
     * 消费消息
     */
    private static void consumeMessage(HighPerformanceMessageExchangeService service) {
        // 创建高性能消费者
        PushConsumer consumer = service.createHighPerformanceConsumer();

        // 启动消费者
        consumer.startup();

        try {
            // 绑定队列并设置消息监听器
            consumer.bindQueue(Arrays.asList(TEST_QUEUE_NAME), new MessageListener() {
                @Override
                public void onReceived(Message message, Context context) {
                    // 处理接收到的消息
                    String messageBody = new String(message.getData(), Charset.forName("UTF-8"));
                    System.out.println("接收到消息：" + messageBody);

                    // 确认消息
                    context.ack();
                }
            });

            System.out.println("消费者已启动，正在等待消息...");

            // 等待一段时间让消费者接收消息
            Thread.sleep(5000);

        } catch (Exception e) {
            System.err.println("消费消息失败：" + e.getMessage());
        } finally {
            // 关闭消费者
            consumer.shutdown();
        }
    }
}
