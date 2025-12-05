package io.openmessaging.crossborder.compliance;

import io.openmessaging.crossborder.message.CrossBorderMessage;
import io.openmessaging.crossborder.message.CrossBorderMessageFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 海关合规校验器，用于检查跨境物流消息是否符合海关规定
 */
public class CustomsComplianceChecker {
    
    // 禁运品列表
    private static final Set<String> PROHIBITED_GOODS = new HashSet<>();
    
    // 关税编码正则表达式（示例：10位数字）
    private static final Pattern TARIFF_CODE_PATTERN = Pattern.compile("^\\d{10}$");
    
    static {
        // 初始化禁运品列表
        PROHIBITED_GOODS.add("武器");
        PROHIBITED_GOODS.add("弹药");
        PROHIBITED_GOODS.add("爆炸物");
        PROHIBITED_GOODS.add("毒品");
        PROHIBITED_GOODS.add("濒危动植物");
        PROHIBITED_GOODS.add("淫秽物品");
        PROHIBITED_GOODS.add("假冒伪劣产品");
        PROHIBITED_GOODS.add("危险化学品");
    }
    
    /**
     * 检查消息是否符合海关合规要求
     * @param message 跨境物流消息
     * @return 合规校验结果
     */
    public ComplianceResult checkCompliance(CrossBorderMessage message) {
        ComplianceResult result = new ComplianceResult();
        result.setMessageId(message.getMessageReceipt().toString());
        result.setOrderId(message.getOrderId());
        result.setTrackingNumber(message.getTrackingNumber());
        
        // 检查消息类型
        if (message.getMessageType() == CrossBorderMessage.MessageType.CUSTOMS_DECLARATION) {
            // 解析海关申报信息
            String customsDeclarationStr = message.getExtraProperties().get("customsDeclaration");
            if (customsDeclarationStr == null || customsDeclarationStr.isEmpty()) {
                result.addViolation("CUSTOMS_DECLARATION_MISSING", "海关申报信息缺失");
                result.setCompliant(false);
                return result;
            }
            
            try {
                // 简单解析JSON格式的申报信息
                CrossBorderMessageFactory.CustomsDeclaration declaration = parseCustomsDeclaration(customsDeclarationStr);
                
                // 校验关税编码
                if (!isValidTariffCode(declaration.getTariffCode())) {
                    result.addViolation("INVALID_TARIFF_CODE", "无效的关税编码: " + declaration.getTariffCode());
                }
                
                // 筛查禁运品
                if (isProhibitedGoods(declaration.getProductName())) {
                    result.addViolation("PROHIBITED_GOODS", "包含禁运品: " + declaration.getProductName());
                }
                
                // 校验货值
                if (declaration.getValue() <= 0) {
                    result.addViolation("INVALID_VALUE", "无效的货值: " + declaration.getValue());
                }
                
                // 校验重量
                if (declaration.getWeight() <= 0) {
                    result.addViolation("INVALID_WEIGHT", "无效的重量: " + declaration.getWeight());
                }
                
                // 校验原产国和目的国
                if (declaration.getOriginCountry() == null || declaration.getOriginCountry().isEmpty()) {
                    result.addViolation("MISSING_ORIGIN_COUNTRY", "原产国缺失");
                }
                
                if (declaration.getDestinationCountry() == null || declaration.getDestinationCountry().isEmpty()) {
                    result.addViolation("MISSING_DESTINATION_COUNTRY", "目的国缺失");
                }
                
            } catch (Exception e) {
                result.addViolation("INVALID_DECLARATION_FORMAT", "海关申报信息格式错误: " + e.getMessage());
            }
        }
        
        // 设置合规状态
        result.setCompliant(result.getViolations().isEmpty());
        return result;
    }
    
    /**
     * 校验关税编码是否有效
     * @param tariffCode 关税编码
     * @return 是否有效
     */
    private boolean isValidTariffCode(String tariffCode) {
        if (tariffCode == null || tariffCode.isEmpty()) {
            return false;
        }
        return TARIFF_CODE_PATTERN.matcher(tariffCode).matches();
    }
    
    /**
     * 检查产品是否为禁运品
     * @param productName 产品名称
     * @return 是否为禁运品
     */
    private boolean isProhibitedGoods(String productName) {
        if (productName == null || productName.isEmpty()) {
            return false;
        }
        
        String lowerCaseProductName = productName.toLowerCase();
        for (String prohibitedGood : PROHIBITED_GOODS) {
            if (lowerCaseProductName.contains(prohibitedGood.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 解析海关申报信息
     * @param customsDeclarationStr JSON格式的申报信息
     * @return 海关申报信息对象
     * @throws Exception 解析异常
     */
    private CrossBorderMessageFactory.CustomsDeclaration parseCustomsDeclaration(String customsDeclarationStr) throws Exception {
        // 简单解析JSON，实际项目中应该使用JSON库
        String cleanStr = customsDeclarationStr.replaceAll("[\\{\\}\"]", "");
        String[] pairs = cleanStr.split(",");
        
        String tariffCode = "";
        String productName = "";
        double value = 0.0;
        double weight = 0.0;
        String originCountry = "";
        String destinationCountry = "";
        
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String valueStr = keyValue[1].trim();
                
                switch (key) {
                    case "tariffCode":
                        tariffCode = valueStr;
                        break;
                    case "productName":
                        productName = valueStr;
                        break;
                    case "value":
                        value = Double.parseDouble(valueStr);
                        break;
                    case "weight":
                        weight = Double.parseDouble(valueStr);
                        break;
                    case "originCountry":
                        originCountry = valueStr;
                        break;
                    case "destinationCountry":
                        destinationCountry = valueStr;
                        break;
                }
            }
        }
        
        return new CrossBorderMessageFactory.CustomsDeclaration(
                tariffCode, productName, value, weight, originCountry, destinationCountry);
    }
    
    /**
     * 合规校验结果类
     */
    public static class ComplianceResult {
        private String messageId;
        private String orderId;
        private String trackingNumber;
        private boolean compliant;
        private Set<Violation> violations;
        
        public ComplianceResult() {
            this.violations = new HashSet<>();
        }
        
        public String getMessageId() {
            return messageId;
        }
        
        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }
        
        public String getOrderId() {
            return orderId;
        }
        
        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
        
        public String getTrackingNumber() {
            return trackingNumber;
        }
        
        public void setTrackingNumber(String trackingNumber) {
            this.trackingNumber = trackingNumber;
        }
        
        public boolean isCompliant() {
            return compliant;
        }
        
        public void setCompliant(boolean compliant) {
            this.compliant = compliant;
        }
        
        public Set<Violation> getViolations() {
            return violations;
        }
        
        public void addViolation(String code, String message) {
            this.violations.add(new Violation(code, message));
        }
        
        /**
         * 违规信息类
         */
        public static class Violation {
            private String code;
            private String message;
            
            public Violation(String code, String message) {
                this.code = code;
                this.message = message;
            }
            
            public String getCode() {
                return code;
            }
            
            public void setCode(String code) {
                this.code = code;
            }
            
            public String getMessage() {
                return message;
            }
            
            public void setMessage(String message) {
                this.message = message;
            }
        }
    }
}