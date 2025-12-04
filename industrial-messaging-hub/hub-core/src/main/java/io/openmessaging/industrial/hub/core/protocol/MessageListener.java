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
package io.openmessaging.industrial.hub.core.protocol;

import io.openmessaging.industrial.hub.core.model.ProtocolMessage;

/**
 * Message listener interface for receiving protocol messages
 */
public interface MessageListener {
    
    /**
     * Called when a new message is received
     * @param message the received protocol message
     */
    void onMessageReceived(ProtocolMessage message);
    
    /**
     * Called when an error occurs
     * @param deviceId device identifier
     * @param error the error occurred
     */
    void onError(String deviceId, Throwable error);
    
    /**
     * Called when device connection status changes
     * @param deviceId device identifier
     * @param status new connection status
     */
    void onConnectionStatusChanged(String deviceId, String status);
}