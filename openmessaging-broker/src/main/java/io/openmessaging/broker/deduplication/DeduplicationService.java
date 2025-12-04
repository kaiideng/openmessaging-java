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

/**
 * Service interface for message deduplication
 */
public interface DeduplicationService {

    /**
     * Check if a message is duplicate
     * @param message the message to check
     * @return true if the message is duplicate, false otherwise
     */
    boolean isDuplicate(Message message);

    /**
     * Record a message as processed to prevent future duplicates
     * @param message the message to record
     */
    void recordMessage(Message message);

    /**
     * Remove a message from the deduplication store (e.g., after successful processing)
     * @param messageId the message ID to remove
     */
    void removeMessage(String messageId);

    /**
     * Clean up expired messages from the deduplication store
     */
    void cleanUpExpired();

    /**
     * Get statistics about deduplication
     * @return deduplication statistics
     */
    DeduplicationStats getStats();

    /**
     * Deduplication statistics model
     */
    class DeduplicationStats {
        private long totalChecks;
        private long duplicateCount;
        private long storedMessages;
        private long cleanUpCount;
        private double hitRate;

        // Getters and Setters
        public long getTotalChecks() { return totalChecks; }
        public void setTotalChecks(long totalChecks) { this.totalChecks = totalChecks; }
        public long getDuplicateCount() { return duplicateCount; }
        public void setDuplicateCount(long duplicateCount) { this.duplicateCount = duplicateCount; }
        public long getStoredMessages() { return storedMessages; }
        public void setStoredMessages(long storedMessages) { this.storedMessages = storedMessages; }
        public long getCleanUpCount() { return cleanUpCount; }
        public void setCleanUpCount(long cleanUpCount) { this.cleanUpCount = cleanUpCount; }
        public double getHitRate() { return hitRate; }
        public void setHitRate(double hitRate) { this.hitRate = hitRate; }
    }
}