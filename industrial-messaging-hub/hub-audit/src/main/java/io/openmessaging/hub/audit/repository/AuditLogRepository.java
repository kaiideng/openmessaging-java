package io.openmessaging.hub.audit.repository;

import io.openmessaging.hub.audit.entity.AuditLogEntity;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

/**
 * 审计日志Repository接口
 * 用于数据库操作
 */
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    
    /**
     * 根据条件查询审计日志
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页信息
     * @return 审计日志分页列表
     */
    @Query("SELECT a FROM AuditLogEntity a WHERE " +
            "(:userId IS NULL OR a.userId = :userId) AND " +
            "(:departmentId IS NULL OR a.departmentId = :departmentId) AND " +
            "(:action IS NULL OR a.action = :action) AND " +
            "(:securityLevel IS NULL OR a.securityLevel = :securityLevel) AND " +
            "(:startDate IS NULL OR a.timestamp >= :startDate) AND " +
            "(:endDate IS NULL OR a.timestamp <= :endDate)")
    Page<AuditLogEntity> findByConditions(@Param("userId") String userId,
                                          @Param("departmentId") String departmentId,
                                          @Param("action") String action,
                                          @Param("securityLevel") SecurityLevel securityLevel,
                                          @Param("startDate") Date startDate,
                                          @Param("endDate") Date endDate,
                                          Pageable pageable);
    
    /**
     * 根据条件统计审计日志数量
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 审计日志数量
     */
    @Query("SELECT COUNT(a) FROM AuditLogEntity a WHERE " +
            "(:userId IS NULL OR a.userId = :userId) AND " +
            "(:departmentId IS NULL OR a.departmentId = :departmentId) AND " +
            "(:action IS NULL OR a.action = :action) AND " +
            "(:securityLevel IS NULL OR a.securityLevel = :securityLevel) AND " +
            "(:startDate IS NULL OR a.timestamp >= :startDate) AND " +
            "(:endDate IS NULL OR a.timestamp <= :endDate)")
    long countByConditions(@Param("userId") String userId,
                          @Param("departmentId") String departmentId,
                          @Param("action") String action,
                          @Param("securityLevel") SecurityLevel securityLevel,
                          @Param("startDate") Date startDate,
                          @Param("endDate") Date endDate);
}