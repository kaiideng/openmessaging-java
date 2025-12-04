package org.openmessaging.financial.broker.service;

import org.openmessaging.financial.broker.config.BrokerConfig;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.openmessaging.financial.common.util.MessageSigner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 防重放检查服务类
 * 实现基于Redis的防重放机制
 */
@Service
public class ReplayProtectionService {

    private static final String REPLAY_KEY_PREFIX = "replay:";

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 检查消息是否为重放消息
     * @param message 交易消息
     * @return true if message is a replay, false otherwise
     */
    public boolean isReplayMessage(TransactionMessage message) {
        // 检查时间戳是否在有效范围内
        long currentTime = System.currentTimeMillis();
        if (Math.abs(currentTime - message.getTimestamp()) > BrokerConfig.REPLAY_WINDOW_SIZE) {
            return true;
        }

        // 生成防重放ID
        String replayId = MessageSigner.generateReplayId(message);
        String redisKey = REPLAY_KEY_PREFIX + replayId;

        // 检查Redis中是否存在该ID
        Boolean exists = redisTemplate.opsForValue().setIfAbsent(redisKey, "1");
        if (exists != null && !exists) {
            return true;
        }

        // 设置过期时间
        redisTemplate.expire(redisKey, BrokerConfig.REPLAY_WINDOW_SIZE, TimeUnit.MILLISECONDS);
        return false;
    }

    /**
     * 清理过期的防重放记录
     * 可以定期调用该方法清理过期数据
     */
    public void cleanExpiredReplayRecords() {
        // Redis会自动过期，这里可以添加额外的清理逻辑
    }
}