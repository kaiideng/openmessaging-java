package io.openmessaging.hub.encryption;

import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.OMS;
import io.openmessaging.Producer;
import io.openmessaging.message.MessageFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for the encryption module.
 * Initializes OpenMessaging components and secure connection server.
 */
@Configuration
public class EncryptionModuleConfig {

    @Value("${oms.messaging.access.point:oms:rocketmq://localhost:9876/default}")
    private String messagingAccessPoint;

    @Value("${oms.producer.id:supply_chain_producer}")
    private String producerId;

    @Bean
    public MessagingAccessPoint messagingAccessPoint() {
        return OMS.getMessagingAccessPoint(messagingAccessPoint);
    }

    @Bean
    public Producer producer(MessagingAccessPoint messagingAccessPoint) {
        return messagingAccessPoint.createProducer();
    }

    @Bean
    public MessageFactory messageFactory(MessagingAccessPoint messagingAccessPoint) {
        return messagingAccessPoint;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public SecureConnectionServer secureConnectionServer() {
        return new SecureConnectionServer();
    }

    @Bean
    public SecureConnectionHandler secureConnectionHandler() {
        return new SecureConnectionHandler();
    }

    @Bean
    public MessageEncryptionService messageEncryptionService() {
        return new MessageEncryptionService();
    }
}