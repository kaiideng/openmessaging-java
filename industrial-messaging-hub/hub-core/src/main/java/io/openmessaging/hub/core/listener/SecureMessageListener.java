package io.openmessaging.hub.core.listener;

import io.openmessaging.hub.core.message.SecureMessage;

/**
 * 涉密消息监听器接口
 * 用于处理接收到的涉密消息
 */
public interface SecureMessageListener {
    
    /**
     * 当接收到涉密消息时调用
     * @param message 涉密消息
     */
    void onMessage(SecureMessage message);
}