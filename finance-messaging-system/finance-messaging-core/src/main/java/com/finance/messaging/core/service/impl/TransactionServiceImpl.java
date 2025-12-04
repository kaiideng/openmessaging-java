package com.finance.messaging.core.service.impl;

import com.finance.messaging.core.constant.TradeType;
import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 事务服务实现类
 * 处理交易事务的核心逻辑
 */
@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {
    
    // 模拟账户余额存储
    private final Map<String, Double> accountBalances = new ConcurrentHashMap<>();
    
    // 模拟股票持仓存储
    private final Map<String, Map<String, Integer>> stockHoldings = new ConcurrentHashMap<>();
    
    @Override
    @Transactional
    public boolean processTransaction(TradeMessage message) {
        try {
            log.info("Processing transaction: {}", message.getTradeId());
            
            TradeType tradeType = TradeType.fromValue(message.getTradeType());
            
            switch (tradeType) {
                case BUY:
                    return processBuyTransaction(message);
                case SELL:
                    return processSellTransaction(message);
                case CANCEL:
                    return processCancelTransaction(message);
                case MODIFY:
                    return processModifyTransaction(message);
                case QUERY:
                    return processQueryTransaction(message);
                default:
                    log.error("Unsupported trade type: {}", tradeType);
                    return false;
            }
        } catch (Exception e) {
            log.error("Failed to process transaction {}: {}", message.getTradeId(), e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean rollbackTransaction(TradeMessage message) {
        try {
            log.info("Rolling back transaction: {}", message.getTradeId());
            
            TradeType tradeType = TradeType.fromValue(message.getTradeType());
            
            switch (tradeType) {
                case BUY:
                    return rollbackBuyTransaction(message);
                case SELL:
                    return rollbackSellTransaction(message);
                default:
                    log.error("Rollback not supported for trade type: {}", tradeType);
                    return false;
            }
        } catch (Exception e) {
            log.error("Failed to rollback transaction {}: {}", message.getTradeId(), e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean checkTransactionConsistency(String transactionId) {
        // 模拟跨节点事务一致性校验
        // 实际应用中应查询多个节点的事务状态
        log.info("Checking transaction consistency: {}", transactionId);
        return true; // 简化处理，默认返回成功
    }
    
    @Override
    public void recordTransactionLog(String transactionId, String status, String message) {
        log.info("Transaction log - ID: {}, Status: {}, Message: {}", transactionId, status, message);
        // 实际应用中应将事务日志持久化到数据库
    }
    
    /**
     * 处理买入交易
     */
    private boolean processBuyTransaction(TradeMessage message) {
        String buyerId = message.getBuyerId();
        String stockCode = message.getStockCode();
        int quantity = message.getQuantity();
        double amount = message.getAmount().doubleValue();
        
        // 检查买方余额
        double balance = accountBalances.getOrDefault(buyerId, 0.0);
        if (balance < amount) {
            log.error("Insufficient balance for buyer {}: required {}, available {}", 
                     buyerId, amount, balance);
            return false;
        }
        
        // 扣除买方余额
        accountBalances.put(buyerId, balance - amount);
        
        // 增加买方股票持仓
        Map<String, Integer> holdings = stockHoldings.computeIfAbsent(buyerId, k -> new ConcurrentHashMap<>());
        holdings.put(stockCode, holdings.getOrDefault(stockCode, 0) + quantity);
        
        log.info("Buy transaction completed: {} bought {} shares of {} for {}", 
                buyerId, quantity, stockCode, amount);
        
        recordTransactionLog(message.getTradeId(), "SUCCESS", "Buy transaction completed");
        return true;
    }
    
    /**
     * 处理卖出交易
     */
    private boolean processSellTransaction(TradeMessage message) {
        String sellerId = message.getSellerId();
        String stockCode = message.getStockCode();
        int quantity = message.getQuantity();
        double amount = message.getAmount().doubleValue();
        
        // 检查卖方股票持仓
        Map<String, Integer> holdings = stockHoldings.getOrDefault(sellerId, new ConcurrentHashMap<>());
        int availableQuantity = holdings.getOrDefault(stockCode, 0);
        
        if (availableQuantity < quantity) {
            log.error("Insufficient stock holdings for seller {}: required {}, available {}", 
                     sellerId, quantity, availableQuantity);
            return false;
        }
        
        // 扣除卖方股票持仓
        holdings.put(stockCode, availableQuantity - quantity);
        if (holdings.get(stockCode) == 0) {
            holdings.remove(stockCode);
        }
        
        // 增加卖方余额
        double balance = accountBalances.getOrDefault(sellerId, 0.0);
        accountBalances.put(sellerId, balance + amount);
        
        log.info("Sell transaction completed: {} sold {} shares of {} for {}", 
                sellerId, quantity, stockCode, amount);
        
        recordTransactionLog(message.getTradeId(), "SUCCESS", "Sell transaction completed");
        return true;
    }
    
    /**
     * 处理撤销交易
     */
    private boolean processCancelTransaction(TradeMessage message) {
        // 简化处理，直接返回成功
        log.info("Cancel transaction completed: {}", message.getTradeId());
        recordTransactionLog(message.getTradeId(), "SUCCESS", "Cancel transaction completed");
        return true;
    }
    
    /**
     * 处理修改交易
     */
    private boolean processModifyTransaction(TradeMessage message) {
        // 简化处理，直接返回成功
        log.info("Modify transaction completed: {}", message.getTradeId());
        recordTransactionLog(message.getTradeId(), "SUCCESS", "Modify transaction completed");
        return true;
    }
    
    /**
     * 处理查询交易
     */
    private boolean processQueryTransaction(TradeMessage message) {
        // 简化处理，直接返回成功
        log.info("Query transaction completed: {}", message.getTradeId());
        recordTransactionLog(message.getTradeId(), "SUCCESS", "Query transaction completed");
        return true;
    }
    
    /**
     * 回滚买入交易
     */
    private boolean rollbackBuyTransaction(TradeMessage message) {
        String buyerId = message.getBuyerId();
        String stockCode = message.getStockCode();
        int quantity = message.getQuantity();
        double amount = message.getAmount().doubleValue();
        
        // 恢复买方余额
        double balance = accountBalances.getOrDefault(buyerId, 0.0);
        accountBalances.put(buyerId, balance + amount);
        
        // 减少买方股票持仓
        Map<String, Integer> holdings = stockHoldings.getOrDefault(buyerId, new ConcurrentHashMap<>());
        int availableQuantity = holdings.getOrDefault(stockCode, 0);
        
        if (availableQuantity >= quantity) {
            holdings.put(stockCode, availableQuantity - quantity);
            if (holdings.get(stockCode) == 0) {
                holdings.remove(stockCode);
            }
        }
        
        log.info("Buy transaction rolled back: {} refunded {} for {} shares of {}", 
                buyerId, amount, quantity, stockCode);
        
        recordTransactionLog(message.getTradeId(), "ROLLBACKED", "Buy transaction rolled back");
        return true;
    }
    
    /**
     * 回滚卖出交易
     */
    private boolean rollbackSellTransaction(TradeMessage message) {
        String sellerId = message.getSellerId();
        String stockCode = message.getStockCode();
        int quantity = message.getQuantity();
        double amount = message.getAmount().doubleValue();
        
        // 扣除卖方余额
        double balance = accountBalances.getOrDefault(sellerId, 0.0);
        accountBalances.put(sellerId, balance - amount);
        
        // 恢复卖方股票持仓
        Map<String, Integer> holdings = stockHoldings.computeIfAbsent(sellerId, k -> new ConcurrentHashMap<>());
        holdings.put(stockCode, holdings.getOrDefault(stockCode, 0) + quantity);
        
        log.info("Sell transaction rolled back: {} returned {} shares of {} and refunded {}", 
                sellerId, quantity, stockCode, amount);
        
        recordTransactionLog(message.getTradeId(), "ROLLBACKED", "Sell transaction rolled back");
        return true;
    }
}