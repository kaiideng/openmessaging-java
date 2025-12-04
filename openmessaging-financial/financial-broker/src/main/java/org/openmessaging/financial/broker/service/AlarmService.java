package org.openmessaging.financial.broker.service;

import org.openmessaging.financial.common.model.Alarm;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 告警服务类
 * 实现异常告警的管理功能
 */
@Service
public class AlarmService {

    private static final String ALARM_KEY_PREFIX = "alarm:";
    private static final String ALARM_LIST_KEY = "alarms:list";

    @Resource
    private RedisTemplate<String, Alarm> redisTemplate;

    /**
     * 创建告警
     * @param alarm 告警信息
     */
    public void createAlarm(Alarm alarm) {
        String alarmKey = ALARM_KEY_PREFIX + alarm.getAlarmId();
        redisTemplate.opsForValue().set(alarmKey, alarm);
        redisTemplate.opsForList().leftPush(ALARM_LIST_KEY, alarm.getAlarmId());

        // 设置过期时间（7天）
        redisTemplate.expire(alarmKey, 7, java.util.concurrent.TimeUnit.DAYS);
    }

    /**
     * 根据告警ID查询告警信息
     * @param alarmId 告警ID
     * @return 告警信息
     */
    public Alarm getAlarmById(String alarmId) {
        String alarmKey = ALARM_KEY_PREFIX + alarmId;
        return redisTemplate.opsForValue().get(alarmKey);
    }

    /**
     * 获取所有告警信息
     * @param limit 限制数量
     * @return 告警列表
     */
    public List<Alarm> getAllAlarms(int limit) {
        List<String> alarmIds = redisTemplate.opsForList().range(ALARM_LIST_KEY, 0, limit - 1);
        if (alarmIds == null || alarmIds.isEmpty()) {
            return null;
        }

        return alarmIds.stream()
                .map(this::getAlarmById)
                .filter(alarm -> alarm != null)
                .sorted((alarm1, alarm2) -> alarm2.getOccurTime().compareTo(alarm1.getOccurTime()))
                .collect(Collectors.toList());
    }

    /**
     * 根据状态获取告警信息
     * @param status 告警状态
     * @param limit 限制数量
     * @return 告警列表
     */
    public List<Alarm> getAlarmsByStatus(Alarm.AlarmStatus status, int limit) {
        List<String> alarmIds = redisTemplate.opsForList().range(ALARM_LIST_KEY, 0, 1000); // 先获取部分ID
        if (alarmIds == null || alarmIds.isEmpty()) {
            return null;
        }

        return alarmIds.stream()
                .map(this::getAlarmById)
                .filter(alarm -> alarm != null && alarm.getStatus() == status)
                .sorted((alarm1, alarm2) -> alarm2.getOccurTime().compareTo(alarm1.getOccurTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 更新告警状态
     * @param alarmId 告警ID
     * @param status 新状态
     * @param handler 处理人
     * @param remark 处理备注
     * @return true if update successful, false otherwise
     */
    public boolean updateAlarmStatus(String alarmId, Alarm.AlarmStatus status, String handler, String remark) {
        Alarm alarm = getAlarmById(alarmId);
        if (alarm == null) {
            return false;
        }

        alarm.setStatus(status);
        alarm.setHandler(handler);
        alarm.setHandleTime(LocalDateTime.now());
        alarm.setHandleRemark(remark);

        String alarmKey = ALARM_KEY_PREFIX + alarmId;
        redisTemplate.opsForValue().set(alarmKey, alarm);
        return true;
    }

    /**
     * 删除过期的告警信息
     * 可以定期调用该方法清理过期数据
     */
    public void cleanExpiredAlarms() {
        // Redis会自动过期，这里可以添加额外的清理逻辑
    }
}