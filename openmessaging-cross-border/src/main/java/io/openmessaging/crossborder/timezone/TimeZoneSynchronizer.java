package io.openmessaging.crossborder.timezone;

import io.openmessaging.crossborder.message.CrossBorderMessage;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * 跨时区时序同步器，用于处理不同时区之间的时间转换和同步
 */
public class TimeZoneSynchronizer {
    
    // 时区ID映射（常用时区）
    private static final Map<String, String> TIME_ZONE_MAPPING = new HashMap<>();
    
    // 日期时间格式
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    static {
        // 初始化常用时区映射
        TIME_ZONE_MAPPING.put("UTC", "UTC");
        TIME_ZONE_MAPPING.put("GMT", "GMT");
        TIME_ZONE_MAPPING.put("CST", "Asia/Shanghai");
        TIME_ZONE_MAPPING.put("EST", "America/New_York");
        TIME_ZONE_MAPPING.put("PST", "America/Los_Angeles");
        TIME_ZONE_MAPPING.put("CET", "Europe/Paris");
        TIME_ZONE_MAPPING.put("JST", "Asia/Tokyo");
        TIME_ZONE_MAPPING.put("KST", "Asia/Seoul");
        TIME_ZONE_MAPPING.put("IST", "Asia/Kolkata");
    }
    
    /**
     * 将消息中的时间戳转换为目标时区的时间
     * @param message 要转换的消息
     * @param targetTimeZone 目标时区
     * @return 转换后的消息
     */
    public CrossBorderMessage convertTimeZone(CrossBorderMessage message, String targetTimeZone) {
        
        // 获取消息中的时间戳
        long timestamp = message.getTimestamp();
        
        // 转换为目标时区的时间
        LocalDateTime targetDateTime = convertTimestampToLocalDateTime(timestamp, targetTimeZone);
        
        // 设置转换后的时间信息
        message.setExtraProperty("originalTimestamp", String.valueOf(timestamp));
        message.setExtraProperty("targetTimeZone", targetTimeZone);
        message.setExtraProperty("targetDateTime", targetDateTime.format(DATE_TIME_FORMATTER));
        
        return message;
    }
    
    /**
     * 将时间戳转换为指定时区的LocalDateTime
     * @param timestamp 时间戳（毫秒）
     * @param timeZone 时区
     * @return LocalDateTime实例
     */
    public LocalDateTime convertTimestampToLocalDateTime(long timestamp, String timeZone) {
        
        // 获取时区ID
        String zoneId = getZoneId(timeZone);
        
        // 将时间戳转换为指定时区的LocalDateTime
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.of(zoneId)
        );
    }
    
    /**
     * 将LocalDateTime转换为时间戳
     * @param localDateTime LocalDateTime实例
     * @param timeZone 时区
     * @return 时间戳（毫秒）
     */
    public long convertLocalDateTimeToTimestamp(LocalDateTime localDateTime, String timeZone) {
        
        // 获取时区ID
        String zoneId = getZoneId(timeZone);
        
        // 将LocalDateTime转换为时间戳
        return localDateTime.atZone(ZoneId.of(zoneId))
                .toInstant()
                .toEpochMilli();
    }
    
    /**
     * 将时间从源时区转换为目标时区
     * @param sourceDateTime 源时区的时间
     * @param sourceTimeZone 源时区
     * @param targetTimeZone 目标时区
     * @return 目标时区的时间
     */
    public LocalDateTime convertTimeZone(
            LocalDateTime sourceDateTime,
            String sourceTimeZone,
            String targetTimeZone) {
        
        // 获取源时区和目标时区的ID
        String sourceZoneId = getZoneId(sourceTimeZone);
        String targetZoneId = getZoneId(targetTimeZone);
        
        // 将源时区的时间转换为目标时区的时间
        return sourceDateTime.atZone(ZoneId.of(sourceZoneId))
                .withZoneSameInstant(ZoneId.of(targetZoneId))
                .toLocalDateTime();
    }
    
    /**
     * 获取时区ID
     * @param timeZone 时区（可以是缩写或完整ID）
     * @return 完整的时区ID
     */
    private String getZoneId(String timeZone) {
        
        // 如果是完整的时区ID，直接返回
        if (timeZone.contains("/") || timeZone.equals("UTC") || timeZone.equals("GMT")) {
            return timeZone;
        }
        
        // 尝试从映射中获取完整的时区ID
        String zoneId = TIME_ZONE_MAPPING.get(timeZone.toUpperCase());
        
        // 如果没有找到，返回UTC作为默认值
        return zoneId != null ? zoneId : "UTC";
    }
    
    /**
     * 格式化时间
     * @param localDateTime LocalDateTime实例
     * @param pattern 格式模式
     * @return 格式化后的时间字符串
     */
    public String formatDateTime(LocalDateTime localDateTime, String pattern) {
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }
    
    /**
     * 解析时间字符串
     * @param dateTimeStr 时间字符串
     * @param pattern 格式模式
     * @param timeZone 时区
     * @return LocalDateTime实例
     */
    public LocalDateTime parseDateTime(String dateTimeStr, String pattern, String timeZone) {
        
        // 获取时区ID
        String zoneId = getZoneId(timeZone);
        
        // 解析时间字符串
        return LocalDateTime.parse(
                dateTimeStr,
                DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.of(zoneId))
        );
    }
    
    /**
     * 获取当前时间在指定时区的LocalDateTime
     * @param timeZone 时区
     * @return 当前时间的LocalDateTime实例
     */
    public LocalDateTime getCurrentDateTime(String timeZone) {
        return convertTimestampToLocalDateTime(System.currentTimeMillis(), timeZone);
    }
    
    /**
     * 获取两个时区之间的时差（分钟）
     * @param sourceTimeZone 源时区
     * @param targetTimeZone 目标时区
     * @return 时差（分钟）
     */
    public int getTimeDifference(String sourceTimeZone, String targetTimeZone) {
        
        // 获取源时区和目标时区的偏移量
        ZoneOffset sourceOffset = ZoneId.of(getZoneId(sourceTimeZone)).getRules().getOffset(Instant.now());
        ZoneOffset targetOffset = ZoneId.of(getZoneId(targetTimeZone)).getRules().getOffset(Instant.now());
        
        // 计算时差（分钟）
        return (targetOffset.getTotalSeconds() - sourceOffset.getTotalSeconds()) / 60;
    }
}