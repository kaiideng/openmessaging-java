package io.openmessaging.crossborder.message;

import io.openmessaging.KeyValue;
import io.openmessaging.message.MessageHeader;
import io.openmessaging.message.MessageFactory;
import io.openmessaging.message.DefaultMessage;

import java.util.HashMap;
import java.util.Map;

/**
 * 默认的跨境电商消息工厂实现类
 */
public class DefaultCrossBorderMessageFactory implements CrossBorderMessageFactory {
    
    /**
     * 创建订单创建消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param senderCountry 发件国
     * @param receiverCountry 收件国
     * @param estimatedDeliveryTime 预计送达时间
     * @return 订单创建消息
     */
    @Override
    public CrossBorderMessage createOrderCreatedMessage(
            String orderId,
            String trackingNumber,
            String senderCountry,
            String receiverCountry,
            long estimatedDeliveryTime) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.ORDER_CREATED);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus("CREATED");
        
        // 设置扩展属性
        message.getExtraProperties().put("senderCountry", senderCountry);
        message.getExtraProperties().put("receiverCountry", receiverCountry);
        message.getExtraProperties().put("estimatedDeliveryTime", String.valueOf(estimatedDeliveryTime));
        
        return message;
    }
    
    /**
     * 创建订单发货消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param carrier 承运人
     * @param departureTime 发货时间
     * @param departureLocation 发货地点
     * @return 订单发货消息
     */
    @Override
    public CrossBorderMessage createOrderShippedMessage(
            String orderId,
            String trackingNumber,
            String carrier,
            long departureTime,
            CrossBorderMessage.Location departureLocation) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.ORDER_SHIPPED);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus("SHIPPED");
        message.setCurrentLocation(departureLocation);
        
        // 设置扩展属性
        message.getExtraProperties().put("carrier", carrier);
        message.getExtraProperties().put("departureTime", String.valueOf(departureTime));
        
        return message;
    }
    
    /**
     * 创建物流更新消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param status 物流状态
     * @param timestamp 时间戳
     * @param currentLocation 当前位置
     * @return 物流更新消息
     */
    @Override
    public CrossBorderMessage createLogisticsUpdateMessage(
            String orderId,
            String trackingNumber,
            String status,
            long timestamp,
            CrossBorderMessage.Location currentLocation) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.LOGISTICS_UPDATE);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus(status);
        message.setCurrentLocation(currentLocation);
        
        // 设置扩展属性
        message.getExtraProperties().put("timestamp", String.valueOf(timestamp));
        
        return message;
    }
    
    /**
     * 创建订单清关消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param customsStatus 清关状态
     * @param customsOffice 海关
     * @param customsTime 清关时间
     * @return 订单清关消息
     */
    @Override
    public CrossBorderMessage createCustomsClearanceMessage(
            String orderId,
            String trackingNumber,
            String customsStatus,
            String customsOffice,
            long customsTime) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.CUSTOMS_CLEARANCE);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus(customsStatus);
        
        // 设置扩展属性
        message.getExtraProperties().put("customsOffice", customsOffice);
        message.getExtraProperties().put("customsTime", String.valueOf(customsTime));
        
        return message;
    }
    
    /**
     * 创建订单送达消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param deliveryTime 送达时间
     * @param deliveryLocation 送达地点
     * @param receiverName 收件人姓名
     * @return 订单送达消息
     */
    @Override
    public CrossBorderMessage createOrderDeliveredMessage(
            String orderId,
            String trackingNumber,
            long deliveryTime,
            CrossBorderMessage.Location deliveryLocation,
            String receiverName) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.ORDER_DELIVERED);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus("DELIVERED");
        message.setCurrentLocation(deliveryLocation);
        
        // 设置扩展属性
        message.getExtraProperties().put("deliveryTime", String.valueOf(deliveryTime));
        message.getExtraProperties().put("receiverName", receiverName);
        
        return message;
    }
    
    /**
     * 创建海关申报消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param customsDeclaration 海关申报信息
     * @return 海关申报消息
     */
    @Override
    public CrossBorderMessage createCustomsDeclarationMessage(
            String orderId,
            String trackingNumber,
            CustomsDeclaration customsDeclaration) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.CUSTOMS_DECLARATION);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus("DECLARING");
        
        // 设置扩展属性
        message.getExtraProperties().put("customsDeclaration", customsDeclaration.toJson());
        message.getExtraProperties().put("declarationTime", String.valueOf(System.currentTimeMillis()));
        
        return message;
    }
    
    /**
     * 创建海关查验消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param inspectionStatus 查验状态
     * @param inspectionResult 查验结果
     * @param inspectionTime 查验时间
     * @return 海关查验消息
     */
    @Override
    public CrossBorderMessage createCustomsInspectionMessage(
            String orderId,
            String trackingNumber,
            String inspectionStatus,
            String inspectionResult,
            long inspectionTime) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.CUSTOMS_INSPECTION);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus(inspectionStatus);
        
        // 设置扩展属性
        message.getExtraProperties().put("inspectionResult", inspectionResult);
        message.getExtraProperties().put("inspectionTime", String.valueOf(inspectionTime));
        
        return message;
    }
    
    /**
     * 创建订单异常消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param exceptionType 异常类型
     * @param exceptionMessage 异常信息
     * @return 订单异常消息
     */
    @Override
    public CrossBorderMessage createOrderExceptionMessage(
            String orderId,
            String trackingNumber,
            String exceptionType,
            String exceptionMessage) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.ORDER_EXCEPTION);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus("EXCEPTION");
        
        // 设置扩展属性
        message.getExtraProperties().put("exceptionType", exceptionType);
        message.getExtraProperties().put("exceptionMessage", exceptionMessage);
        message.getExtraProperties().put("exceptionTime", String.valueOf(System.currentTimeMillis()));
        
        return message;
    }
    
    /**
     * 创建关税支付消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param dutyAmount 关税金额
     * @param currency 货币
     * @param paymentStatus 支付状态
     * @param paymentTime 支付时间
     * @return 关税支付消息
     */
    @Override
    public CrossBorderMessage createDutyPaymentMessage(
            String orderId,
            String trackingNumber,
            double dutyAmount,
            String currency,
            String paymentStatus,
            long paymentTime) {
        
        CrossBorderMessage message = createBaseMessage(CrossBorderMessage.MessageType.DUTY_PAYMENT);
        
        // 设置核心属性
        message.setOrderId(orderId);
        message.setTrackingNumber(trackingNumber);
        message.setStatus(paymentStatus);
        
        // 设置扩展属性
        message.getExtraProperties().put("dutyAmount", String.valueOf(dutyAmount));
        message.getExtraProperties().put("currency", currency);
        message.getExtraProperties().put("paymentTime", String.valueOf(paymentTime));
        
        return message;
    }
    
    /**
     * 创建基础消息
     * @param messageType 消息类型
     * @return 基础消息
     */
    private CrossBorderMessage createBaseMessage(CrossBorderMessage.MessageType messageType) {
        // 创建默认消息实例
        DefaultMessage defaultMessage = new DefaultMessage();
        
        // 创建跨境电商消息包装器
        CrossBorderMessage message = new CrossBorderMessageWrapper(defaultMessage);
        
        // 设置消息类型
        message.setMessageType(messageType);
        
        // 设置默认属性
        message.header().setMessageId(generateMessageId());
        message.header().setTimestamp(System.currentTimeMillis());
        message.header().setMessageType(messageType.name());
        
        // 初始化扩展属性
        message.setExtraProperties(new HashMap<>());
        
        return message;
    }
    
    /**
     * 生成唯一消息ID
     * @return 消息ID
     */
    private String generateMessageId() {
        return "CB-" + System.currentTimeMillis() + "-" + System.nanoTime();
    }
    
    /**
     * 跨境电商消息包装器类，实现CrossBorderMessage接口
     */
    private static class CrossBorderMessageWrapper implements CrossBorderMessage {
        
        private final DefaultMessage delegate;
        private MessageType messageType;
        private String orderId;
        private String trackingNumber;
        private String status;
        private Location currentLocation;
        private Map<String, String> extraProperties;
        
        public CrossBorderMessageWrapper(DefaultMessage delegate) {
            this.delegate = delegate;
        }
        
        @Override
        public MessageType getMessageType() {
            return messageType;
        }
        
        @Override
        public void setMessageType(MessageType messageType) {
            this.messageType = messageType;
        }
        
        @Override
        public String getOrderId() {
            return orderId;
        }
        
        @Override
        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
        
        @Override
        public String getTrackingNumber() {
            return trackingNumber;
        }
        
        @Override
        public void setTrackingNumber(String trackingNumber) {
            this.trackingNumber = trackingNumber;
        }
        
        @Override
        public String getStatus() {
            return status;
        }
        
        @Override
        public void setStatus(String status) {
            this.status = status;
        }
        
        @Override
        public Location getCurrentLocation() {
            return currentLocation;
        }
        
        @Override
        public void setCurrentLocation(Location location) {
            this.currentLocation = location;
        }
        
        @Override
        public Map<String, String> getExtraProperties() {
            return extraProperties;
        }
        
        @Override
        public void setExtraProperties(Map<String, String> extraProperties) {
            this.extraProperties = extraProperties;
        }
        
        @Override
        public MessageHeader header() {
            return delegate.header();
        }
        
        @Override
        public KeyValue properties() {
            return delegate.properties();
        }
        
        @Override
        public byte[] data() {
            return delegate.data();
        }
        
        @Override
        public void setData(byte[] data) {
            delegate.setData(data);
        }
        
        @Override
        public String getMessageReceipt() {
            return delegate.header().getMessageId();
        }
    }
}