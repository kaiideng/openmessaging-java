package io.openmessaging.hub.encryption;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.openmessaging.Message;
import io.openmessaging.Producer;
import io.openmessaging.message.MessageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Secure Connection Handler for processing messages from cross-border logistics terminals.
 * Handles connection management, message decryption, and routing to OpenMessaging producer.
 */
@Component
public class SecureConnectionHandler extends SimpleChannelInboundHandler<String> {
    private static final Logger logger = LoggerFactory.getLogger(SecureConnectionHandler.class);

    private static final Map<String, ChannelHandlerContext> activeConnections = new ConcurrentHashMap<>();

    @Autowired
    private MessageEncryptionService encryptionService;

    @Autowired
    private MessageFactory messageFactory;

    @Autowired
    private Producer producer;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        String clientId = ctx.channel().remoteAddress().toString();
        activeConnections.put(clientId, ctx);
        logger.info("New secure connection established: {}", clientId);
        logger.info("Total active connections: {}", activeConnections.size());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        String clientId = ctx.channel().remoteAddress().toString();
        activeConnections.remove(clientId);
        logger.info("Secure connection closed: {}", clientId);
        logger.info("Total active connections: {}", activeConnections.size());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String encryptedMessage) throws Exception {
        try {
            // Decrypt the message
            String decryptedMessage = encryptionService.decrypt(encryptedMessage);
            logger.debug("Received and decrypted message from {}: {}", 
                ctx.channel().remoteAddress(), decryptedMessage);

            // Create OpenMessaging message
            Message message = messageFactory.createMessage("supply_chain_topic", decryptedMessage.getBytes());

            // Set message properties
            message.properties().put("clientId", ctx.channel().remoteAddress().toString());
            message.properties().put("messageType", "logistics_data");

            // Send message to OpenMessaging
            producer.sendOneway(message);
            logger.debug("Message sent to OpenMessaging successfully");
        } catch (Exception e) {
            logger.error("Error processing message from {}", ctx.channel().remoteAddress(), e);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        logger.error("Exception in secure connection handler: {}", cause.getMessage());
        ctx.close();
    }

    /**
     * Sends a message to a specific client.
     * @param clientId the client identifier
     * @param message the message to send
     */
    public void sendMessageToClient(String clientId, String message) {
        ChannelHandlerContext ctx = activeConnections.get(clientId);
        if (ctx != null && ctx.channel().isActive()) {
            try {
                String encryptedMessage = encryptionService.encrypt(message);
                ctx.writeAndFlush(encryptedMessage);
                logger.debug("Message sent to client {}: {}", clientId, message);
            } catch (Exception e) {
                logger.error("Error sending message to client {}", clientId, e);
            }
        } else {
            logger.warn("Client {} is not connected or channel is inactive", clientId);
        }
    }

    /**
     * Gets the number of active connections.
     * @return the number of active connections
     */
    public int getActiveConnectionsCount() {
        return activeConnections.size();
    }
}