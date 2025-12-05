package io.openmessaging.hub.core.service;

import io.openmessaging.hub.core.model.Permission;
import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.List;

/**
 * 权限管理服务接口
 * 定义权限校验和管理的方法
 */
public interface PermissionService {
    
    /**
     * 检查用户是否有权限执行指定操作
     * @param userId 用户ID
     * @param targetId 目标资源ID
     * @param targetType 目标资源类型
     * @param action 操作类型
     * @return 是否有权限
     */
    boolean checkPermission(String userId, String targetId, String targetType, String action);
    
    /**
     * 检查用户是否有权限访问指定密级的消息
     * @param userId 用户ID
     * @param targetId 目标资源ID
     * @param targetType 目标资源类型
     * @param securityLevel 消息密级
     * @return 是否有权限
     */
    boolean checkSecurityLevelPermission(String userId, String targetId, String targetType, SecurityLevel securityLevel);
    
    /**
     * 获取用户的所有权限
     * @param userId 用户ID
     * @return 权限列表
     */
    List<Permission> getUserPermissions(String userId);
    
    /**
     * 添加权限
     * @param permission 权限信息
     * @return 添加后的权限
     */
    Permission addPermission(Permission permission);
    
    /**
     * 更新权限
     * @param permission 权限信息
     * @return 更新后的权限
     */
    Permission updatePermission(Permission permission);
    
    /**
     * 删除权限
     * @param permissionId 权限ID
     */
    void deletePermission(String permissionId);
    
    /**
     * 根据目标资源和主体查询权限
     * @param targetId 目标资源ID
     * @param targetType 目标资源类型
     * @param principalId 主体ID
     * @param principalType 主体类型
     * @return 权限列表
     */
    List<Permission> findPermissionsByTargetAndPrincipal(String targetId, String targetType, String principalId, String principalType);
}