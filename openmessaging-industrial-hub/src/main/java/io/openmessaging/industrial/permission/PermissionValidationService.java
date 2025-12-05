package io.openmessaging.industrial.permission;

import io.openmessaging.industrial.message.SecurityLevel;
import io.openmessaging.industrial.message.SecureMessage;

/**
 * 权限校验服务类，负责检查跨部门数据访问权限
 */
public class PermissionValidationService {

    private final DepartmentPermissionManager permissionManager;

    /**
     * 构造函数
     * 
     * @param permissionManager 部门权限管理器
     */
    public PermissionValidationService(DepartmentPermissionManager permissionManager) {
        this.permissionManager = permissionManager;
    }

    /**
     * 校验跨部门数据访问权限
     * 
     * @param sourceDepartmentId 源部门ID（请求访问的部门）
     * @param targetDepartmentId 目标部门ID（数据所属的部门）
     * @param securityLevel 数据的安全级别
     * @return 权限校验结果
     */
    public PermissionValidationResult validatePermission(String sourceDepartmentId, 
                                                           String targetDepartmentId, 
                                                           SecurityLevel securityLevel) {
        PermissionValidationResult result = new PermissionValidationResult();
        result.setSourceDepartmentId(sourceDepartmentId);
        result.setTargetDepartmentId(targetDepartmentId);
        result.setSecurityLevel(securityLevel);

        try {
            // 检查基本参数
            if (sourceDepartmentId == null || sourceDepartmentId.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("源部门ID不能为空");
                result.setErrorCode("PERMISSION_001");
                return result;
            }

            if (targetDepartmentId == null || targetDepartmentId.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("目标部门ID不能为空");
                result.setErrorCode("PERMISSION_002");
                return result;
            }

            if (securityLevel == null) {
                result.setSuccess(false);
                result.setErrorMessage("安全级别不能为空");
                result.setErrorCode("PERMISSION_003");
                return result;
            }

            // 检查源部门是否等于目标部门（本部门访问不需要额外权限）
            if (sourceDepartmentId.equals(targetDepartmentId)) {
                result.setSuccess(true);
                result.setErrorMessage("本部门访问，权限通过");
                result.setErrorCode("PERMISSION_000");
                return result;
            }

            // 调用权限管理器检查跨部门权限
            boolean hasPermission = permissionManager.checkPermission(sourceDepartmentId, targetDepartmentId, securityLevel);

            if (hasPermission) {
                result.setSuccess(true);
                result.setErrorMessage("跨部门访问权限通过");
                result.setErrorCode("PERMISSION_000");
            } else {
                result.setSuccess(false);
                result.setErrorMessage("跨部门访问权限不足");
                result.setErrorCode("PERMISSION_004");
            }

        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("权限校验过程中发生异常：" + e.getMessage());
            result.setErrorCode("PERMISSION_999");
        }

        return result;
    }

    /**
     * 校验安全消息的访问权限
     * 
     * @param sourceDepartmentId 源部门ID（请求访问的部门）
     * @param secureMessage 安全消息
     * @return 权限校验结果
     */
    public PermissionValidationResult validateSecureMessagePermission(String sourceDepartmentId, 
                                                                         SecureMessage secureMessage) {
        if (secureMessage == null) {
            PermissionValidationResult result = new PermissionValidationResult();
            result.setSourceDepartmentId(sourceDepartmentId);
            result.setSuccess(false);
            result.setErrorMessage("安全消息不能为空");
            result.setErrorCode("PERMISSION_005");
            return result;
        }

        // 从安全消息中获取目标部门ID和安全级别
        String targetDepartmentId = secureMessage.getReceiverDepartmentId();
        SecurityLevel securityLevel = SecurityLevel.fromDescription(secureMessage.getSecurityLevel());

        return validatePermission(sourceDepartmentId, targetDepartmentId, securityLevel);
    }

    /**
     * 权限校验结果类
     */
    public static class PermissionValidationResult {
        private String sourceDepartmentId;
        private String targetDepartmentId;
        private SecurityLevel securityLevel;
        private boolean success;
        private String errorMessage;
        private String errorCode;
        private long validationTimestamp;

        public PermissionValidationResult() {
            this.validationTimestamp = System.currentTimeMillis();
        }

        // getter和setter方法
        public String getSourceDepartmentId() {
            return sourceDepartmentId;
        }

        public void setSourceDepartmentId(String sourceDepartmentId) {
            this.sourceDepartmentId = sourceDepartmentId;
        }

        public String getTargetDepartmentId() {
            return targetDepartmentId;
        }

        public void setTargetDepartmentId(String targetDepartmentId) {
            this.targetDepartmentId = targetDepartmentId;
        }

        public SecurityLevel getSecurityLevel() {
            return securityLevel;
        }

        public void setSecurityLevel(SecurityLevel securityLevel) {
            this.securityLevel = securityLevel;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public String getErrorCode() {
            return errorCode;
        }

        public void setErrorCode(String errorCode) {
            this.errorCode = errorCode;
        }

        public long getValidationTimestamp() {
            return validationTimestamp;
        }

        public void setValidationTimestamp(long validationTimestamp) {
            this.validationTimestamp = validationTimestamp;
        }

        @Override
        public String toString() {
            return "PermissionValidationResult{" +
                    "sourceDepartmentId='" + sourceDepartmentId + '\'' +
                    ", targetDepartmentId='" + targetDepartmentId + '\'' +
                    ", securityLevel='" + (securityLevel != null ? securityLevel.getDescription() : "null") + '\'' +
                    ", success=" + success +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", errorCode='" + errorCode + '\'' +
                    ", validationTimestamp=" + validationTimestamp +
                    '}';
        }
    }
}
