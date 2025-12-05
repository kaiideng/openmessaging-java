package io.openmessaging.crossborder.message;

import io.openmessaging.message.Message;
import io.openmessaging.message.MessageFactory;

import java.util.Map;

/**
 * 跨境电商消息接口，定义跨境供应链协同所需的消息类型
 */
public interface CrossBorderMessage extends Message {
    
    /**
     * 获取消息类型
     * @return 消息类型
     */
    MessageType getMessageType();
    
    /**
     * 设置消息类型
     * @param messageType 消息类型
     * @return 消息实例
     */
    CrossBorderMessage setMessageType(MessageType messageType);
    
    /**
     * 获取订单ID
     * @return 订单ID
     */
    String getOrderId();
    
    /**
     * 设置订单ID
     * @param orderId 订单ID
     * @return 消息实例
     */
    CrossBorderMessage setOrderId(String orderId);
    
    /**
     * 获取物流跟踪号
     * @return 物流跟踪号
     */
    String getTrackingNumber();
    
    /**
     * 设置物流跟踪号
     * @param trackingNumber 物流跟踪号
     * @return 消息实例
     */
    CrossBorderMessage setTrackingNumber(String trackingNumber);
    
    /**
     * 获取当前位置
     * @return 当前位置
     */
    Location getCurrentLocation();
    
    /**
     * 设置当前位置
     * @param location 当前位置
     * @return 消息实例
     */
    CrossBorderMessage setCurrentLocation(Location location);
    
    /**
     * 获取状态
     * @return 状态
     */
    String getStatus();
    
    /**
     * 设置状态
     * @param status 状态
     * @return 消息实例
     */
    CrossBorderMessage setStatus(String status);
    
    /**
     * 获取时间戳
     * @return 时间戳
     */
    long getTimestamp();
    
    /**
     * 设置时间戳
     * @param timestamp 时间戳
     * @return 消息实例
     */
    CrossBorderMessage setTimestamp(long timestamp);
    
    /**
     * 获取额外属性
     * @return 额外属性
     */
    Map<String, String> getExtraProperties();
    
    /**
     * 设置额外属性
     * @param key 属性键
     * @param value 属性值
     * @return 消息实例
     */
    CrossBorderMessage setExtraProperty(String key, String value);
    
    /**
     * 消息类型枚举
     */
    enum MessageType {
        ORDER_CREATED,          // 订单创建
        ORDER_SHIPPED,          // 订单已发货
        ORDER_IN_TRANSIT,       // 订单运输中
        ORDER_CUSTOMS_CLEARED,  // 订单已清关
        ORDER_DELIVERED,        // 订单已送达
        ORDER_EXCEPTION,        // 订单异常
        CUSTOMS_DECLARATION,    // 海关申报
        CUSTOMS_INSPECTION,     // 海关查验
        LOGISTICS_UPDATE        // 物流更新
    }
    
    /**
     * 位置信息类
     */
    class Location {
        private double latitude;  // 纬度
        private double longitude; // 经度
        private String address;   // 地址描述
        
        public Location(double latitude, double longitude, String address) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.address = address;
        }
        
        public double getLatitude() {
            return latitude;
        }
        
        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }
        
        public double getLongitude() {
            return longitude;
        }
        
        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
        
        public String getAddress() {
            return address;
        }
        
        public void setAddress(String address) {
            this.address = address;
        }
    }
}