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

package io.openmessaging.broker.message;

import io.netty.channel.Channel;
import io.openmessaging.Message;
import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.deduplication.DeduplicationService;
import io.openmessaging.broker.model.RequestType;
import io.openmessaging.broker.network.NettyServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Implementation of MessageService interface
 */
@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);

    @Autowired
    private BrokerConfig brokerConfig;

    @Autowired
    private NettyServer nettyServer;

    @Autowired
    private DeduplicationService deduplicationService;

    // Topic to subscribers mapping
    private final ConcurrentHashMap<String, Set<Channel>> topicSubscribers = new ConcurrentHashMap<>();

    // Message cache for each topic (for disconnected subscribers)
    private final ConcurrentHashMap<String, BlockingQueue<Message>> topicMessageCache = new ConcurrentHashMap<>();

    // Message storage for query and replay
    private final ConcurrentHashMap<String, Message> messageStore = new ConcurrentHashMap<>();

    // Message ID generator
    private final AtomicLong messageIdGenerator = new AtomicLong(0);

    // Statistics counters
    private final AtomicLong totalMessages = new AtomicLong(0);
    private final AtomicLong deliveredMessages = new AtomicLong(0);
    private final AtomicLong pendingMessages = new AtomicLong(0);
    private final AtomicLong totalLatency = new AtomicLong(0);
    private final AtomicLong latencyCount = new AtomicLong(0);
    private final AtomicLong totalReplays = new AtomicLong(0);
    private final AtomicLong totalRecoveries = new AtomicLong(0);

    // Last throughput calculation time
    private long lastThroughputTime = System.currentTimeMillis();
    private long lastThroughputCount = 0;

    // Thread pool for message processing
    private ExecutorService messageProcessingPool;

    @PostConstruct
    public void init() {
        // Initialize thread pool for message processing
        messageProcessingPool = Executors.newFixedThreadPool(
                brokerConfig.getCorePoolSize(),
                new ThreadFactory() {
                    private final AtomicLong threadId = new AtomicLong(0);
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread thread = new Thread(r, "message-processing-" + threadId.incrementAndGet());
                        thread.setDaemon(true);
                        return thread;
                    }
                }
        );
        logger.info("MessageService initialized with thread pool size: {}", brokerConfig.getCorePoolSize());
    }

    @PreDestroy
    public void destroy() {
        if (messageProcessingPool != null) {
            messageProcessingPool.shutdown();
            try {
                if (!messageProcessingPool.awaitTermination(10, TimeUnit.SECONDS)) {
                    messageProcessingPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                messageProcessingPool.shutdownNow();
            }
        }
        logger.info("MessageService destroyed");
    }

    @Override
    public String sendMessage(Message message) {
        long startTime = System.currentTimeMillis();
        String messageId = generateMessageId();
        message.headers().put("MESSAGE_ID", messageId);
        message.headers().put("TIMESTAMP", String.valueOf(startTime));

        // Check for duplicate message
        if (deduplicationService.isDuplicate(message)) {
            logger.warn("Duplicate message rejected: {}", messageId);
            return messageId; // Return message ID but don't process duplicate
        }

        // Store message for query and replay
        messageStore.put(messageId, message);
        totalMessages.incrementAndGet();

        // Record message in deduplication store
        deduplicationService.recordMessage(message);

        // Process message asynchronously
        messageProcessingPool.submit(() -> {
            try {
                processMessage(message);
            } catch (Exception e) {
                logger.error("Failed to process message: {}", messageId, e);
            } finally {
                // Update latency statistics
                long latency = System.currentTimeMillis() - startTime;
                totalLatency.addAndGet(latency);
                latencyCount.incrementAndGet();
            }
        });

        return messageId;
    }

    private void processMessage(Message message) {
        String topic = message.headers().get("TOPIC");
        if (topic == null || topic.isEmpty()) {
            logger.warn("Message without topic: {}", message.headers().get("MESSAGE_ID"));
            return;
        }

        // Get subscribers for this topic
        Set<Channel> subscribers = topicSubscribers.get(topic);

        if (subscribers != null && !subscribers.isEmpty()) {
            // Deliver message to online subscribers
            int deliveredCount = 0;
            for (Channel channel : subscribers) {
                if (channel.isActive()) {
                    channel.writeAndFlush(message);
                    deliveredCount++;
                    deliveredMessages.incrementAndGet();
                }
            }

            // Cache message if there are offline subscribers
            if (deliveredCount < subscribers.size()) {
                cacheMessage(topic, message);
                pendingMessages.incrementAndGet();
            }
        } else {
            // No subscribers, cache the message
            cacheMessage(topic, message);
            pendingMessages.incrementAndGet();
        }

        logger.debug("Message processed: {} for topic: {} (delivered: {}, cached: {})",
                message.headers().get("MESSAGE_ID"), topic,
                subscribers != null ? subscribers.size() : 0,
                (subscribers == null || subscribers.isEmpty()) ? 1 : 0);
    }

    private void cacheMessage(String topic, Message message) {
        BlockingQueue<Message> cache = topicMessageCache.computeIfAbsent(topic, 
                k -> new LinkedBlockingQueue<>(brokerConfig.getMessageCacheSize()));
        
        if (cache.size() >= brokerConfig.getMessageCacheSize()) {
            // Remove oldest message if cache is full
            try {
                cache.take();
                pendingMessages.decrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        cache.offer(message);
        logger.debug("Message cached: {} for topic: {} (cache size: {})",
                message.headers().get("MESSAGE_ID"), topic, cache.size());
    }

    @Override
    public void subscribe(String topic, Channel channel) {
        topicSubscribers.computeIfAbsent(topic, k -> new ConcurrentHashSet<>()).add(channel);
        logger.info("Subscribed: {} to topic: {}", channel.remoteAddress(), topic);

        // Deliver cached messages to new subscriber
        deliverCachedMessages(topic, channel);
    }

    @Override
    public void unsubscribe(String topic, Channel channel) {
        Set<Channel> subscribers = topicSubscribers.get(topic);
        if (subscribers != null) {
            subscribers.remove(channel);
            if (subscribers.isEmpty()) {
                topicSubscribers.remove(topic);
            }
            logger.info("Unsubscribed: {} from topic: {}", channel.remoteAddress(), topic);
        }
    }

    @Override
    public Message pullMessage(String topic) {
        BlockingQueue<Message> cache = topicMessageCache.get(topic);
        if (cache != null && !cache.isEmpty()) {
            Message message = cache.poll();
            if (message != null) {
                pendingMessages.decrementAndGet();
                deliveredMessages.incrementAndGet();
                logger.debug("Message pulled: {} for topic: {}", 
                        message.headers().get("MESSAGE_ID"), topic);
            }
            return message;
        }
        return null;
    }

    @Override
    public void ackMessage(String messageId) {
        // Remove message from store after acknowledgment
        Message removed = messageStore.remove(messageId);
        if (removed != null) {
            // Remove from deduplication store as well
            deduplicationService.removeMessage(messageId);
            logger.debug("Message acknowledged and removed: {}", messageId);
        } else {
            logger.warn("Message not found for acknowledgment: {}", messageId);
        }
    }

    @Override
    public Message queryMessage(String messageId) {
        return messageStore.get(messageId);
    }

    @Override
    public void broadcastMessage(Message message) {
        // Broadcast to all topics
        for (String topic : topicSubscribers.keySet()) {
            message.headers().put("TOPIC", topic);
            processMessage(message);
        }
        logger.info("Message broadcast: {}", message.headers().get("MESSAGE_ID"));
    }

    @Override
    public void recoverMessages(String topic) {
        BlockingQueue<Message> cache = topicMessageCache.get(topic);
        if (cache != null && !cache.isEmpty()) {
            Set<Channel> subscribers = topicSubscribers.get(topic);
            if (subscribers != null && !subscribers.isEmpty()) {
                List<Message> messagesToRecover = new ArrayList<>(cache);
                for (Message message : messagesToRecover) {
                    for (Channel channel : subscribers) {
                        if (channel.isActive()) {
                            channel.writeAndFlush(message);
                            deliveredMessages.incrementAndGet();
                        }
                    }
                    cache.remove(message);
                    pendingMessages.decrementAndGet();
                }
                totalRecoveries.incrementAndGet();
                logger.info("Recovered {} messages for topic: {}", messagesToRecover.size(), topic);
            }
        }
    }

    @Override
    public BrokerStats getStats() {
        BrokerStats stats = new BrokerStats();
        stats.setTotalMessages(totalMessages.get());
        stats.setCachedMessages(pendingMessages.get());
        stats.setDeliveredMessages(deliveredMessages.get());
        stats.setPendingMessages(pendingMessages.get());
        stats.setActiveConnections(nettyServer.getActiveConnections());
        stats.setTopicsCount(topicSubscribers.size());
        stats.setTotalReplays(totalReplays.get());
        stats.setTotalRecoveries(totalRecoveries.get());

        // Calculate average latency
        long count = latencyCount.get();
        if (count > 0) {
            stats.setAvgLatency((double) totalLatency.get() / count);
        } else {
            stats.setAvgLatency(0.0);
        }

        // Calculate throughput (messages per second)
        long currentTime = System.currentTimeMillis();
        long currentCount = totalMessages.get();
        if (currentTime > lastThroughputTime) {
            long elapsedSeconds = (currentTime - lastThroughputTime) / 1000;
            if (elapsedSeconds > 0) {
                stats.setThroughput((currentCount - lastThroughputCount) / elapsedSeconds);
            } else {
                stats.setThroughput(0);
            }
            lastThroughputTime = currentTime;
            lastThroughputCount = currentCount;
        } else {
            stats.setThroughput(0);
        }

        // Calculate memory usage
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        stats.setMemoryUsage((double) usedMemory / runtime.maxMemory() * 100);

        // Calculate CPU usage
        stats.setCpuUsage(Thread.activeCount() * 100.0 / (brokerConfig.getCorePoolSize() + 2));

        return stats;
    }

    @Override
    public ClusterTopology getTopology() {
        ClusterTopology topology = new ClusterTopology();
        topology.setCurrentNodeId(brokerConfig.getNodeId());

        // In a real cluster, this would get information from ZooKeeper or other cluster management
        List<NodeInfo> nodes = new ArrayList<>();
        NodeInfo currentNode = new NodeInfo();
        currentNode.setNodeId(brokerConfig.getNodeId());
        currentNode.setHost(brokerConfig.getHost());
        currentNode.setPort(brokerConfig.getPort());
        currentNode.setStatus("ACTIVE");
        currentNode.setLastHeartbeat(System.currentTimeMillis());
        currentNode.setActiveConnections(nettyServer.getActiveConnections());
        currentNode.setMessageCount(totalMessages.get());
        nodes.add(currentNode);

        topology.setNodes(nodes);

        // Build topic routes
        Map<String, List<String>> topicRoutes = new HashMap<>();
        for (String topic : topicSubscribers.keySet()) {
            topicRoutes.put(topic, Collections.singletonList(brokerConfig.getNodeId()));
        }
        topology.setTopicRoutes(topicRoutes);

        return topology;
    }

    @Override
    public List<Message> getCachedMessages(String topic, int limit) {
        BlockingQueue<Message> cache = topicMessageCache.get(topic);
        if (cache != null && !cache.isEmpty()) {
            List<Message> messages = new ArrayList<>();
            Iterator<Message> iterator = cache.iterator();
            int count = 0;
            while (iterator.hasNext() && count < limit) {
                messages.add(iterator.next());
                count++;
            }
            return messages;
        }
        return Collections.emptyList();
    }

    @Override
    public void replayMessage(String messageId) {
        Message message = messageStore.get(messageId);
        if (message != null) {
            processMessage(message);
            totalReplays.incrementAndGet();
            logger.info("Message replayed: {}", messageId);
        } else {
            logger.warn("Message not found for replay: {}", messageId);
        }
    }

    private String generateMessageId() {
        return brokerConfig.getNodeId() + ":" + messageIdGenerator.incrementAndGet();
    }

    private void deliverCachedMessages(String topic, Channel channel) {
        BlockingQueue<Message> cache = topicMessageCache.get(topic);
        if (cache != null && !cache.isEmpty()) {
            List<Message> messagesToDeliver = new ArrayList<>(cache);
            for (Message message : messagesToDeliver) {
                if (channel.isActive()) {
                    channel.writeAndFlush(message);
                    deliveredMessages.incrementAndGet();
                    cache.remove(message);
                    pendingMessages.decrementAndGet();
                }
            }
            logger.info("Delivered {} cached messages to: {} for topic: {}",
                    messagesToDeliver.size(), channel.remoteAddress(), topic);
        }
    }

    /**
     * ConcurrentHashSet implementation using ConcurrentHashMap
     */
    private static class ConcurrentHashSet<E> implements Set<E> {
        private final ConcurrentHashMap<E, Boolean> map = new ConcurrentHashMap<>();

        @Override
        public int size() { return map.size(); }

        @Override
        public boolean isEmpty() { return map.isEmpty(); }

        @Override
        public boolean contains(Object o) { return map.containsKey(o); }

        @Override
        public Iterator<E> iterator() { return map.keySet().iterator(); }

        @Override
        public Object[] toArray() { return map.keySet().toArray(); }

        @Override
        public <T> T[] toArray(T[] a) { return map.keySet().toArray(a); }

        @Override
        public boolean add(E e) { return map.put(e, Boolean.TRUE) == null; }

        @Override
        public boolean remove(Object o) { return map.remove(o) != null; }

        @Override
        public boolean containsAll(Collection<?> c) { return map.keySet().containsAll(c); }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                if (add(e)) modified = true;
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return map.keySet().retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                if (remove(o)) modified = true;
            }
            return modified;
        }

        @Override
        public void clear() { map.clear(); }
    }
}