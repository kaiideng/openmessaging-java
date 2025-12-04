package com.finance.messaging.core.constant;

/**
 * 消息状态枚举
 */
public enum MessageStatus {
    
    // 待处理
    PENDING("PENDING"),
    
    // 处理中
    PROCESSING("PROCESSING"),
    
    // 处理成功
    SUCCESS("SUCCESS"),
    
    // 处理失败
    FAILED("FAILED"),
    
    // 已回滚
    ROLLBACKED("ROLLBACKED"),
    
    // 已超时
    TIMEOUT("TIMEOUT");
    
    private final String value;
    
    MessageStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static MessageStatus fromValue(String value) {
        for (MessageStatus status : MessageStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid message status: " + value);
    }
}