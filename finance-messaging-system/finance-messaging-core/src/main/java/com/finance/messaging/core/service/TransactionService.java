package com.finance.messaging.core.service;

import com.finance.messaging.core.model.TradeMessage;

/**
 * 事务服务接口
 * 定义事务处理和回滚的方法
 */
public interface TransactionService {
    
    /**
     * 处理交易事务
     */
    boolean processTransaction(TradeMessage message);
    
    /**
     * 回滚交易事务
     */
    boolean rollbackTransaction(TradeMessage message);
    
    /**
     * 校验跨节点事务一致性
     */
    boolean checkTransactionConsistency(String transactionId);
    
    /**
     * 记录事务日志
     */
    void recordTransactionLog(String transactionId, String status, String message);
}