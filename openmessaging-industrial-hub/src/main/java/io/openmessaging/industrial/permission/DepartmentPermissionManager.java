package io.openmessaging.industrial.permission;

import io.openmessaging.industrial.message.SecurityLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 部门权限管理类，用于存储和管理部门之间的访问权限
 */
public class DepartmentPermissionManager {

    /**
     * 权限映射：存储源部门到目标部门的权限映射
     * 结构：sourceDepartmentId -> (targetDepartmentId -> PermissionConfig)
     */
    private final Map<String, Map<String, PermissionConfig>> permissionMap;

    /**
     * 构造函数
     */
    public DepartmentPermissionManager() {
        this.permissionMap = new ConcurrentHashMap<>();
        // 初始化一些默认的权限配置（实际项目中应该从数据库或配置文件加载）
        initializeDefaultPermissions();
    }

    /**
     * 初始化默认的权限配置
     */
    private void initializeDefaultPermissions() {
        // 部门A可以访问部门B的秘密级和机密级消息
        addPermission("dept_a", "dept_b", SecurityLevel.CONFIDENTIAL, true);
        addPermission("dept_a", "dept_b", SecurityLevel.SECRET, true);
        addPermission("dept_a", "dept_b", SecurityLevel.TOP_SECRET, false);

        // 部门B可以访问部门A的秘密级消息
        addPermission("dept_b", "dept_a", SecurityLevel.CONFIDENTIAL, true);
        addPermission("dept_b", "dept_a", SecurityLevel.SECRET, false);
        addPermission("dept_b", "dept_a", SecurityLevel.TOP_SECRET, false);

        // 部门C可以访问所有部门的秘密级消息
        addPermission("dept_c", "dept_a", SecurityLevel.CONFIDENTIAL, true);
        addPermission("dept_c", "dept_b", SecurityLevel.CONFIDENTIAL, true);
        addPermission("dept_c", "dept_a", SecurityLevel.SECRET, false);
        addPermission("dept_c", "dept_b", SecurityLevel.SECRET, false);
        addPermission("dept_c", "dept_a", SecurityLevel.TOP_SECRET, false);
        addPermission("dept_c", "dept_b", SecurityLevel.TOP_SECRET, false);
    }

    /**
     * 添加部门之间的访问权限
     * 
     * @param sourceDepartmentId 源部门ID
     * @param targetDepartmentId 目标部门ID
     * @param securityLevel 安全级别
     * @param allowed 是否允许访问
     */
    public void addPermission(String sourceDepartmentId, String targetDepartmentId, 
                               SecurityLevel securityLevel, boolean allowed) {
        if (sourceDepartmentId == null || sourceDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("源部门ID不能为空");
        }

        if (targetDepartmentId == null || targetDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("目标部门ID不能为空");
        }

        if (securityLevel == null) {
            throw new IllegalArgumentException("安全级别不能为空");
        }

        // 获取源部门的权限映射，如果不存在则创建
        Map<String, PermissionConfig> targetPermissionMap = permissionMap.getOrDefault(sourceDepartmentId, new ConcurrentHashMap<>());

        // 获取目标部门的权限配置，如果不存在则创建
        PermissionConfig permissionConfig = targetPermissionMap.getOrDefault(targetDepartmentId, new PermissionConfig());

        // 设置对应安全级别的权限
        permissionConfig.setPermission(securityLevel, allowed);

        // 更新目标部门的权限配置
        targetPermissionMap.put(targetDepartmentId, permissionConfig);

        // 更新源部门的权限映射
        permissionMap.put(sourceDepartmentId, targetPermissionMap);
    }

    /**
     * 检查部门之间的访问权限
     * 
     * @param sourceDepartmentId 源部门ID
     * @param targetDepartmentId 目标部门ID
     * @param securityLevel 安全级别
     * @return 如果允许访问则返回true，否则返回false
     */
    public boolean checkPermission(String sourceDepartmentId, String targetDepartmentId, 
                                     SecurityLevel securityLevel) {
        if (sourceDepartmentId == null || sourceDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("源部门ID不能为空");
        }

        if (targetDepartmentId == null || targetDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("目标部门ID不能为空");
        }

        if (securityLevel == null) {
            throw new IllegalArgumentException("安全级别不能为空");
        }

        // 获取源部门的权限映射
        Map<String, PermissionConfig> targetPermissionMap = permissionMap.get(sourceDepartmentId);
        if (targetPermissionMap == null) {
            // 源部门没有任何权限配置，默认拒绝访问
            return false;
        }

        // 获取目标部门的权限配置
        PermissionConfig permissionConfig = targetPermissionMap.get(targetDepartmentId);
        if (permissionConfig == null) {
            // 源部门到目标部门没有权限配置，默认拒绝访问
            return false;
        }

        // 检查对应安全级别的权限
        return permissionConfig.getPermission(securityLevel);
    }

    /**
     * 移除部门之间的访问权限
     * 
     * @param sourceDepartmentId 源部门ID
     * @param targetDepartmentId 目标部门ID
     */
    public void removePermission(String sourceDepartmentId, String targetDepartmentId) {
        if (sourceDepartmentId == null || sourceDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("源部门ID不能为空");
        }

        if (targetDepartmentId == null || targetDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("目标部门ID不能为空");
        }

        // 获取源部门的权限映射
        Map<String, PermissionConfig> targetPermissionMap = permissionMap.get(sourceDepartmentId);
        if (targetPermissionMap != null) {
            // 移除目标部门的权限配置
            targetPermissionMap.remove(targetDepartmentId);

            // 如果源部门的权限映射为空，则移除该源部门的映射
            if (targetPermissionMap.isEmpty()) {
                permissionMap.remove(sourceDepartmentId);
            } else {
                // 否则更新源部门的权限映射
                permissionMap.put(sourceDepartmentId, targetPermissionMap);
            }
        }
    }

    /**
     * 获取源部门可以访问的所有目标部门ID
     * 
     * @param sourceDepartmentId 源部门ID
     * @return 源部门可以访问的所有目标部门ID的集合
     */
    public Set<String> getAccessibleTargetDepartments(String sourceDepartmentId) {
        if (sourceDepartmentId == null || sourceDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("源部门ID不能为空");
        }

        // 获取源部门的权限映射
        Map<String, PermissionConfig> targetPermissionMap = permissionMap.get(sourceDepartmentId);
        if (targetPermissionMap == null) {
            // 源部门没有任何权限配置，返回空集合
            return ConcurrentHashMap.newKeySet();
        }

        // 返回目标部门ID的集合
        return targetPermissionMap.keySet();
    }

    /**
     * 权限配置内部类
     */
    private static class PermissionConfig {
        private final Map<SecurityLevel, Boolean> securityLevelPermissionMap;

        public PermissionConfig() {
            this.securityLevelPermissionMap = new ConcurrentHashMap<>();
            // 默认所有安全级别都不允许访问
            for (SecurityLevel level : SecurityLevel.values()) {
                securityLevelPermissionMap.put(level, false);
            }
        }

        /**
         * 设置对应安全级别的权限
         * 
         * @param securityLevel 安全级别
         * @param allowed 是否允许访问
         */
        public void setPermission(SecurityLevel securityLevel, boolean allowed) {
            if (securityLevel == null) {
                throw new IllegalArgumentException("安全级别不能为空");
            }

            securityLevelPermissionMap.put(securityLevel, allowed);
        }

        /**
         * 获取对应安全级别的权限
         * 
         * @param securityLevel 安全级别
         * @return 如果允许访问则返回true，否则返回false
         */
        public boolean getPermission(SecurityLevel securityLevel) {
            if (securityLevel == null) {
                throw new IllegalArgumentException("安全级别不能为空");
            }

            Boolean allowed = securityLevelPermissionMap.get(securityLevel);
            return allowed != null && allowed;
        }
    }
}
