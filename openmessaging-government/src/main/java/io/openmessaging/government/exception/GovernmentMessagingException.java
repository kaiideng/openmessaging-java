/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.government.exception;

import io.openmessaging.OMSException;

/**
 * 政务消息交换平台异常基类
 * 所有政务消息相关的异常都应该继承自这个类
 */
public class GovernmentMessagingException extends OMSException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     *
     * @param errorCode 错误码
     * @param errorMessage 错误消息
     */
    public GovernmentMessagingException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    /**
     * 构造函数
     *
     * @param errorCode 错误码
     * @param errorMessage 错误消息
     * @param cause 根异常
     */
    public GovernmentMessagingException(String errorCode, String errorMessage, Throwable cause) {;
        super(errorCode, errorMessage, cause);
    }

    /**
     * 权限不足异常
     */
    public static class PermissionDeniedException extends GovernmentMessagingException {
        private static final long serialVersionUID = 1L;

        public PermissionDeniedException(String errorMessage) {
            super("PERMISSION_DENIED", errorMessage);
        }

        public PermissionDeniedException(String errorMessage, Throwable cause) {;
            super("PERMISSION_DENIED", errorMessage, cause);
        }
    }

    /**
     * 密级不匹配异常
     */
    public static class ClassificationMismatchException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public ClassificationMismatchException(String errorMessage) {;
            super("CLASSIFICATION_MISMATCH", errorMessage);
        }

        public ClassificationMismatchException(String errorMessage, Throwable cause) {;
            super("CLASSIFICATION_MISMATCH", errorMessage, cause);
        }
    }

    /**
     * 加密异常
     */
    public static class EncryptionException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public EncryptionException(String errorMessage) {;
            super("ENCRYPTION_ERROR", errorMessage);
        }

        public EncryptionException(String errorMessage, Throwable cause) {;
            super("ENCRYPTION_ERROR", errorMessage, cause);
        }
    }

    /**
     * 解密异常
     */
    public static class DecryptionException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public DecryptionException(String errorMessage) {;
            super("DECRYPTION_ERROR", errorMessage);
        }

        public DecryptionException(String errorMessage, Throwable cause) {;
            super("DECRYPTION_ERROR", errorMessage, cause);
        }
    }

    /**
     * 部门不存在异常
     */
    public static class DepartmentNotFoundException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public DepartmentNotFoundException(String errorMessage) {;
            super("DEPARTMENT_NOT_FOUND", errorMessage);
        }

        public DepartmentNotFoundException(String errorMessage, Throwable cause) {;
            super("DEPARTMENT_NOT_FOUND", errorMessage, cause);
        }
    }

    /**
     * 消息格式异常
     */
    public static class MessageFormatException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public MessageFormatException(String errorMessage) {;
            super("MESSAGE_FORMAT_ERROR", errorMessage);
        }

        public MessageFormatException(String errorMessage, Throwable cause) {;
            super("MESSAGE_FORMAT_ERROR", errorMessage, cause);
        }
    }

    /**
     * 消息大小超过限制异常
     */
    public static class MessageSizeExceededException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public MessageSizeExceededException(String errorMessage) {;
            super("MESSAGE_SIZE_EXCEEDED", errorMessage);
        }

        public MessageSizeExceededException(String errorMessage, Throwable cause) {;
            super("MESSAGE_SIZE_EXCEEDED", errorMessage, cause);
        }
    }

    /**
     * 审计日志异常
     */
    public static class AuditLogException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public AuditLogException(String errorMessage) {;
            super("AUDIT_LOG_ERROR", errorMessage);
        }

        public AuditLogException(String errorMessage, Throwable cause) {;
            super("AUDIT_LOG_ERROR", errorMessage, cause);
        }
    }

    /**
     * 配置异常
     */
    public static class ConfigurationException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public ConfigurationException(String errorMessage) {;
            super("CONFIGURATION_ERROR", errorMessage);
        }

        public ConfigurationException(String errorMessage, Throwable cause) {;
            super("CONFIGURATION_ERROR", errorMessage, cause);
        }
    }

    /**
     * 连接异常
     */
    public static class ConnectionException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public ConnectionException(String errorMessage) {;
            super("CONNECTION_ERROR", errorMessage);
        }

        public ConnectionException(String errorMessage, Throwable cause) {;
            super("CONNECTION_ERROR", errorMessage, cause);
        }
    }

    /**
     * 超时异常
     */
    public static class TimeoutException extends GovernmentMessagingException {;
        private static final long serialVersionUID = 1L;

        public TimeoutException(String errorMessage) {;
            super("TIMEOUT_ERROR", errorMessage);
        }

        public TimeoutException(String errorMessage, Throwable cause) {;
            super("TIMEOUT_ERROR", errorMessage, cause);
        }
    }
}