package io.openmessaging.crossborder.message;

import io.openmessaging.message.MessageFactory;

/**
 * 跨境电商消息工厂接口，用于创建各种类型的跨境电商消息
 */
public interface CrossBorderMessageFactory extends MessageFactory {
    
    /**
     * 创建跨境电商消息
     * @param messageType 消息类型
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 跨境电商消息实例
     */
    CrossBorderMessage createCrossBorderMessage(
            CrossBorderMessage.MessageType messageType,
            String orderId,
            String trackingNumber);
    
    /**
     * 创建订单创建消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 订单创建消息实例
     */
    default CrossBorderMessage createOrderCreatedMessage(String orderId, String trackingNumber) {
        return createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_CREATED,
                orderId,
                trackingNumber);
    }
    
    /**
     * 创建订单已发货消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 订单已发货消息实例
     */
    default CrossBorderMessage createOrderShippedMessage(String orderId, String trackingNumber) {
        return createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_SHIPPED,
                orderId,
                trackingNumber);
    }
    
    /**
     * 创建订单运输中消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 订单运输中消息实例
     */
    default CrossBorderMessage createOrderInTransitMessage(String orderId, String trackingNumber) {
        return createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_IN_TRANSIT,
                orderId,
                trackingNumber);
    }
    
    /**
     * 创建订单已清关消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 订单已清关消息实例
     */
    default CrossBorderMessage createOrderCustomsClearedMessage(String orderId, String trackingNumber) {
        return createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_CUSTOMS_CLEARED,
                orderId,
                trackingNumber);
    }
    
    /**
     * 创建订单已送达消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @return 订单已送达消息实例
     */
    default CrossBorderMessage createOrderDeliveredMessage(String orderId, String trackingNumber) {
        return createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_DELIVERED,
                orderId,
                trackingNumber);
    }
    
    /**
     * 创建订单异常消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param exceptionType 异常类型
     * @param exceptionMessage 异常消息
     * @return 订单异常消息实例
     */
    default CrossBorderMessage createOrderExceptionMessage(
            String orderId,
            String trackingNumber,
            String exceptionType,
            String exceptionMessage) {
        CrossBorderMessage message = createCrossBorderMessage(
                CrossBorderMessage.MessageType.ORDER_EXCEPTION,
                orderId,
                trackingNumber);
        message.setExtraProperty("exceptionType", exceptionType);
        message.setExtraProperty("exceptionMessage", exceptionMessage);
        return message;
    }
    
    /**
     * 创建海关申报消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param customsDeclaration 海关申报信息
     * @return 海关申报消息实例
     */
    default CrossBorderMessage createCustomsDeclarationMessage(
            String orderId,
            String trackingNumber,
            CustomsDeclaration customsDeclaration) {
        CrossBorderMessage message = createCrossBorderMessage(
                CrossBorderMessage.MessageType.CUSTOMS_DECLARATION,
                orderId,
                trackingNumber);
        message.setExtraProperty("customsDeclaration", customsDeclaration.toString());
        return message;
    }
    
    /**
     * 创建海关查验消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param inspectionResult 查验结果
     * @return 海关查验消息实例
     */
    default CrossBorderMessage createCustomsInspectionMessage(
            String orderId,
            String trackingNumber,
            String inspectionResult) {
        CrossBorderMessage message = createCrossBorderMessage(
                CrossBorderMessage.MessageType.CUSTOMS_INSPECTION,
                orderId,
                trackingNumber);
        message.setExtraProperty("inspectionResult", inspectionResult);
        return message;
    }
    
    /**
     * 创建物流更新消息
     * @param orderId 订单ID
     * @param trackingNumber 物流跟踪号
     * @param location 位置信息
     * @param status 状态
     * @return 物流更新消息实例
     */
    default CrossBorderMessage createLogisticsUpdateMessage(
            String orderId,
            String trackingNumber,
            CrossBorderMessage.Location location,
            String status) {
        CrossBorderMessage message = createCrossBorderMessage(
                CrossBorderMessage.MessageType.LOGISTICS_UPDATE,
                orderId,
                trackingNumber);
        message.setCurrentLocation(location);
        message.setStatus(status);
        return message;
    }
    
    /**
     * 海关申报信息类
     */
    class CustomsDeclaration {
        private String tariffCode;        // 关税编码
        private String productName;       // 产品名称
        private double value;             // 价值
        private double weight;            // 重量
        private String originCountry;     // 原产国
        private String destinationCountry;// 目的国
        
        public CustomsDeclaration(
                String tariffCode,
                String productName,
                double value,
                double weight,
                String originCountry,
                String destinationCountry) {
            this.tariffCode = tariffCode;
            this.productName = productName;
            this.value = value;
            this.weight = weight;
            this.originCountry = originCountry;
            this.destinationCountry = destinationCountry;
        }
        
        public String getTariffCode() {
            return tariffCode;
        }
        
        public void setTariffCode(String tariffCode) {
            this.tariffCode = tariffCode;
        }
        
        public String getProductName() {
            return productName;
        }
        
        public void setProductName(String productName) {
            this.productName = productName;
        }
        
        public double getValue() {
            return value;
        }
        
        public void setValue(double value) {
            this.value = value;
        }
        
        public double getWeight() {
            return weight;
        }
        
        public void setWeight(double weight) {
            this.weight = weight;
        }
        
        public String getOriginCountry() {
            return originCountry;
        }
        
        public void setOriginCountry(String originCountry) {
            this.originCountry = originCountry;
        }
        
        public String getDestinationCountry() {
            return destinationCountry;
        }
        
        public void setDestinationCountry(String destinationCountry) {
            this.destinationCountry = destinationCountry;
        }
        
        @Override
        public String toString() {
            return String.format(
                    "{\"tariffCode\":\"%s\",\"productName\":\"%s\",\"value\":%f,\"weight\":%f,\"originCountry\":\"%s\",\"destinationCountry\":\"%s\"}",
                    tariffCode, productName, value, weight, originCountry, destinationCountry);
        }
    }
}