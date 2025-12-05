/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.crossborder.hub;

import io.openmessaging.consumer.MessageListener;
import io.openmessaging.message.Message;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;

/**
 * 供应链消息监听器，用于处理经过拦截器处理后的消息。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class SupplyChainMessageListener implements MessageListener {

    private Producer producer;

    /**
     * 构造供应链消息监听器。
     *
     * @param producer 消息生产者，用于发送处理后的消息
     */
    public SupplyChainMessageListener(Producer producer) {
        this.producer = producer;
    }

    /**
     * 处理接收到的消息。
     *
     * @param message 接收到的消息
     * @param context 消息消费上下文
     */
    @Override
    public void onReceived(Message message, Context context) {
        try {
            // 从上下文获取经过拦截器处理后的消息
            Message processedMessage = (Message) context.get("synchronized_message");
            if (processedMessage == null) {
                // 如果没有经过处理的消息，则使用原始消息
                processedMessage = message;
            }

            // 检查消息消费是否失败
            boolean consumeFailed = "true".equals(context.getString("consume_failed", "false"));
            if (consumeFailed) {
                // 如果消息消费失败，可以在这里处理，例如将消息发送到死信队列
                sendToDeadLetterQueue(processedMessage, context);
                // 确认消息消费失败
                context.ack();
                return;
            }

            // 这里可以添加消息的业务处理逻辑
            // 例如：更新订单状态、记录物流信息、通知相关系统等
            processMessage(processedMessage, context);

            // 确认消息消费成功
            context.ack();
        } catch (Exception e) {
            // 处理消息消费过程中发生的异常
            System.err.println("Message processing failed: " + e.getMessage());
            // 将消息发送到死信队列
            sendToDeadLetterQueue(message, context);
            // 确认消息消费失败
            context.ack();
        }
    }

    /**
     * 处理消息的业务逻辑。
     *
     * @param message 要处理的消息
     * @param context 消息消费上下文
     */
    private void processMessage(Message message, Context context) {
        // 这里可以添加具体的业务处理逻辑
        // 例如：
        // 1. 解析消息内容
        // 2. 更新数据库中的订单状态
        // 3. 调用物流API更新物流信息
        // 4. 发送通知给相关方
        
        System.out.println("Processing message: " + message.header().getMessageId());
        // 示例：打印消息内容
        byte[] data = message.getData();
        if (data != null) {
            String content = new String(data);
            System.out.println("Message content: " + content);
        }
        
        // 这里可以根据实际需求添加更多的业务处理逻辑
    }

    /**
     * 将消息发送到死信队列。
     *
     * @param message 要发送到死信队列的消息
     * @param context 消息消费上下文
     */
    private void sendToDeadLetterQueue(Message message, Context context) {
        try {
            // 创建死信队列的消息
            Message deadLetterMessage = producer.createMessage("dead_letter_queue", message.getData());
            
            // 复制原始消息的属性
            deadLetterMessage.properties().putAll(message.properties());
            
            // 添加死信队列相关的属性
            deadLetterMessage.properties().put("dead_letter_reason", "Message processing failed");
            deadLetterMessage.properties().put("original_queue", message.header().getQueueName());
            deadLetterMessage.properties().put("original_message_id", message.header().getMessageId());
            
            // 发送消息到死信队列
            SendResult sendResult = producer.send(deadLetterMessage);
            System.out.println("Message sent to dead letter queue: " + sendResult.messageId());
        } catch (Exception e) {
            // 处理发送到死信队列过程中发生的异常
            System.err.println("Failed to send message to dead letter queue: " + e.getMessage());
        }
    }
}
