package io.openmessaging.broker.net;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.openmessaging.broker.message.MessageRouter;
import io.openmessaging.broker.message.MessageStore;
import io.openmessaging.message.Message;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TCP服务器处理器
 * 处理客户端的连接、消息接收和发送等操作
 */
public class TcpServerHandler extends SimpleChannelInboundHandler<String> {

    private final MessageStore messageStore;
    private final MessageRouter messageRouter;
    private final ExecutorService messageProcessingPool;

    /**
     * 构造函数
     *
     * @param messageStore 消息存储
     * @param messageRouter 消息路由
     */
    public TcpServerHandler(MessageStore messageStore, MessageRouter messageRouter) {
        this.messageStore = messageStore;
        this.messageRouter = messageRouter;
        this.messageProcessingPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);
    }

    /**
     * 客户端连接建立时调用
     *
     * @param ctx 通道处理器上下文
     * @throws Exception 异常
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        String clientAddress = ctx.channel().remoteAddress().toString();
        System.out.println("Client connected: " + clientAddress);
    }

    /**
     * 客户端连接关闭时调用
     *
     * @param ctx 通道处理器上下文
     * @throws Exception 异常
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        String clientAddress = ctx.channel().remoteAddress().toString();
        System.out.println("Client disconnected: " + clientAddress);
    }

    /**
     * 接收到客户端消息时调用
     *
     * @param ctx 通道处理器上下文
     * @param message 接收到的消息
     * @throws Exception 异常
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String message) throws Exception {
        // 提交到线程池处理，避免阻塞Netty的IO线程
        messageProcessingPool.submit(() -> {
            try {
                // 解析消息
                Message parsedMessage = parseMessage(message);

                // 存储消息
                messageStore.storeMessage(parsedMessage);

                // 路由消息
                messageRouter.routeMessage(parsedMessage);

                // 回复客户端消息已接收
                ctx.writeAndFlush("Message received: " + parsedMessage.messageId());
            } catch (Exception e) {
                System.err.println("Failed to process message: " + e.getMessage());
                e.printStackTrace();

                // 回复客户端消息处理失败
                ctx.writeAndFlush("Failed to process message: " + e.getMessage());
            }
        });
    }

    /**
     * 发生异常时调用
     *
     * @param ctx 通道处理器上下文
     * @param cause 异常原因
     * @throws Exception 异常
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String clientAddress = ctx.channel().remoteAddress().toString();
        System.err.println("Exception caught from client: " + clientAddress);
        cause.printStackTrace();

        // 关闭通道
        ctx.close();
    }

    /**
     * 解析消息
     *
     * @param message 消息字符串
     * @return 解析后的消息对象
     */
    private Message parseMessage(String message) {
        // TODO: 实现消息解析逻辑
        // 暂时返回null，实际实现时需要解析消息字符串并创建Message对象
        return null;
    }

    /**
     * 关闭处理器
     */
    public void close() {
        if (messageProcessingPool != null) {
            messageProcessingPool.shutdown();
        }
    }
}
