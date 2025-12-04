package com.finance.messaging.core.repository;

import com.finance.messaging.core.model.TradeMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 消息存储仓库接口
 */
@Repository
public interface MessageRepository extends JpaRepository<TradeMessage, String> {
    
    /**
     * 根据交易ID查询消息
     */
    Optional<TradeMessage> findByTradeId(String tradeId);
    
    /**
     * 根据消息状态查询消息列表
     */
    List<TradeMessage> findByStatus(String status);
    
    /**
     * 根据时间范围查询消息
     */
    List<TradeMessage> findByTradeTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查询特定时间戳之后的消息（用于防重放）
     */
    @Query("SELECT m FROM TradeMessage m WHERE m.timestamp > :timestamp")
    List<TradeMessage> findMessagesAfterTimestamp(@Param("timestamp") long timestamp);
    
    /**
     * 根据股票代码查询消息
     */
    List<TradeMessage> findByStockCode(String stockCode);
    
    /**
     * 根据买方ID查询消息
     */
    List<TradeMessage> findByBuyerId(String buyerId);
    
    /**
     * 根据卖方ID查询消息
     */
    List<TradeMessage> findBySellerId(String sellerId);
}