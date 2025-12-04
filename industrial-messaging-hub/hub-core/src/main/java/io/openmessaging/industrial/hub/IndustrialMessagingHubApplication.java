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
package io.openmessaging.industrial.hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Industrial Messaging Hub Application Starter
 */
@SpringBootApplication
@ComponentScan(basePackages = "io.openmessaging.industrial.hub")
public class IndustrialMessagingHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(IndustrialMessagingHubApplication.class, args);
        System.out.println("\n" +
                "  _______ _            _        _   _            _     _           _   \n" +
                " |__   __| |          | |      | | | |          | |   (_)         | |  \n" +
                "    | |  | |__   ___  | |_ __ _| |_| |_ ___ _ __| |__  _ _ __   __| |  \n" +
                "    | |  | '_ \ / _ \ | __/ _` | __| __/ _ \ '__| '_ \| | '_ \ / _` |  \n" +
                "    | |  | | | |  __/ | || (_| | |_| ||  __/ |  | |_) | | | | | (_| |  \n" +
                "    |_|  |_| |_|\___|  \__\__,_|\__|\__\___|_|  |_.__/|_|_| |_|\__,_|  \n" +
                "                                                                       \n" +
                "                                                                       \n" +
                "Industrial Messaging Hub started successfully!\n" +
                "Access the management endpoints at: http://localhost:8080/industrial-hub/actuator\n" +
                "Access the API documentation at: http://localhost:8080/industrial-hub/swagger-ui.html\n");
    }
}