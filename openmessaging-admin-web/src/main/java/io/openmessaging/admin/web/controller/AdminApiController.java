package io.openmessaging.admin.web.controller;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理控制台 REST API 控制器
 * 提供前端页面所需的JSON数据
 */
@RestController
@RequestMapping("/api")
public class AdminApiController {

    /**
     * 获取系统概览数据
     *
     * @return 系统概览数据
     */
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();

        // 模拟系统概览数据
        overview.put("totalNodes", 3);
        overview.put("activeNodes", 2);
        overview.put("totalMessages", 1000000);
        overview.put("messagesPerSecond", 10000);
        overview.put("averageDelay", 25); // 平均延迟25ms

        return overview;
    }

    /**
     * 获取所有节点信息
     *
     * @return 节点列表
     */
    @GetMapping("/nodes")
    public List<Map<String, Object>> getNodes() {
        List<Map<String, Object>> nodes = new ArrayList<>();

        // 模拟节点数据
        Map<String, Object> node1 = new HashMap<>();
        node1.put("id", "broker-001");
        node1.put("address", "192.168.1.101:8080");
        node1.put("status", "active");
        node1.put("connections", 500000);
        node1.put("messagesIn", 5000);
        node1.put("messagesOut", 4800);
        nodes.add(node1);

        Map<String, Object> node2 = new HashMap<>();
        node2.put("id", "broker-002");
        node2.put("address", "192.168.1.102:8080");
        node2.put("status", "active");
        node2.put("connections", 450000);
        node2.put("messagesIn", 4500);
        node2.put("messagesOut", 4300);
        nodes.add(node2);

        Map<String, Object> node3 = new HashMap<>();
        node3.put("id", "broker-003");
        node3.put("address", "192.168.1.103:8080");
        node3.put("status", "inactive");
        node3.put("connections", 0);
        node3.put("messagesIn", 0);
        node3.put("messagesOut", 0);
        nodes.add(node3);

        return nodes;
    }

    /**
     * 获取路由拓扑数据
     *
     * @return 路由拓扑数据
     */
    @GetMapping("/routing/topology")
    public Map<String, Object> getRoutingTopology() {
        Map<String, Object> topology = new HashMap<>();

        // 模拟路由节点
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> node1 = new HashMap<>();
        node1.put("id", "broker-001");
        node1.put("name", "Broker 001");
        node1.put("x", 100);
        node1.put("y", 150);
        nodes.add(node1);

        Map<String, Object> node2 = new HashMap<>();
        node2.put("id", "broker-002");
        node2.put("name", "Broker 002");
        node2.put("x", 350);
        node2.put("y", 150);
        nodes.add(node2);

        Map<String, Object> node3 = new HashMap<>();
        node3.put("id", "broker-003");
        node3.put("name", "Broker 003");
        node3.put("x", 600);
        node3.put("y", 150);
        nodes.add(node3);

        // 模拟路由连接
        List<Map<String, Object>> links = new ArrayList<>();
        Map<String, Object> link1 = new HashMap<>();
        link1.put("source", "broker-001");
        link1.put("target", "broker-002");
        link1.put("messagesPerSecond", 2000);
        links.add(link1);

        Map<String, Object> link2 = new HashMap<>();
        link2.put("source", "broker-002");
        link2.put("target", "broker-003");
        link2.put("messagesPerSecond", 1500);
        links.add(link2);

        topology.put("nodes", nodes);
        topology.put("links", links);

        return topology;
    }

    /**
     * 获取消息补发进度
     *
     * @return 消息补发进度数据
     */
    @GetMapping("/message-replay/progress")
    public List<Map<String, Object>> getMessageReplayProgress() {
        List<Map<String, Object>> progressList = new ArrayList<>();

        // 模拟消息补发进度数据
        Map<String, Object> progress1 = new HashMap<>();
        progress1.put("id", "replay-001");
        progress1.put("topic", "topic1");
        progress1.put("targetNode", "broker-003");
        progress1.put("totalMessages", 100000);
        progress1.put("replayedMessages", 65000);
        progress1.put("progressPercent", 65);
        progress1.put("status", "running");
        progressList.add(progress1);

        Map<String, Object> progress2 = new HashMap<>();
        progress2.put("id", "replay-002");
        progress2.put("topic", "topic2");
        progress2.put("targetNode", "broker-003");
        progress2.put("totalMessages", 50000);
        progress2.put("replayedMessages", 50000);
        progress2.put("progressPercent", 100);
        progress2.put("status", "completed");
        progressList.add(progress2);

        return progressList;
    }

    /**
     * 获取缓存消息列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 缓存消息列表
     */
    @GetMapping("/cached-messages")
    public Map<String, Object> getCachedMessages(@RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = new HashMap<>();

        // 模拟缓存消息数据
        List<Map<String, Object>> messages = new ArrayList<>();
        for (int i = (page - 1) * size; i < page * size && i < 50; i++) {
            Map<String, Object> message = new HashMap<>();
            message.put("id", "msg-" + (i + 1));
            message.put("topic", i % 2 == 0 ? "topic1" : "topic2");
            message.put("content", "这是缓存的消息内容 - " + (i + 1));
            message.put("cachedTime", "2023-12-15 12:" + String.format("%02d", i % 60) + ":00");
            message.put("status", i % 3 == 0 ? "pending" : "replayed");
            messages.add(message);
        }

        result.put("messages", messages);
        result.put("page", page);
        result.put("size", size);
        result.put("total", 50); // 模拟总共有50条缓存消息

        return result;
    }

    /**
     * 手动触发消息补发
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    @PostMapping("/message-replay/manual/{messageId}")
    public Map<String, Object> manualReplayMessage(@PathVariable String messageId) {
        Map<String, Object> result = new HashMap<>();

        // 模拟手动补发操作
        result.put("success", true);
        result.put("message", "消息补发已触发: " + messageId);

        return result;
    }

    /**
     * 获取系统配置
     *
     * @return 系统配置数据
     */
    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();

        // 模拟系统配置数据
        config.put("maxConnections", 1000000);
        config.put("messageDelayThreshold", 50);
        config.put("cacheEnabled", true);
        config.put("replayEnabled", true);

        return config;
    }
}
