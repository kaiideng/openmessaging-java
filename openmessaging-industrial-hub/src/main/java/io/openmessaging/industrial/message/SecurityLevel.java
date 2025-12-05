package io.openmessaging.industrial.message;

/**
 * 消息安全级别枚举类
 */
public enum SecurityLevel {

    /**
     * 绝密级别
     */
    TOP_SECRET("TS", "绝密"),

    /**
     * 机密级别
     */
    SECRET("S", "机密"),

    /**
     * 秘密级别
     */
    CONFIDENTIAL("C", "秘密");

    private final String code;
    private final String description;

    /**
     * 构造函数
     * 
     * @param code 安全级别代码
     * @param description 安全级别描述
     */
    SecurityLevel(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 获取安全级别代码
     * 
     * @return 安全级别代码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取安全级别描述
     * 
     * @return 安全级别描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取安全级别枚举
     * 
     * @param code 安全级别代码
     * @return 安全级别枚举，如果找不到则返回null
     */
    public static SecurityLevel fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }

        for (SecurityLevel level : values()) {
            if (level.code.equalsIgnoreCase(code)) {
                return level;
            }
        }

        return null;
    }

    /**
     * 根据描述获取安全级别枚举
     * 
     * @param description 安全级别描述
     * @return 安全级别枚举，如果找不到则返回null
     */
    public static SecurityLevel fromDescription(String description) {
        if (description == null || description.isEmpty()) {
            return null;
        }

        for (SecurityLevel level : values()) {
            if (level.description.equalsIgnoreCase(description)) {
                return level;
            }
        }

        return null;
    }
}
