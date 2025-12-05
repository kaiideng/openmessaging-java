package io.openmessaging.hub.core.service.impl;

import io.openmessaging.hub.core.model.Permission;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.core.service.PermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 权限管理服务实现类
 * 实现权限校验和管理的方法
 */
@Service
public class PermissionServiceImpl implements PermissionService {
    
    private static final Logger logger = LoggerFactory.getLogger(PermissionServiceImpl.class);
    
    // 权限存储（实际应用中应使用数据库）
    private final Map<String, Permission> permissionMap = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    
    @Override
    public boolean checkPermission(String userId, String targetId, String targetType, String action) {
        logger.debug("Checking permission for user: {}, target: {}, type: {}, action: {}", userId, targetId, targetType, action);
        
        // 查询用户的所有权限
        List<Permission> permissions = getUserPermissions(userId);
        
        // 检查是否有匹配的权限
        for (Permission permission : permissions) {
            if (targetId.equals(permission.getTargetId()) && targetType.equals(permission.getTargetType())) {
                if (permission.allowsAction(action)) {
                    logger.debug("Permission granted for user: {}, action: {}", userId, action);
                    return true;
                }
            }
        }
        
        logger.debug("Permission denied for user: {}, action: {}", userId, action);
        return false;
    }
    
    @Override
    public boolean checkSecurityLevelPermission(String userId, String targetId, String targetType, SecurityLevel securityLevel) {
        logger.debug("Checking security level permission for user: {}, target: {}, type: {}, level: {}", userId, targetId, targetType, securityLevel);
        
        // 查询用户的所有权限
        List<Permission> permissions = getUserPermissions(userId);
        
        // 检查是否有匹配的权限
        for (Permission permission : permissions) {
            if (targetId.equals(permission.getTargetId()) && targetType.equals(permission.getTargetType())) {
                if (permission.allowsSecurityLevel(securityLevel)) {
                    logger.debug("Security level permission granted for user: {}, level: {}", userId, securityLevel);
                    return true;
                }
            }
        }
        
        logger.debug("Security level permission denied for user: {}, level: {}", userId, securityLevel);
        return false;
    }
    
    @Override
    public List<Permission> getUserPermissions(String userId) {
        logger.debug("Getting permissions for user: {}", userId);
        
        List<Permission> permissions = new ArrayList<>();
        
        // 查询用户直接拥有的权限
        List<Permission> userPermissions = findPermissionsByTargetAndPrincipal(null, null, userId, "USER");
        permissions.addAll(userPermissions);
        
        // 查询用户所属部门拥有的权限（实际应用中需要获取用户所属部门）
        // 这里简化处理，假设用户所属部门ID为userId + "_dept"
        String departmentId = userId + "_dept";
        List<Permission> departmentPermissions = findPermissionsByTargetAndPrincipal(null, null, departmentId, "DEPARTMENT");
        permissions.addAll(departmentPermissions);
        
        logger.debug("Found {} permissions for user: {}", permissions.size(), userId);
        return permissions;
    }
    
    @Override
    public Permission addPermission(Permission permission) {
        logger.debug("Adding permission: {}", permission);
        
        // 生成唯一ID
        String id = "perm_" + idGenerator.getAndIncrement();
        permission.setId(id);
        
        // 存储权限
        permissionMap.put(id, permission);
        
        logger.debug("Permission added successfully: {}", id);
        return permission;
    }
    
    @Override
    public Permission updatePermission(Permission permission) {
        logger.debug("Updating permission: {}", permission);
        
        // 检查权限是否存在
        if (!permissionMap.containsKey(permission.getId())) {
            throw new IllegalArgumentException("Permission not found: " + permission.getId());
        }
        
        // 更新权限
        permissionMap.put(permission.getId(), permission);
        
        logger.debug("Permission updated successfully: {}", permission.getId());
        return permission;
    }
    
    @Override
    public void deletePermission(String permissionId) {
        logger.debug("Deleting permission: {}", permissionId);
        
        // 检查权限是否存在
        if (!permissionMap.containsKey(permissionId)) {
            throw new IllegalArgumentException("Permission not found: " + permissionId);
        }
        
        // 删除权限
        permissionMap.remove(permissionId);
        
        logger.debug("Permission deleted successfully: {}", permissionId);
    }
    
    @Override
    public List<Permission> findPermissionsByTargetAndPrincipal(String targetId, String targetType, String principalId, String principalType) {
        logger.debug("Finding permissions by target: {}, type: {}, principal: {}, type: {}", targetId, targetType, principalId, principalType);
        
        List<Permission> permissions = new ArrayList<>();
        
        for (Permission permission : permissionMap.values()) {
            boolean match = true;
            
            if (targetId != null && !targetId.equals(permission.getTargetId())) {
                match = false;
            }
            
            if (targetType != null && !targetType.equals(permission.getTargetType())) {
                match = false;
            }
            
            if (principalId != null && !principalId.equals(permission.getPrincipalId())) {
                match = false;
            }
            
            if (principalType != null && !principalType.equals(permission.getPrincipalType())) {
                match = false;
            }
            
            if (match) {
                permissions.add(permission);
            }
        }
        
        logger.debug("Found {} permissions", permissions.size());
        return permissions;
    }
}