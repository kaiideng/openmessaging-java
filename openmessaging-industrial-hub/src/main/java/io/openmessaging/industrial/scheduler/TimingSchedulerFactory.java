package io.openmessaging.industrial.scheduler;

import io.openmessaging.industrial.scheduler.impl.InMemoryTimingScheduler;

/**
 * 时序调度引擎工厂类，用于获取时序调度引擎的实例
 */
public class TimingSchedulerFactory {

    private static final TimingScheduler INSTANCE = new InMemoryTimingScheduler();

    /**
     * 获取时序调度引擎的实例
     * 
     * @return 时序调度引擎的实例
     */
    public static TimingScheduler getInstance() {
        return INSTANCE;
    }

    /**
     * 根据指定的类型获取时序调度引擎的实例
     * 
     * @param type 时序调度引擎类型
     * @return 时序调度引擎的实例
     * @throws IllegalArgumentException 如果不支持指定的时序调度引擎类型
     */
    public static TimingScheduler getInstance(SchedulerType type) {
        switch (type) {
            case IN_MEMORY:
                return new InMemoryTimingScheduler();
            default:
                throw new IllegalArgumentException("Unsupported timing scheduler type: " + type);
        }
    }

    /**
     * 时序调度引擎类型枚举
     */
    public enum SchedulerType {
        IN_MEMORY,
        PERSISTENT
    }
}