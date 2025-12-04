package io.openmessaging.broker;

import io.openmessaging.KeyValue;
import io.openmessaging.ServiceLifecycle;

/**
 * 分布式消息代理核心接口
 * 提供消息的接收、存储、转发和管理功能
 */
public interface Broker extends ServiceLifecycle {

    /**
     * 获取Broker的属性配置
     *
     * @return 属性配置
     */
    KeyValue attributes();

    /**
     * 获取Broker的ID
     *
     * @return Broker的ID
     */
    String brokerId();

    /**
     * 获取Broker的地址
     *
     * @return Broker的地址
     */
    String brokerAddress();

    /**
     * 启动Broker服务
     */
    @Override
    void start();

    /**
     * 停止Broker服务
     */
    @Override
    void stop();

    /**
     * 暂停Broker服务
     */
    void pause();

    /**
     * 恢复Broker服务
     */
    void resume();

    /**
     * 获取Broker的状态
     *
     * @return Broker的状态
     */
    BrokerStatus status();

    /**
     * Broker的状态枚举
     */
    enum BrokerStatus {
        STARTING,  // 启动中
        STARTED,   // 已启动
        PAUSED,    // 已暂停
        STOPPING,  // 停止中
        STOPPED    // 已停止
    }
}
