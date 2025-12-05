package io.openmessaging.industrial.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 性能优化配置类，用于配置各种性能相关的参数
 */
public class PerformanceConfig {

    /**
     * 线程池配置
     */
    private static final int THREAD_POOL_CORE_SIZE = Runtime.getRuntime().availableProcessors() * 2;
    private static final int THREAD_POOL_MAX_SIZE = Runtime.getRuntime().availableProcessors() * 4;
    private static final long THREAD_POOL_KEEP_ALIVE_TIME = 60L;
    private static final int THREAD_POOL_QUEUE_CAPACITY = 10000;

    /**
     * 消息队列配置
     */
    private static final int MESSAGE_QUEUE_CAPACITY = 100000;
    private static final int MESSAGE_QUEUE_BATCH_SIZE = 100;
    private static final long MESSAGE_QUEUE_BATCH_DELAY = 10L;

    /**
     * 缓存配置
     */
    private static final int CACHE_MAX_SIZE = 10000;
    private static final long CACHE_EXPIRE_TIME = 600000L; // 10分钟

    /**
     * 网络配置
     */
    private static final int NETWORK_BUFFER_SIZE = 1024 * 1024; // 1MB
    private static final int NETWORK_MAX_CONNECTIONS = 10000;
    private static final int NETWORK_CONNECTION_TIMEOUT = 5000; // 5秒

    /**
     * 加密配置
     */
    private static final int ENCRYPTION_BUFFER_SIZE = 8192;

    /**
     * 获取优化后的线程池
     * @return 优化后的线程池
     */
    public static ExecutorService getOptimizedThreadPool() {
        // 使用ThreadPoolExecutor创建优化后的线程池
        return new ThreadPoolExecutor(
                THREAD_POOL_CORE_SIZE,
                THREAD_POOL_MAX_SIZE,
                THREAD_POOL_KEEP_ALIVE_TIME,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(THREAD_POOL_QUEUE_CAPACITY),
                new ThreadPoolExecutor.CallerRunsPolicy() // 当队列满时，直接在调用线程中执行任务
        );
    }

    /**
     * 获取优化后的缓存线程池
     * @return 优化后的缓存线程池
     */
    public static ExecutorService getOptimizedCachedThreadPool() {
        // 使用ThreadPoolExecutor创建优化后的缓存线程池
        return new ThreadPoolExecutor(
                0,
                THREAD_POOL_MAX_SIZE,
                THREAD_POOL_KEEP_ALIVE_TIME,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(THREAD_POOL_QUEUE_CAPACITY),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 获取优化后的单线程池
     * @return 优化后的单线程池
     */
    public static ExecutorService getOptimizedSingleThreadPool() {
        // 使用ThreadPoolExecutor创建优化后的单线程池
        return new ThreadPoolExecutor(
                1,
                1,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(THREAD_POOL_QUEUE_CAPACITY),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    // 以下是所有配置参数的getter方法

    public static int getThreadPoolCoreSize() {
        return THREAD_POOL_CORE_SIZE;
    }

    public static int getThreadPoolMaxSize() {
        return THREAD_POOL_MAX_SIZE;
    }

    public static long getThreadPoolKeepAliveTime() {
        return THREAD_POOL_KEEP_ALIVE_TIME;
    }

    public static int getThreadPoolQueueCapacity() {
        return THREAD_POOL_QUEUE_CAPACITY;
    }

    public static int getMessageQueueCapacity() {
        return MESSAGE_QUEUE_CAPACITY;
    }

    public static int getMessageQueueBatchSize() {
        return MESSAGE_QUEUE_BATCH_SIZE;
    }

    public static long getMessageQueueBatchDelay() {
        return MESSAGE_QUEUE_BATCH_DELAY;
    }

    public static int getCacheMaxSize() {
        return CACHE_MAX_SIZE;
    }

    public static long getCacheExpireTime() {
        return CACHE_EXPIRE_TIME;
    }

    public static int getNetworkBufferSize() {
        return NETWORK_BUFFER_SIZE;
    }

    public static int getNetworkMaxConnections() {
        return NETWORK_MAX_CONNECTIONS;
    }

    public static int getNetworkConnectionTimeout() {
        return NETWORK_CONNECTION_TIMEOUT;
    }

    public static int getEncryptionBufferSize() {
        return ENCRYPTION_BUFFER_SIZE;
    }
}
