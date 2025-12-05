package io.openmessaging.hub.message.service.impl;

import io.openmessaging.Message;
import io.openmessaging.MessageFactory;
import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.OMS;
import io.openmessaging.Producer;
import io.openmessaging.PullConsumer;
import io.openmessaging.hub.core.model.SecureMessage;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.message.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/**
 * 消息服务实现类
 * 实现MessageService接口，使用OpenMessaging API
 */
@Service
public class MessageServiceImpl implements MessageService {
    
    private final Producer producer;
    private final PullConsumer consumer;
    private final MessageFactory messageFactory;
    
    public MessageServiceImpl() {
        // 初始化OpenMessaging
        Properties properties = new Properties();
        properties.put(OMS.REGION, "default");
        
        MessagingAccessPoint messagingAccessPoint = OMS.getMessagingAccessPoint("oms:rocketmq://localhost:9876/default:default", properties);
        producer = messagingAccessPoint.createProducer();
        consumer = messagingAccessPoint.createPullConsumer(OMS.newResource("*"));
        messageFactory = messagingAccessPoint.getMessageFactory();
        
        producer.start();
        consumer.start();
    }
    
    @Override
    public String sendMessage(String message, String destination, SecurityLevel securityLevel,
                             String userId, String username, String departmentId, String departmentName, String clientIp) {
        // 创建消息
        Message omsMessage = messageFactory.createBytesMessage(destination, message.getBytes());
        
        // 设置消息属性
        String messageId = UUID.randomUUID().toString();
        omsMessage.putHeaders("MESSAGE_ID", messageId);
        omsMessage.putHeaders("SECURITY_LEVEL", securityLevel.name());
        omsMessage.putHeaders("USER_ID", userId);
        omsMessage.putHeaders("USERNAME", username);
        omsMessage.putHeaders("DEPARTMENT_ID", departmentId);
        omsMessage.putHeaders("DEPARTMENT_NAME", departmentName);
        omsMessage.putHeaders("CLIENT_IP", clientIp);
        omsMessage.putHeaders("TIMESTAMP", System.currentTimeMillis());
        
        // 发送消息
        producer.send(omsMessage);
        
        return messageId;
    }
    
    @Override
    public List<SecureMessage> receiveMessage(String destination, String userId, String username,
                                             String departmentId, String departmentName, String clientIp) {
        List<SecureMessage> messages = new ArrayList<>();
        
        // 拉取消息
        List<Message> omsMessages = consumer.poll();
        for (Message omsMessage : omsMessages) {
            SecureMessage secureMessage = convertToSecureMessage(omsMessage);
            messages.add(secureMessage);
        }
        
        return messages;
    }
    
    @Override
    public SecureMessage getMessageById(String messageId) {
        // 这里需要根据消息ID查询消息，实际实现需要根据存储方式调整
        return null;
    }
    
    @Override
    public List<SecureMessage> queryMessages(String destination, SecurityLevel securityLevel,
                                            String userId, String departmentId, long startDate, long endDate,
                                            int page, int pageSize) {
        // 这里需要根据条件查询消息，实际实现需要根据存储方式调整
        return new ArrayList<>();
    }
    
    /**
     * 将OpenMessaging Message转换为SecureMessage
     * @param omsMessage OpenMessaging Message
     * @return SecureMessage
     */
    private SecureMessage convertToSecureMessage(Message omsMessage) {
        SecureMessage secureMessage = new SecureMessage();
        secureMessage.setMessageId(omsMessage.headers().getString("MESSAGE_ID"));
        secureMessage.setContent(new String(omsMessage.body()));
        secureMessage.setDestination(omsMessage.headers().getString(MessageHeaders.TOPIC));
        secureMessage.setSecurityLevel(SecurityLevel.valueOf(omsMessage.headers().getString("SECURITY_LEVEL")));
        secureMessage.setUserId(omsMessage.headers().getString("USER_ID"));
        secureMessage.setUsername(omsMessage.headers().getString("USERNAME"));
        secureMessage.setDepartmentId(omsMessage.headers().getString("DEPARTMENT_ID"));
        secureMessage.setDepartmentName(omsMessage.headers().getString("DEPARTMENT_NAME"));
        secureMessage.setClientIp(omsMessage.headers().getString("CLIENT_IP"));
        secureMessage.setTimestamp(omsMessage.headers().getLong("TIMESTAMP"));
        
        return secureMessage;
    }
}