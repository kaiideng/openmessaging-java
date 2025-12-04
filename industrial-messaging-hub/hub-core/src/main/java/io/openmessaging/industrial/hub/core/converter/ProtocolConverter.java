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
package io.openmessaging.industrial.hub.core.converter;

import io.openmessaging.Message;
import io.openmessaging.industrial.hub.core.model.ProtocolMessage;

/**
 * Protocol converter interface for bidirectional conversion between industrial protocols and OpenMessaging
 */
public interface ProtocolConverter {
    
    /**
     * Convert industrial protocol message to OpenMessaging message
     * @param protocolMessage industrial protocol message
     * @return OpenMessaging message
     */
    Message toOpenMessagingMessage(ProtocolMessage protocolMessage);
    
    /**
     * Convert OpenMessaging message to industrial protocol message
     * @param message OpenMessaging message
     * @param protocolType target protocol type
     * @return industrial protocol message
     */
    ProtocolMessage toProtocolMessage(Message message, String protocolType);
    
    /**
     * Get the supported protocol type
     * @return protocol type
     */
    String getProtocolType();
}