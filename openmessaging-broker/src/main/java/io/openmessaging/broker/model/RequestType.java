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

package io.openmessaging.broker.model;

/**
 * Enumeration of supported request types
 */
public enum RequestType {
    SEND_MESSAGE(1),
    SUBSCRIBE(2),
    UNSUBSCRIBE(3),
    PULL_MESSAGE(4),
    ACK_MESSAGE(5),
    QUERY_MESSAGE(6),
    BROADCAST_MESSAGE(7),
    RECOVER_MESSAGE(8),
    GET_STATS(9),
    GET_TOPOLOGY(10),
    GET_CACHED_MESSAGES(11),
    REPLAY_MESSAGE(12);

    private final int value;

    RequestType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static RequestType fromValue(int value) {
        for (RequestType type : RequestType.values()) {
            if (type.value == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid request type value: " + value);
    }
}