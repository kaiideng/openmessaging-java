package io.openmessaging.crossborder.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 简单的HTTP服务器，用于提供前端静态文件服务
 */
public class WebServer {
    private static final int PORT = 8080;
    private static final String STATIC_DIR = "/static/";
    
    private final HttpServer server;
    private final Map<String, String> mimeTypes = new HashMap<>();
    
    public WebServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        initMimeTypes();
        configureHandlers();
    }
    
    /**
     * 初始化MIME类型映射
     */
    private void initMimeTypes() {
        mimeTypes.put(".html", "text/html");
        mimeTypes.put(".css", "text/css");
        mimeTypes.put(".js", "application/javascript");
        mimeTypes.put(".json", "application/json");
        mimeTypes.put(".png", "image/png");
        mimeTypes.put(".jpg", "image/jpeg");
        mimeTypes.put(".gif", "image/gif");
        mimeTypes.put(".svg", "image/svg+xml");
        mimeTypes.put(".ico", "image/x-icon");
        mimeTypes.put(".woff", "font/woff");
        mimeTypes.put(".woff2", "font/woff2");
        mimeTypes.put(".ttf", "font/ttf");
        mimeTypes.put(".eot", "application/vnd.ms-fontobject");
    }
    
    /**
     * 配置HTTP请求处理器
     */
    private void configureHandlers() {
        // 根路径重定向到index.html
        server.createContext("/", new RootHandler());
        
        // 静态文件处理器
        server.createContext(STATIC_DIR, new StaticFileHandler());
        
        // API接口处理器
        server.createContext("/api", new ApiHandler());
    }
    
    /**
     * 启动服务器
     */
    public void start() {
        server.start();
        System.out.println("Web服务器已启动，访问地址: http://localhost:" + PORT);
    }
    
    /**
     * 停止服务器
     */
    public void stop() {
        server.stop(0);
        System.out.println("Web服务器已停止");
    }
    
    /**
     * 获取MIME类型
     */
    private String getMimeType(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex != -1) {
            String extension = fileName.substring(dotIndex);
            return mimeTypes.getOrDefault(extension, "application/octet-stream");
        }
        return "application/octet-stream";
    }
    
    /**
     * 根路径处理器
     */
    private class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 重定向到index.html
            String redirectUrl = STATIC_DIR + "index.html";
            exchange.getResponseHeaders().set("Location", redirectUrl);
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        }
    }
    
    /**
     * 静态文件处理器
     */
    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            String fileName = requestPath.substring(STATIC_DIR.length());
            
            // 如果请求路径为空，返回index.html
            if (fileName.isEmpty()) {
                fileName = "index.html";
            }
            
            // 从类路径加载静态文件
            InputStream inputStream = getClass().getResourceAsStream(STATIC_DIR + fileName);
            
            if (inputStream == null) {
                // 文件不存在，返回404
                String response = "404 - 文件未找到";
                exchange.sendResponseHeaders(404, response.getBytes(StandardCharsets.UTF_8).length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
                return;
            }
            
            // 设置响应头
            String mimeType = getMimeType(fileName);
            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.getResponseHeaders().set("Cache-Control", "max-age=3600");
            
            // 读取文件内容并发送响应
            byte[] buffer = new byte[1024];
            int bytesRead;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            
            byte[] responseBytes = baos.toByteArray();
            exchange.sendResponseHeaders(200, responseBytes.length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
            
            inputStream.close();
        }
    }
    
    /**
     * API接口处理器
     */
    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            
            // 解析请求参数
            Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
            
            // 根据请求路径和方法处理不同的API
            if (requestPath.equals("/api/stats") && method.equals("GET")) {
                handleStatsRequest(exchange);
            } else if (requestPath.equals("/api/messages") && method.equals("GET")) {
                handleMessagesRequest(exchange, params);
            } else if (requestPath.equals("/api/alerts") && method.equals("GET")) {
                handleAlertsRequest(exchange);
            } else if (requestPath.equals("/api/rules") && method.equals("GET")) {
                handleRulesRequest(exchange);
            } else if (requestPath.equals("/api/rules") && method.equals("POST")) {
                handleAddRuleRequest(exchange);
            } else {
                // API不存在，返回404
                String response = "404 - API未找到";
                exchange.sendResponseHeaders(404, response.getBytes(StandardCharsets.UTF_8).length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
            }
        }
        
        /**
         * 处理统计数据请求
         */
        private void handleStatsRequest(HttpExchange exchange) throws IOException {
            // 生成模拟统计数据
            String statsJson = "{" +
                "\"totalMessages\": " + (50000 + (int)(Math.random() * 10000)) + "," +
                "\"compliantMessages\": " + (45000 + (int)(Math.random() * 8000)) + "," +
                "\"exceptionMessages\": " + (100 + (int)(Math.random() * 500)) + "," +
                "\"activeConnections\": " + (200000 + (int)(Math.random() * 5000)) + "," +
                "\"complianceRate\": " + String.format("%.2f", 95 + Math.random() * 4) + "," +
                "\"avgDelay\": " + String.format("%.2f", 50 + Math.random() * 40) +
            "}";
            
            sendJsonResponse(exchange, 200, statsJson);
        }
        
        /**
         * 处理消息列表请求
         */
        private void handleMessagesRequest(HttpExchange exchange, Map<String, String> params) throws IOException {
            int page = params.containsKey("page") ? Integer.parseInt(params.get("page")) : 1;
            int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize")) : 10;
            
            // 生成模拟消息数据
            StringBuilder messagesJson = new StringBuilder();
            messagesJson.append("{");
            messagesJson.append("\"total\": 100,");
            messagesJson.append("\"page\": " + page + ",");
            messagesJson.append("\"pageSize\": " + pageSize + ",");
            messagesJson.append("\"data\": [");
            
            for (int i = 0; i < pageSize; i++) {
                int index = (page - 1) * pageSize + i + 1;
                String status = getRandomStatus();
                String type = getRandomMessageType();
                
                messagesJson.append("{");
                messagesJson.append("\"orderId\": \"ORDER_" + String.format("%06d", index) + "\",");
                messagesJson.append("\"trackingNumber\": \"TRACK_" + String.format("%08d", index) + "\",");
                messagesJson.append("\"messageType\": \"" + type + "\",");
                messagesJson.append("\"sender\": \"sender_" + (index % 5 + 1) + "\",");
                messagesJson.append("\"receiver\": \"receiver_" + (index % 3 + 1) + "\",");
                messagesJson.append("\"timestamp\": \"2024-01-" + String.format("%02d", 15 + (index % 10)) + "T10:30:00Z\",");
                messagesJson.append("\"status\": \"" + status + "\",");
                messagesJson.append("\"delay\": " + (50 + (int)(Math.random() * 40)) + ",");
                messagesJson.append("\"complianceStatus\": \"" + (Math.random() > 0.05 ? "合规" : "不合规") + "\"");
                messagesJson.append("}");
                
                if (i < pageSize - 1) {
                    messagesJson.append(",");
                }
            }
            
            messagesJson.append("]}");
            
            sendJsonResponse(exchange, 200, messagesJson.toString());
        }
        
        /**
         * 处理告警列表请求
         */
        private void handleAlertsRequest(HttpExchange exchange) throws IOException {
            // 生成模拟告警数据
            StringBuilder alertsJson = new StringBuilder();
            alertsJson.append("[");
            
            for (int i = 0; i < 5; i++) {
                String type = getRandomAlertType();
                String title = getAlertTitle(type);
                
                alertsJson.append("{");
                alertsJson.append("\"id\": " + (100 + i) + ",");
                alertsJson.append("\"type\": \"" + type + "\",");
                alertsJson.append("\"title\": \"" + title + "\",");
                alertsJson.append("\"message\": \"订单 ORDER_" + String.format("%06d", 1000 + i) + " " + getAlertMessage(type) + "\",");
                alertsJson.append("\"timestamp\": \"2024-01-15T10:" + String.format("%02d", 30 + i) + ":00Z\",");
                alertsJson.append("\"read\": " + (Math.random() > 0.5) + "");
                alertsJson.append("}");
                
                if (i < 4) {
                    alertsJson.append(",");
                }
            }
            
            alertsJson.append("]");
            
            sendJsonResponse(exchange, 200, alertsJson.toString());
        }
        
        /**
         * 处理规则列表请求
         */
        private void handleRulesRequest(HttpExchange exchange) throws IOException {
            // 生成模拟规则数据
            StringBuilder rulesJson = new StringBuilder();
            rulesJson.append("[");
            
            String[] ruleNames = {"禁运品筛查规则", "关税编码验证规则", "货值申报规则", "重量限制规则", "原产国验证规则"};
            String[] ruleTypes = {"禁运品", "关税编码", "货值", "重量", "原产国"};
            
            for (int i = 0; i < ruleNames.length; i++) {
                rulesJson.append("{");
                rulesJson.append("\"id\": " + (i + 1) + ",");
                rulesJson.append("\"name\": \"" + ruleNames[i] + "\",");
                rulesJson.append("\"type\": \"" + ruleTypes[i] + "\",");
                rulesJson.append("\"description\": \"" + ruleNames[i] + "的详细描述...\",");
                rulesJson.append("\"status\": \"启用\",");
                rulesJson.append("\"createdAt\": \"2024-01-0" + (i + 1) + "T10:00:00Z\",");
                rulesJson.append("\"updatedAt\": \"2024-01-10T15:30:00Z\"");
                rulesJson.append("}");
                
                if (i < ruleNames.length - 1) {
                    rulesJson.append(",");
                }
            }
            
            rulesJson.append("]");
            
            sendJsonResponse(exchange, 200, rulesJson.toString());
        }
        
        /**
         * 处理添加规则请求
         */
        private void handleAddRuleRequest(HttpExchange exchange) throws IOException {
            // 读取请求体
            String requestBody = readRequestBody(exchange);
            
            // 这里可以解析请求体并添加规则
            System.out.println("添加规则请求: " + requestBody);
            
            // 返回成功响应
            String responseJson = "{\"success\": true, \"message\": \"规则添加成功\"}";
            sendJsonResponse(exchange, 201, responseJson);
        }
        
        /**
         * 发送JSON响应
         */
        private void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            
            byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(statusCode, responseBytes.length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        }
        
        /**
         * 解析查询参数
         */
        private Map<String, String> parseQueryParams(String query) {
            Map<String, String> params = new HashMap<>();
            
            if (query == null || query.isEmpty()) {
                return params;
            }
            
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int equalsIndex = pair.indexOf('=');
                if (equalsIndex != -1) {
                    String key = pair.substring(0, equalsIndex);
                    String value = pair.substring(equalsIndex + 1);
                    params.put(key, value);
                }
            }
            
            return params;
        }
        
        /**
         * 读取请求体
         */
        private String readRequestBody(HttpExchange exchange) throws IOException {
            try (InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(isr)) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            }
        }
        
        /**
         * 获取随机状态
         */
        private String getRandomStatus() {
            String[] statuses = {"已发送", "已接收", "处理中", "已完成", "异常"};
            return statuses[(int)(Math.random() * statuses.length)];
        }
        
        /**
         * 获取随机消息类型
         */
        private String getRandomMessageType() {
            String[] types = {"订单创建", "订单发货", "物流更新", "清关完成", "订单送达", "海关申报", "海关查验", "订单异常", "关税支付"};
            return types[(int)(Math.random() * types.length)];
        }
        
        /**
         * 获取随机告警类型
         */
        private String getRandomAlertType() {
            String[] types = {"warning", "error", "info"};
            return types[(int)(Math.random() * types.length)];
        }
        
        /**
         * 获取告警标题
         */
        private String getAlertTitle(String type) {
            switch (type) {
                case "warning":
                    return "订单超时告警";
                case "error":
                    return "合规校验失败";
                case "info":
                    return "物流状态更新";
                default:
                    return "系统通知";
            }
        }
        
        /**
         * 获取告警消息
         */
        private String getAlertMessage(String type) {
            switch (type) {
                case "warning":
                    return "已超时，请及时处理";
                case "error":
                    return "包含禁运品，已拦截";
                case "info":
                    return "已清关完成，正在派送中";
                default:
                    return "有新的系统通知";
            }
        }
    }
    
    /**
     * 主方法，用于启动Web服务器
     */
    public static void main(String[] args) {
        try {
            WebServer webServer = new WebServer();
            webServer.start();
            
            // 添加关闭钩子，确保服务器在程序退出时正确停止
            Runtime.getRuntime().addShutdownHook(new Thread(webServer::stop));
            
            System.out.println("按 Ctrl+C 停止服务器");
        } catch (IOException e) {
            System.err.println("启动Web服务器失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}