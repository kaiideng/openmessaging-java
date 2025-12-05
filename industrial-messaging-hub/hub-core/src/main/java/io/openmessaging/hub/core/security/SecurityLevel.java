package io.openmessaging.hub.core.security;

/**
 * 消息密级枚举类
 * 定义绝密、机密、秘密三个密级
 */
public enum SecurityLevel {
    /**
     * 绝密级：最高密级，仅限极少数人访问
     */
    TOP_SECRET("绝密", 3),
    
    /**
     * 机密级：较高密级，仅限特定部门访问
     */
    CONFIDENTIAL("机密", 2),
    
    /**
     * 秘密级：一般密级，仅限授权人员访问
     */
    SECRET("秘密", 1);
    
    private final String name;
    private final int level;
    
    SecurityLevel(String name, int level) {
        this.name = name;
        this.level = level;
    }
    
    public String getName() {
        return name;
    }
    
    public int getLevel() {
        return level;
    }
    
    /**
     * 根据密级名称获取枚举值
     * @param name 密级名称
     * @return 密级枚举值
     */
    public static SecurityLevel fromName(String name) {
        for (SecurityLevel level : SecurityLevel.values()) {
            if (level.name.equals(name)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid security level name: " + name);
    }
    
    /**
     * 根据密级级别获取枚举值
     * @param level 密级级别
     * @return 密级枚举值
     */
    public static SecurityLevel fromLevel(int level) {
        for (SecurityLevel securityLevel : SecurityLevel.values()) {
            if (securityLevel.level == level) {
                return securityLevel;
            }
        }
        throw new IllegalArgumentException("Invalid security level: " + level);
    }
}