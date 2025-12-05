package io.openmessaging.crossborder.hub;

import io.openmessaging.KeyValue;
import io.openmessaging.OMS;
import io.openmessaging.crossborder.message.CrossBorderMessage;
import io.openmessaging.crossborder.message.CrossBorderMessageFactory;
import io.openmessaging.crossborder.message.DefaultCrossBorderMessageFactory;
import io.openmessaging.crossborder.message.CrossBorderMessageFactory.CustomsDeclaration;
import io.openmessaging.crossborder.message.CrossBorderMessage.Location;
import io.openmessaging.crossborder.web.WebServer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 跨境电商消息枢纽启动类
 */
public class CrossBorderMessageHubStartup {
    private static final boolean ENABLE_WEB_SERVER = true;
    private static WebServer webServer;
    private static ScheduledExecutorService scheduler;
    private static boolean running = false;
    
    public static void main(String[] args) {
        // 创建配置
        KeyValue config = OMS.newKeyValue();
        config.put("accessPointUrl", "oms:rocketmq://localhost:9876/default");
        config.put("queueNames", "crossborder-messages");
        config.put("threadPoolSize", 10);
        config.put("targetTimeZone", "UTC");
        config.put("targetLanguage", "en");
        
        // 创建消息枢纽
        CrossBorderMessageHub messageHub = new CrossBorderMessageHub(config);
        
        // 启动消息枢纽
        startMessageHub(messageHub);
        
        // 添加关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down CrossBorderMessageHub...");
            stopMessageHub(messageHub);
            System.out.println("CrossBorderMessageHub shut down successfully");
        }));
        
        // 保持程序运行
        System.out.println("CrossBorderMessageHub started successfully. Press Ctrl+C to exit.");
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 启动消息枢纽及相关组件
     */
    private static void startMessageHub(CrossBorderMessageHub messageHub) {
        if (running) {
            System.out.println("消息枢纽已经在运行中");
            return;
        }
        
        System.out.println("===========================================");
        System.out.println("正在启动跨境电商供应链协同消息枢纽");
        System.out.println("===========================================");
        
        try {
            // 启动消息枢纽
            messageHub.start();
            
            // 注册自定义消息处理器
            registerCustomMessageProcessors(messageHub);
            
            // 启动Web服务器
            if (ENABLE_WEB_SERVER) {
                startWebServer();
            }
            
            // 启动定时任务
            startScheduledTasks();
            
            running = true;
            
            System.out.println("===========================================");
            System.out.println("跨境电商供应链协同消息枢纽 启动成功！");
            System.out.println("支持的功能:");
            System.out.println("  ✓ 海关合规校验: 启用");
            System.out.println("  ✓ 多语言消息转码: 启用");
            System.out.println("  ✓ 跨时区时序同步: 启用");
            System.out.println("  ✓ Web可视化界面: " + (ENABLE_WEB_SERVER ? "启用" : "禁用"));
            if (ENABLE_WEB_SERVER) {
                System.out.println("  ✓ Web访问地址: http://localhost:8080");
            }
            System.out.println("===========================================");
            
            // 演示发送消息
            demoSendMessages(messageHub);
            
        } catch (Exception e) {
            System.err.println("启动消息枢纽失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 启动Web服务器
     */
    private static void startWebServer() throws Exception {
        webServer = new WebServer();
        
        // 在单独的线程中启动Web服务器
        Thread webServerThread = new Thread(() -> {
            try {
                webServer.start();
            } catch (Exception e) {
                System.err.println("启动Web服务器失败: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        webServerThread.setDaemon(true);
        webServerThread.start();
        
        // 等待Web服务器启动
        Thread.sleep(1000);
    }
    
    /**
     * 启动定时任务
     */
    private static void startScheduledTasks() {
        scheduler = Executors.newScheduledThreadPool(1);
        
        // 示例：每分钟打印一次消息统计
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println("[Scheduled Task] Message statistics: TODO");
        }, 1, 60, TimeUnit.SECONDS);
    }
    
    /**
     * 停止消息枢纽及相关组件
     */
    private static void stopMessageHub(CrossBorderMessageHub messageHub) {
        if (!running) {
            System.out.println("消息枢纽已经停止");
            return;
        }
        
        System.out.println("===========================================");
        System.out.println("正在停止跨境电商供应链协同消息枢纽");
        System.out.println("===========================================");
        
        try {
            // 停止Web服务器
            if (webServer != null) {
                webServer.stop();
            }
            
            // 停止定时任务
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.shutdown();
                scheduler.awaitTermination(5, TimeUnit.SECONDS);
            }
            
            // 停止消息枢纽
            if (messageHub != null) {
                messageHub.stop();
            }
            
            running = false;
            
            System.out.println("===========================================");
            System.out.println("跨境电商供应链协同消息枢纽 已停止！");
            System.out.println("===========================================");
            
        } catch (Exception e) {
            System.err.println("停止消息枢纽失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 注册自定义消息处理器
     * @param messageHub 消息枢纽
     */
    private static void registerCustomMessageProcessors(CrossBorderMessageHub messageHub) {
        // 注册自定义订单创建消息处理器
        messageHub.registerMessageProcessor(
                CrossBorderMessage.MessageType.ORDER_CREATED,
                (message, context) -> {
                    System.out.println("Custom processing ORDER_CREATED message: " + message.getMessageReceipt());
                    System.out.println("Order ID: " + message.getOrderId());
                    System.out.println("Tracking Number: " + message.getTrackingNumber());
                    System.out.println("Sender Country: " + message.getExtraProperties().get("senderCountry"));
                    System.out.println("Receiver Country: " + message.getExtraProperties().get("receiverCountry"));
                }
        );
        
        // 注册自定义订单送达消息处理器
        messageHub.registerMessageProcessor(
                CrossBorderMessage.MessageType.ORDER_DELIVERED,
                (message, context) -> {
                    System.out.println("Custom processing ORDER_DELIVERED message: " + message.getMessageReceipt());
                    System.out.println("Order ID: " + message.getOrderId());
                    System.out.println("Tracking Number: " + message.getTrackingNumber());
                    System.out.println("Delivery Time: " + message.getExtraProperties().get("deliveryTime"));
                    System.out.println("Receiver Name: " + message.getExtraProperties().get("receiverName"));
                }
        );
    }
    
    /**
     * 演示发送消息
     * @param messageHub 消息枢纽
     */
    private static void demoSendMessages(CrossBorderMessageHub messageHub) {
        CrossBorderMessageFactory messageFactory = messageHub.getMessageFactory();
        
        // 演示1：发送订单创建消息
        CrossBorderMessage orderCreatedMessage = messageFactory.createOrderCreatedMessage(
                "ORDER_001",
                "TRACK_001",
                "CN",
                "US",
                System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000 // 7天后送达
        );
        messageHub.sendMessage(orderCreatedMessage);
        System.out.println("Sent ORDER_CREATED message: " + orderCreatedMessage.getMessageReceipt());
        
        // 演示2：发送海关申报消息
        CustomsDeclaration customsDeclaration = new CustomsDeclaration(
                "HS123456789",
                "Electronics",
                100.00,
                "USD",
                2.5,
                "kg",
                "CN",
                "US"
        );
        
        CrossBorderMessage customsDeclarationMessage = messageFactory.createCustomsDeclarationMessage(
                "ORDER_001",
                "TRACK_001",
                customsDeclaration
        );
        messageHub.sendMessage(customsDeclarationMessage);
        System.out.println("Sent CUSTOMS_DECLARATION message: " + customsDeclarationMessage.getMessageReceipt());
        
        // 演示3：发送物流更新消息
        Location location = new Location(39.9042, 116.4074, "Beijing, China");
        
        CrossBorderMessage logisticsUpdateMessage = messageFactory.createLogisticsUpdateMessage(
                "ORDER_001",
                "TRACK_001",
                "IN_TRANSIT",
                System.currentTimeMillis(),
                location
        );
        messageHub.sendMessage(logisticsUpdateMessage);
        System.out.println("Sent LOGISTICS_UPDATE message: " + logisticsUpdateMessage.getMessageReceipt());
        
        // 演示4：发送订单异常消息
        CrossBorderMessage orderExceptionMessage = messageFactory.createOrderExceptionMessage(
                "ORDER_001",
                "TRACK_001",
                "DELAY",
                "Flight delay due to bad weather"
        );
        messageHub.sendMessage(orderExceptionMessage);
        System.out.println("Sent ORDER_EXCEPTION message: " + orderExceptionMessage.getMessageReceipt());
        
        // 演示5：发送关税支付消息
        CrossBorderMessage dutyPaymentMessage = messageFactory.createDutyPaymentMessage(
                "ORDER_001",
                "TRACK_001",
                15.50,
                "USD",
                "PAID",
                System.currentTimeMillis()
        );
        messageHub.sendMessage(dutyPaymentMessage);
        System.out.println("Sent DUTY_PAYMENT message: " + dutyPaymentMessage.getMessageReceipt());
        
        System.out.println("All demo messages sent successfully");
    }
}