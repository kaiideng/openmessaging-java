package com.finance.messaging.api.controller;

import com.finance.messaging.core.service.TransactionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 事务API控制器
 * 提供事务相关的REST接口
 */
@Slf4j
@RestController
@RequestMapping("/api/transactions")
@Api(tags = "事务管理", description = "事务处理和一致性校验等操作")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping("/{transactionId}/consistency")
    @ApiOperation(value = "校验事务一致性", notes = "校验跨节点事务的一致性")
    public ResponseEntity<String> checkTransactionConsistency(
            @ApiParam(value = "事务ID", required = true) @PathVariable String transactionId) {
        try {
            boolean consistent = transactionService.checkTransactionConsistency(transactionId);
            if (consistent) {
                return ResponseEntity.ok("{\"status\": \"success\", \"message\": \"Transaction is consistent\"}");
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("{\"status\": \"error\", \"message\": \"Transaction is inconsistent\"}");
            }
        } catch (Exception e) {
            log.error("Failed to check transaction consistency: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/{transactionId}/log")
    @ApiOperation(value = "记录事务日志", notes = "记录事务的执行日志")
    public ResponseEntity<String> recordTransactionLog(
            @ApiParam(value = "事务ID", required = true) @PathVariable String transactionId,
            @ApiParam(value = "事务状态", required = true) @RequestParam String status,
            @ApiParam(value = "日志消息", required = true) @RequestParam String message) {
        try {
            transactionService.recordTransactionLog(transactionId, status, message);
            return ResponseEntity.ok("{\"status\": \"success\", \"message\": \"Transaction log recorded successfully\"}");
        } catch (Exception e) {
            log.error("Failed to record transaction log: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
}