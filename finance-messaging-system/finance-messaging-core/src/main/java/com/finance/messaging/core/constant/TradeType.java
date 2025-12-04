package com.finance.messaging.core.constant;

/**
 * 交易类型枚举
 */
public enum TradeType {
    
    // 买入
    BUY("BUY"),
    
    // 卖出
    SELL("SELL"),
    
    // 撤销
    CANCEL("CANCEL"),
    
    // 修改
    MODIFY("MODIFY"),
    
    // 查询
    QUERY("QUERY");
    
    private final String value;
    
    TradeType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static TradeType fromValue(String value) {
        for (TradeType type : TradeType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid trade type: " + value);
    }
}