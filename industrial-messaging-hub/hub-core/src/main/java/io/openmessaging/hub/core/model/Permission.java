package io.openmessaging.hub.core.model;

import io.openmessaging.hub.core.security.SecurityLevel;

/**
 * 权限类
 * 用于表示用户或部门的访问权限
 */
public class Permission {
    
    private String id;
    private String targetId; // 目标资源ID（如队列、主题等）
    private String targetType; // 目标资源类型（如QUEUE、TOPIC等）
    private String principalId; // 主体ID（用户或部门ID）
    private String principalType; // 主体类型（如USER、DEPARTMENT等）
    private SecurityLevel securityLevel; // 允许访问的最高密级
    private String actions; // 允许的操作（如SEND、RECEIVE等，逗号分隔）
    
    public Permission() {}
    
    public Permission(String id, String targetId, String targetType, String principalId, String principalType, SecurityLevel securityLevel, String actions) {
        this.id = id;
        this.targetId = targetId;
        this.targetType = targetType;
        this.principalId = principalId;
        this.principalType = principalType;
        this.securityLevel = securityLevel;
        this.actions = actions;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTargetId() {
        return targetId;
    }
    
    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }
    
    public String getTargetType() {
        return targetType;
    }
    
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
    
    public String getPrincipalId() {
        return principalId;
    }
    
    public void setPrincipalId(String principalId) {
        this.principalId = principalId;
    }
    
    public String getPrincipalType() {
        return principalType;
    }
    
    public void setPrincipalType(String principalType) {
        this.principalType = principalType;
    }
    
    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }
    
    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }
    
    public String getActions() {
        return actions;
    }
    
    public void setActions(String actions) {
        this.actions = actions;
    }
    
    /**
     * 检查是否允许执行指定操作
     * @param action 操作类型
     * @return 是否允许
     */
    public boolean allowsAction(String action) {
        if (actions == null || actions.isEmpty()) {
            return false;
        }
        String[] allowedActions = actions.split(",");
        for (String allowedAction : allowedActions) {
            if (allowedAction.trim().equalsIgnoreCase(action)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 检查是否允许访问指定密级的消息
     * @param messageSecurityLevel 消息密级
     * @return 是否允许
     */
    public boolean allowsSecurityLevel(SecurityLevel messageSecurityLevel) {
        if (securityLevel == null || messageSecurityLevel == null) {
            return false;
        }
        return messageSecurityLevel.getLevel() <= securityLevel.getLevel();
    }
    
    @Override
    public String toString() {
        return "Permission{" +
                "id='" + id + '\'' +
                ", targetId='" + targetId + '\'' +
                ", targetType='" + targetType + '\'' +
                ", principalId='" + principalId + '\'' +
                ", principalType='" + principalType + '\'' +
                ", securityLevel=" + securityLevel +
                ", actions='" + actions + '\'' +
                '}';
    }
}