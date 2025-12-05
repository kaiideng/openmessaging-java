package io.openmessaging.hub.audit.repository;

import io.openmessaging.hub.audit.entity.MessageTraceEntity;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * 消息流转轨迹Repository接口
 * 用于数据库操作
 */
public interface MessageTraceRepository extends JpaRepository<MessageTraceEntity, Long> {
    
    /**
     * 根据消息ID查询轨迹
     * @param messageId 消息ID
     * @return 消息轨迹列表
     */
    List<MessageTraceEntity> findByMessageId(String messageId);
    
    /**
     * 根据条件查询消息轨迹
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页信息
     * @return 消息轨迹分页列表
     */
    @Query("SELECT m FROM MessageTraceEntity m WHERE " +
            "(:messageId IS NULL OR m.messageId = :messageId) AND " +
            "(:userId IS NULL OR m.sourceUserId = :userId OR m.targetUserId = :userId) AND " +
            "(:departmentId IS NULL OR m.sourceDepartmentId = :departmentId OR m.targetDepartmentId = :departmentId) AND " +
            "(:action IS NULL OR m.action = :action) AND " +
            "(:securityLevel IS NULL OR m.securityLevel = :securityLevel) AND " +
            "(:startDate IS NULL OR m.timestamp >= :startDate) AND " +
            "(:endDate IS NULL OR m.timestamp <= :endDate)")
    Page<MessageTraceEntity> findByConditions(@Param("messageId") String messageId,
                                              @Param("userId") String userId,
                                              @Param("departmentId") String departmentId,
                                              @Param("action") String action,
                                              @Param("securityLevel") SecurityLevel securityLevel,
                                              @Param("startDate") Date startDate,
                                              @Param("endDate") Date endDate,
                                              Pageable pageable);
    
    /**
     * 根据条件统计消息轨迹数量
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 消息轨迹数量
     */
    @Query("SELECT COUNT(m) FROM MessageTraceEntity m WHERE " +
            "(:messageId IS NULL OR m.messageId = :messageId) AND " +
            "(:userId IS NULL OR m.sourceUserId = :userId OR m.targetUserId = :userId) AND " +
            "(:departmentId IS NULL OR m.sourceDepartmentId = :departmentId OR m.targetDepartmentId = :departmentId) AND " +
            "(:action IS NULL OR m.action = :action) AND " +
            "(:securityLevel IS NULL OR m.securityLevel = :securityLevel) AND " +
            "(:startDate IS NULL OR m.timestamp >= :startDate) AND " +
            "(:endDate IS NULL OR m.timestamp <= :endDate)")
    long countByConditions(@Param("messageId") String messageId,
                          @Param("userId") String userId,
                          @Param("departmentId") String departmentId,
                          @Param("action") String action,
                          @Param("securityLevel") SecurityLevel securityLevel,
                          @Param("startDate") Date startDate,
                          @Param("endDate") Date endDate);
}