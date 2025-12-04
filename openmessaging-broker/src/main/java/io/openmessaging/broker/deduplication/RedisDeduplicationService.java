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

package io.openmessaging.broker.deduplication;

import io.openmessaging.Message;
import io.openmessaging.broker.config.BrokerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Redis-based implementation of DeduplicationService
 */
@Service
public class RedisDeduplicationService implements DeduplicationService {

    private static final Logger logger = LoggerFactory.getLogger(RedisDeduplicationService.class);

    private static final String REDIS_KEY_PREFIX = "msg:dedup:";
    private static final String STATS_KEY_PREFIX = "msg:stats:dedup:";

    @Autowired
    private BrokerConfig brokerConfig;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private ValueOperations<String, String> valueOps;

    // Local statistics counters
    private final AtomicLong totalChecks = new AtomicLong(0);
    private final AtomicLong duplicateCount = new AtomicLong(0);
    private final AtomicLong cleanUpCount = new AtomicLong(0);

    // Scheduled executor for periodic clean up
    private ScheduledExecutorService cleanUpExecutor;

    @PostConstruct
    public void init() {
        this.valueOps = redisTemplate.opsForValue();

        // Start periodic clean up task
        if (brokerConfig.isDeduplicationEnabled()) {
            cleanUpExecutor = Executors.newSingleThreadScheduledExecutor(
                    new ThreadFactory() {
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread thread = new Thread(r, "dedup-cleanup-thread");
                            thread.setDaemon(true);
                            return thread;
                        }
                    }
            );

            cleanUpExecutor.scheduleAtFixedRate(
                    this::cleanUpExpired,
                    brokerConfig.getDeduplicationCleanupInterval(),
                    brokerConfig.getDeduplicationCleanupInterval(),
                    TimeUnit.MILLISECONDS
            );

            logger.info("RedisDeduplicationService initialized with TTL: {}ms, cleanup interval: {}ms",
                    brokerConfig.getDeduplicationTtl(),
                    brokerConfig.getDeduplicationCleanupInterval());
        } else {
            logger.info("RedisDeduplicationService is disabled");
        }
    }

    @PreDestroy
    public void destroy() {
        if (cleanUpExecutor != null) {
            cleanUpExecutor.shutdown();
            try {
                if (!cleanUpExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                    cleanUpExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                cleanUpExecutor.shutdownNow();
            }
        }
        logger.info("RedisDeduplicationService destroyed");
    }

    @Override
    public boolean isDuplicate(Message message) {
        if (!brokerConfig.isDeduplicationEnabled()) {
            return false;
        }

        totalChecks.incrementAndGet();
        String messageId = message.headers().get("MESSAGE_ID");
        if (messageId == null) {
            logger.warn("Message without ID cannot be checked for duplication");
            return false;
        }

        String redisKey = REDIS_KEY_PREFIX + messageId;
        Boolean exists = valueOps.setIfAbsent(redisKey, "1", 
                brokerConfig.getDeduplicationTtl(), TimeUnit.MILLISECONDS);

        boolean isDuplicate = (exists != null && !exists);
        if (isDuplicate) {
            duplicateCount.incrementAndGet();
            logger.debug("Duplicate message detected: {}", messageId);
        }

        return isDuplicate;
    }

    @Override
    public void recordMessage(Message message) {
        if (!brokerConfig.isDeduplicationEnabled()) {
            return;
        }

        String messageId = message.headers().get("MESSAGE_ID");
        if (messageId == null) {
            logger.warn("Message without ID cannot be recorded");
            return;
        }

        String redisKey = REDIS_KEY_PREFIX + messageId;
        valueOps.set(redisKey, "1", 
                brokerConfig.getDeduplicationTtl(), TimeUnit.MILLISECONDS);

        logger.debug("Message recorded for deduplication: {}", messageId);
    }

    @Override
    public void removeMessage(String messageId) {
        if (!brokerConfig.isDeduplicationEnabled()) {
            return;
        }

        String redisKey = REDIS_KEY_PREFIX + messageId;
        Boolean deleted = redisTemplate.delete(redisKey);
        if (deleted != null && deleted) {
            logger.debug("Message removed from deduplication store: {}", messageId);
        }
    }

    @Override
    public void cleanUpExpired() {
        if (!brokerConfig.isDeduplicationEnabled()) {
            return;
        }

        try {
            // In Redis, keys are automatically expired, so we just need to update statistics
            // This method can be extended to collect and report statistics
            long currentStored = estimateStoredMessages();
            cleanUpCount.incrementAndGet();

            logger.debug("Deduplication clean up completed. Stored messages: {}", currentStored);
        } catch (Exception e) {
            logger.error("Failed to perform deduplication clean up", e);
        }
    }

    @Override
    public DeduplicationStats getStats() {
        DeduplicationStats stats = new DeduplicationStats();
        stats.setTotalChecks(totalChecks.get());
        stats.setDuplicateCount(duplicateCount.get());
        stats.setStoredMessages(estimateStoredMessages());
        stats.setCleanUpCount(cleanUpCount.get());

        // Calculate hit rate (percentage of checks that found duplicates)
        long checks = totalChecks.get();
        if (checks > 0) {
            stats.setHitRate((double) duplicateCount.get() / checks * 100);
        } else {
            stats.setHitRate(0.0);
        }

        return stats;
    }

    /**
     * Estimate the number of stored messages in Redis
     * @return estimated count of stored messages
     */
    private long estimateStoredMessages() {
        try {
            // This is an approximation using SCAN command
            // For better performance, consider maintaining a counter
            return redisTemplate.execute((connection) -> {
                long count = 0;
                byte[] prefix = (REDIS_KEY_PREFIX + "*").getBytes();
                try (var cursor = connection.scan(org.springframework.data.redis.connection.ScanOptions.scanOptions()
                        .match(new String(prefix))
                        .count(1000)
                        .build())) {
                    while (cursor.hasNext()) {
                        cursor.next();
                        count++;
                    }
                }
                return count;
            });
        } catch (Exception e) {
            logger.error("Failed to estimate stored messages", e);
            return 0;
        }
    }
}