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

import io.openmessaging.interceptor.ConsumerInterceptor;
import io.openmessaging.message.Message;
import io.openmessaging.crossborder.compliance.ComplianceChecker;
import io.openmessaging.crossborder.compliance.ComplianceResult;
import io.openmessaging.crossborder.transcoding.MessageTranscoder;
import io.openmessaging.crossborder.timesync.TimeSynchronizer;

/**
 * 供应链消息拦截器，用于在消息消费前进行合规性检查、转码和时序同步等操作。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class SupplyChainMessageInterceptor implements ConsumerInterceptor {

    private ComplianceChecker complianceChecker;
    private MessageTranscoder messageTranscoder;
    private TimeSynchronizer timeSynchronizer;

    /**
     * 构造供应链消息拦截器。
     *
     * @param complianceChecker 合规校验器
     * @param messageTranscoder 消息转码器
     * @param timeSynchronizer 时序同步器
     */
    public SupplyChainMessageInterceptor(ComplianceChecker complianceChecker, 
                                           MessageTranscoder messageTranscoder, 
                                           TimeSynchronizer timeSynchronizer) {
        this.complianceChecker = complianceChecker;
        this.messageTranscoder = messageTranscoder;
        this.timeSynchronizer = timeSynchronizer;
    }

    /**
     * 在消息消费前调用，进行合规性检查、转码和时序同步等操作。
     *
     * @param message 要消费的消息
     * @param attributes 传递给拦截线程的可扩展属性
     */
    @Override
    public void preReceive(Message message, Context attributes) {
        // 1. 进行合规性检查
        ComplianceResult complianceResult = complianceChecker.checkCompliance(message);
        attributes.put("compliance_result", complianceResult);

        // 如果合规性检查失败，可以在这里处理，例如拒绝消费消息
        if (!complianceResult.isCompliant()) {
            // 这里可以添加处理逻辑，例如记录日志、发送告警等
            System.err.println("Message compliance check failed: " + complianceResult.getViolations());
            // 可以设置一个属性来指示消息消费失败
            attributes.put("consume_failed", "true");
            return;
        }

        // 2. 进行消息转码（根据目标语言进行转码）
        String targetLanguage = attributes.getString("target_language", "en");
        try {
            Message transcodedMessage = messageTranscoder.transcodeMessage(message, targetLanguage);
            // 替换原始消息为转码后的消息
            attributes.put("transcoded_message", transcodedMessage);
        } catch (Exception e) {
            // 如果转码失败，可以在这里处理，例如记录日志、使用原始消息等
            System.err.println("Message transcoding failed: " + e.getMessage());
            // 可以选择使用原始消息继续消费
            attributes.put("transcoded_message", message);
        }

        // 3. 进行跨时区时序同步（根据目标时区进行同步）
        String targetTimeZone = attributes.getString("target_timezone", "UTC");
        try {
            Message synchronizedMessage = timeSynchronizer.synchronizeTime(
                    (Message) attributes.get("transcoded_message"), targetTimeZone);
            // 替换转码后的消息为时间同步后的消息
            attributes.put("synchronized_message", synchronizedMessage);
        } catch (Exception e) {
            // 如果时序同步失败，可以在这里处理，例如记录日志、使用转码后的消息等
            System.err.println("Time synchronization failed: " + e.getMessage());
            // 可以选择使用转码后的消息继续消费
            attributes.put("synchronized_message", attributes.get("transcoded_message"));
        }

        // 设置消息消费成功的属性
        attributes.put("consume_failed", "false");
    }

    /**
     * 在消息消费后调用，进行一些后续处理操作。
     *
     * @param message 消费的消息
     * @param attributes 传递给拦截线程的可扩展属性
     */
    @Override
    public void postReceive(Message message, Context attributes) {
        // 这里可以添加一些后续处理操作，例如记录消息消费时间、统计消息消费数量等
        boolean consumeFailed = "true".equals(attributes.getString("consume_failed", "false"));
        if (consumeFailed) {
            // 记录失败的消息消费
            System.err.println("Message consumption failed: " + message.header().getMessageId());
        } else {
            // 记录成功的消息消费
            System.out.println("Message consumption succeeded: " + message.header().getMessageId());
        }
    }
}
