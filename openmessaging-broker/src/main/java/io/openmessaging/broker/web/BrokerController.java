package io.openmessaging.broker.web;

import io.openmessaging.Message;
import io.openmessaging.broker.message.MessageService;
import io.openmessaging.broker.model.Request;
import io.openmessaging.broker.model.Response;
import io.openmessaging.broker.model.RequestType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Web控制器，提供可视化界面的API接口
 */
@RestController
@RequestMapping("/api")
public class BrokerController {

    @Autowired
    private MessageService messageService;

    /**
     * 获取Broker统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<MessageService.BrokerStats> getStats() {
        MessageService.BrokerStats stats = messageService.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取集群拓扑信息
     */
    @GetMapping("/topology")
    public ResponseEntity<MessageService.ClusterTopology> getTopology() {
        MessageService.ClusterTopology topology = messageService.getTopology();
        return ResponseEntity.ok(topology);
    }

    /**
     * 获取缓存的消息
     */
    @GetMapping("/cached-messages")
    public ResponseEntity<List<Message>> getCachedMessages(
            @RequestParam String topic,
            @RequestParam(defaultValue = "100") int limit) {
        List<Message> messages = messageService.getCachedMessages(topic, limit);
        return ResponseEntity.ok(messages);
    }

    /**
     * 重放消息
     */
    @PostMapping("/replay")
    public ResponseEntity<Response> replayMessage(@RequestBody Map<String, String> request) {
        String messageId = request.get("messageId");
        messageService.replayMessage(messageId);
        Response response = new Response();
        response.setSuccess(true);
        response.setData("Message replayed: " + messageId);
        return ResponseEntity.ok(response);
    }

    /**
     * 恢复主题的消息
     */
    @PostMapping("/recover")
    public ResponseEntity<Response> recoverMessages(@RequestBody Map<String, String> request) {
        String topic = request.get("topic");
        messageService.recoverMessages(topic);
        Response response = new Response();
        response.setSuccess(true);
        response.setData("Messages recovered for topic: " + topic);
        return ResponseEntity.ok(response);
    }

    /**
     * 查询消息
     */
    @GetMapping("/message/{messageId}")
    public ResponseEntity<Message> queryMessage(@PathVariable String messageId) {
        Message message = messageService.queryMessage(messageId);
        if (message != null) {
            return ResponseEntity.ok(message);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 发送消息
     */
    @PostMapping("/send")
    public ResponseEntity<Response> sendMessage(@RequestBody Map<String, Object> request) {
        String topic = (String) request.get("topic");
        String body = (String) request.get("body");
        
        Message message = new Message() {
            private final Map<String, String> headers = new HashMap<>();
            private final byte[] bodyBytes = body.getBytes();

            @Override
            public Map<String, String> headers() {
                headers.put("TOPIC", topic);
                headers.put("MESSAGE_ID", "web-" + System.currentTimeMillis());
                headers.put("TIMESTAMP", String.valueOf(System.currentTimeMillis()));
                return headers;
            }

            @Override
            public byte[] body() {
                return bodyBytes;
            }
        };

        messageService.sendMessage(message);
        Response response = new Response();
        response.setSuccess(true);
        response.setData("Message sent successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * 订阅主题
     */
    @PostMapping("/subscribe")
    public ResponseEntity<Response> subscribe(@RequestBody Map<String, String> request) {
        String topic = request.get("topic");
        // Web订阅只做记录，实际订阅由客户端处理
        Response response = new Response();
        response.setSuccess(true);
        response.setData("Subscribed to topic: " + topic);
        return ResponseEntity.ok(response);
    }

    /**
     * 取消订阅
     */
    @PostMapping("/unsubscribe")
    public ResponseEntity<Response> unsubscribe(@RequestBody Map<String, String> request) {
        String topic = request.get("topic");
        Response response = new Response();
        response.setSuccess(true);
        response.setData("Unsubscribed from topic: " + topic);
        return ResponseEntity.ok(response);
    }
}