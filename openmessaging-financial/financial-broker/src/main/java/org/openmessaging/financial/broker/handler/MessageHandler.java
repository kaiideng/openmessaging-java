package org.openmessaging.financial.broker.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.openmessaging.financial.broker.service.MessageProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Netty消息处理器
 * 实现基于Netty的高性能消息处理
 */
@Component
public class MessageHandler extends ChannelInboundHandlerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(MessageHandler.class);

    // 使用线程池处理消息，提高并发能力
    private static final ExecutorService messageExecutor = Executors.newFixedThreadPool(100);

    @Resource
    private MessageProcessingService messageProcessingService;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf byteBuf = (ByteBuf) msg;
        try {
            // 读取消息内容
            byte[] messageBytes = new byte[byteBuf.readableBytes()];
            byteBuf.readBytes(messageBytes);

            // 提交到线程池处理
            messageExecutor.submit(() -> {
                try {
                    boolean success = messageProcessingService.processMessage(messageBytes);
                    if (!success) {
                        logger.warn("Message processing failed");
                    }
                } catch (Exception e) {
                    logger.error("Error processing message", e);
                }
            });
        } finally {
            byteBuf.release();
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        logger.error("Channel exception", cause);
        ctx.close();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        logger.info("New channel connected: {}", ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        logger.info("Channel disconnected: {}", ctx.channel().remoteAddress());
    }
}