package org.openmessaging.financial.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.openmessaging.financial.common.model.TransactionMessage;

import java.io.IOException;

/**
 * 消息序列化工具类
 * 实现交易消息与字节数组之间的转换
 */
public class MessageSerializer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // 注册Java 8时间模块
        objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * 将交易消息序列化为字节数组
     * @param message 交易消息
     * @return 字节数组
     * @throws IOException 序列化异常
     */
    public static byte[] serialize(TransactionMessage message) throws IOException {
        return objectMapper.writeValueAsBytes(message);
    }

    /**
     * 将字节数组反序列化为交易消息
     * @param data 字节数组
     * @return 交易消息
     * @throws IOException 反序列化异常
     */
    public static TransactionMessage deserialize(byte[] data) throws IOException {
        return objectMapper.readValue(data, TransactionMessage.class);
    }

    /**
     * 将交易消息转换为JSON字符串
     * @param message 交易消息
     * @return JSON字符串
     * @throws IOException 转换异常
     */
    public static String toJson(TransactionMessage message) throws IOException {
        return objectMapper.writeValueAsString(message);
    }

    /**
     * 将JSON字符串转换为交易消息
     * @param json JSON字符串
     * @return 交易消息
     * @throws IOException 转换异常
     */
    public static TransactionMessage fromJson(String json) throws IOException {
        return objectMapper.readValue(json, TransactionMessage.class);
    }
}