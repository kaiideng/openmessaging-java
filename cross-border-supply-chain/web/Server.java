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

package io.openmessaging.crossborder.web;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.net.InetSocketAddress;

/**
 * 简单的HTTP服务器，用于运行Web前端项目。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class Server {

    private static final int PORT = 8080;
    private static final String WEB_ROOT = "d:\\trae_project_1.6\\openmessaging-java\\cross-border-supply-chain\\web\\";

    public static void main(String[] args) throws IOException {
        // 创建HTTP服务器
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // 设置上下文处理程序
        server.createContext("/", new WebHandler());

        // 启动服务器
        server.start();
        System.out.println("Web server started on port " + PORT);
        System.out.println("Access the web interface at: http://localhost:" + PORT);
    }

    /**
     * Web请求处理程序，用于处理所有Web请求。
     */
    static class WebHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 获取请求的URI
            String requestURI = exchange.getRequestURI().getPath();

            // 默认请求根路径时返回index.html
            if (requestURI.equals("/")) {
                requestURI = "/index.html";
            }

            // 构建文件路径
            String filePath = WEB_ROOT + requestURI.substring(1);

            try {
                // 读取文件内容
                byte[] response = Files.readAllBytes(Paths.get(filePath));

                // 设置响应头
                exchange.sendResponseHeaders(200, response.length);

                // 发送响应内容
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
            } catch (IOException e) {
                // 处理文件未找到的情况
                String errorResponse = "<html><body><h1>404 Not Found</h1></body></html>";
                exchange.sendResponseHeaders(404, errorResponse.length());
                OutputStream os = exchange.getResponseBody();
                os.write(errorResponse.getBytes());
                os.close();
            }
        }
    }
}
