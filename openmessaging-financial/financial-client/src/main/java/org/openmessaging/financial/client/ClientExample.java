package org.openmessaging.financial.client;

import org.openmessaging.financial.common.model.TransactionMessage;

import javax.net.ssl.SSLException;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 客户端示例程序
 * 演示如何使用客户端发送交易消息
 */
public class ClientExample {

    private static final Random random = new Random();
    private static final String[] TRANSACTION_TYPES = {"DEPOSIT", "WITHDRAW", "TRANSFER", "PAYMENT"};
    private static final String[] CURRENCIES = {"USD", "EUR", "CNY", "GBP"};

    public static void main(String[] args) throws SSLException, InterruptedException {
        // 创建客户端
        FinancialMessageClient client = new FinancialMessageClient();

        // 连接到broker
        if (!client.connect()) {
            System.err.println("Failed to connect to broker");
            return;
        }

        // 创建线程池发送消息
        ExecutorService executorService = Executors.newFixedThreadPool(10);

        // 发送100条测试消息
        for (int i = 0; i < 100; i++) {
            executorService.submit(() -> {
                try {
                    // 创建交易消息
                    TransactionMessage message = createTestMessage();

                    // 发送消息
                    boolean success = client.sendMessage(message);
                    if (!success) {
                        System.err.println("Failed to send message: " + message.getMessageId());
                    }

                    // 随机延迟
                    Thread.sleep(random.nextInt(100));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // 等待所有消息发送完成
        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        // 等待一段时间后断开连接
        Thread.sleep(5000);
        client.disconnect();
    }

    /**
     * 创建测试交易消息
     * @return 交易消息
     */
    private static TransactionMessage createTestMessage() {
        TransactionMessage message = new TransactionMessage();
        message.setTransactionId("TXN" + System.currentTimeMillis() + random.nextInt(1000));
        message.setTransactionType(TRANSACTION_TYPES[random.nextInt(TRANSACTION_TYPES.length)]);
        message.setSenderId("CLIENT" + random.nextInt(1000));
        message.setReceiverId("SERVER" + random.nextInt(10));
        message.setAmount(random.nextDouble() * 10000);
        message.setCurrency(CURRENCIES[random.nextInt(CURRENCIES.length)]);
        message.setContent("Test transaction message");
        return message;
    }
}