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

package io.openmessaging.broker.service;

import io.openmessaging.broker.model.MessageStoreEntry;
import io.openmessaging.broker.model.ConsumerOffset;
import io.openmessaging.broker.model.MessageResendProgress;
import io.openmessaging.message.Message;
import io.openmessaging.consumer.MessageReceipt;

import java.util.List;
import java.util.Map;

/**
 * Message service interface, responsible for message storage, resend and forwarding
 */
public interface MessageService {

    /**
     * Start message service
     */
    void start();

    /**
     * Stop message service
     */
    void stop();

    /**
     * Store message
     * @param message message object
     * @return stored message entry
     */
    MessageStoreEntry storeMessage(Message message);

    /**
     * Get messages by topic and offset
     * @param topic topic
     * @param offset offset
     * @param maxSize maximum number of messages
     * @return message list
     */
    List<MessageStoreEntry> getMessagesByTopic(String topic, long offset, int maxSize);

    /**
     * Acknowledge message consumption
     * @param consumerId consumer ID
     * @param topic topic
     * @param receipt message receipt
     */
    void acknowledgeMessage(String consumerId, String topic, MessageReceipt receipt);

    /**
     * Get consumer offset
     * @param consumerId consumer ID
     * @param topic topic
     * @return consumer offset
     */
    ConsumerOffset getConsumerOffset(String consumerId, String topic);

    /**
     * Subscribe to topic
     * @param consumerId consumer ID
     * @param topic topic
     */
    void subscribeTopic(String consumerId, String topic);

    /**
     * Unsubscribe from topic
     * @param consumerId consumer ID
     * @param topic topic
     */
    void unsubscribeTopic(String consumerId, String topic);

    /**
     * Get all topics
     * @return topic list
     */
    List<String> getAllTopics();

    /**
     * Get message resend progress for topic
     * @param topic topic
     * @return resend progress list
     */
    List<MessageResendProgress> getMessageResendProgress(String topic);

    /**
     * Resend messages manually
     * @param consumerId consumer ID
     * @param topic topic
     * @param startOffset start offset
     * @param endOffset end offset
     * @return resend result
     */
    boolean resendMessagesManually(String consumerId, String topic, long startOffset, long endOffset);

    /**
     * Get messages during consumer disconnection
     * @param consumerId consumer ID
     * @param topic topic
     * @param startTime start time
     * @param endTime end time
     * @return message list
     */
    List<MessageStoreEntry> getDisconnectedMessages(String consumerId, String topic, long startTime, long endTime);

    /**
     * Get message statistics
     * @return statistics
     */
    Map<String, Object> getMessageStatistics();
}
