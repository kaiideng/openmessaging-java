package io.openmessaging.industrial.protocol;

import io.openmessaging.message.Message;

/**
 * 工业协议与OpenMessaging协议的双向转换器接口
 */
public interface ProtocolConverter {

    /**
     * 将工业协议消息转换为OpenMessaging消息
     * 
     * @param industrialMessage 工业协议消息
     * @param <T> 工业协议消息类型
     * @return OpenMessaging消息
     */
    <T> Message toOpenMessagingMessage(T industrialMessage);

    /**
     * 将OpenMessaging消息转换为工业协议消息
     * 
     * @param openMessagingMessage OpenMessaging消息
     * @param targetType 目标工业协议消息类型
     * @param <T> 目标工业协议消息类型
     * @return 工业协议消息
     */
    <T> T toIndustrialMessage(Message openMessagingMessage, Class<T> targetType);

    /**
     * 支持的工业协议类型
     * 
     * @return 协议类型数组
     */
    ProtocolType[] supportedProtocolTypes();

    /**
     * 协议类型枚举
     */
    enum ProtocolType {
        OPC_UA,
        MQTT_SPARKPLUG
    }
}