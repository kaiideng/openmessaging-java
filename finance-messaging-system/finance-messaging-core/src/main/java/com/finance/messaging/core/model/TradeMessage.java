package com.finance.messaging.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易消息实体类
 * 封装金融交易相关信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 消息唯一标识
    private String messageId;
    
    // 交易ID
    private String tradeId;
    
    // 交易类型（如：BUY, SELL, CANCEL等）
    private String tradeType;
    
    // 股票代码
    private String stockCode;
    
    // 交易数量
    private int quantity;
    
    // 交易价格
    private BigDecimal price;
    
    // 交易金额
    private BigDecimal amount;
    
    // 买方ID
    private String buyerId;
    
    // 卖方ID
    private String sellerId;
    
    // 交易时间
    private LocalDateTime tradeTime;
    
    // 消息状态（PENDING, PROCESSING, SUCCESS, FAILED, ROLLBACKED）
    private String status;
    
    // 消息签名（用于防篡改）
    private String signature;
    
    // 时间戳（用于防重放）
    private long timestamp;
    
    // 版本号（用于幂等处理）
    private int version;
}