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
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.openmessaging.industrial.scheduler;

import io.openmessaging.message.Message;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

/**
 * 消息时序调度器，用于实现工业场景下设备消息按生产流程的时序调度
 */
public class MessageScheduler {

    private final Producer producer;
    private final ScheduledExecutorService scheduler;
    private final AtomicLong scheduledMessageCount = new AtomicLong(0);
    private final AtomicLong deliveredMessageCount = new AtomicLong(0);
    private final AtomicLong schedulingDelay = new AtomicLong(0);

    public MessageScheduler(Producer producer, int threadPoolSize) {
        this.producer = producer;
        this.scheduler = new ScheduledThreadPoolExecutor(
            threadPoolSize,
            new ThreadFactoryBuilder().setNameFormat("message-scheduler-%d").build()
        );
    }

    /**
     * 调度消息在指定时间发送
     *
     * @param message     要调度的消息
     * @param targetTime  目标发送时间（毫秒时间戳）
     * @param callback    发送完成后的回调函数
     */
    public void scheduleMessage(Message message, long targetTime, Consumer<SendResult> callback) {
        long currentTime = System.currentTimeMillis();
        long delay = targetTime - currentTime;

        if (delay <= 0) {
            // 如果目标时间已过，立即发送
            sendMessage(message, callback);
        } else {
            // 调度消息在指定时间发送
            scheduledMessageCount.incrementAndGet();
            scheduler.schedule(() -> {
                long actualDelay = System.currentTimeMillis() - targetTime;
                schedulingDelay.addAndGet(actualDelay);
                sendMessage(message, callback);
            }, delay, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 发送消息
     *
     * @param message  要发送的消息
     * @param callback 发送完成后的回调函数
     */
    private void sendMessage(Message message, Consumer<SendResult> callback) {
        try {
            SendResult sendResult = producer.send(message);
            deliveredMessageCount.incrementAndGet();
            if (callback != null) {
                callback.accept(sendResult);
            }
        } catch (Exception e) {
            // 处理发送异常
            if (callback != null) {
                // 可以考虑将异常封装到SendResult中，或者使用其他方式通知回调
                callback.accept(null);
            }
        }
    }

    /**
     * 调度消息按生产流程顺序发送
     *
     * @param workflowId 生产流程ID
     * @param message    要调度的消息
     * @param step       流程步骤
     * @param callback   发送完成后的回调函数
     */
    public void scheduleWorkflowMessage(String workflowId, Message message, int step, Consumer<SendResult> callback) {
        // 这里可以实现更复杂的生产流程调度逻辑
        // 例如，根据流程ID和步骤号确定消息的发送顺序和依赖关系
        // 简单实现：立即发送
        sendMessage(message, callback);
    }

    /**
     * 获取调度统计信息
     *
     * @return 调度统计信息
     */
    public SchedulerStats getStats() {
        long totalScheduled = scheduledMessageCount.get();
        long totalDelivered = deliveredMessageCount.get();
        long avgDelay = totalDelivered > 0 ? schedulingDelay.get() / totalDelivered : 0;

        return new SchedulerStats(
            totalScheduled,
            totalDelivered,
            totalScheduled - totalDelivered,
            avgDelay
        );
    }

    /**
     * 关闭调度器
     */
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 调度统计信息类
     */
    public static class SchedulerStats {
        private final long totalScheduled;
        private final long totalDelivered;
        private final long pendingMessages;
        private final long averageDelay;

        public SchedulerStats(long totalScheduled, long totalDelivered, long pendingMessages, long averageDelay) {
            this.totalScheduled = totalScheduled;
            this.totalDelivered = totalDelivered;
            this.pendingMessages = pendingMessages;
            this.averageDelay = averageDelay;
        }

        public long getTotalScheduled() {
            return totalScheduled;
        }

        public long getTotalDelivered() {
            return totalDelivered;
        }

        public long getPendingMessages() {
            return pendingMessages;
        }

        public long getAverageDelay() {
            return averageDelay;
        }

        @Override
        public String toString() {
            return "SchedulerStats{" +
                "totalScheduled=" + totalScheduled +
                ", totalDelivered=" + totalDelivered +
                ", pendingMessages=" + pendingMessages +
                ", averageDelay=" + averageDelay + "ms" +
                '}';
        }
    }
}