package io.openmessaging.industrial.scheduler;

import io.openmessaging.message.Message;

import java.util.List;
import java.util.Map;

/**
 * 设备消息按生产流程的时序调度引擎接口
 */
public interface TimingScheduler {

    /**
     * 注册生产流程调度配置
     * 
     * @param schedule 生产流程调度配置
     */
    void registerSchedule(ProductionSchedule schedule);

    /**
     * 注销生产流程调度配置
     * 
     * @param scheduleId 生产流程调度配置ID
     */
    void unregisterSchedule(String scheduleId);

    /**
     * 获取所有注册的生产流程调度配置
     * 
     * @return 生产流程调度配置列表
     */
    List<ProductionSchedule> getAllSchedules();

    /**
     * 获取指定ID的生产流程调度配置
     * 
     * @param scheduleId 生产流程调度配置ID
     * @return 生产流程调度配置，如果不存在则返回null
     */
    ProductionSchedule getScheduleById(String scheduleId);

    /**
     * 启动生产流程调度
     * 
     * @param scheduleId 生产流程调度配置ID
     */
    void startSchedule(String scheduleId);

    /**
     * 暂停生产流程调度
     * 
     * @param scheduleId 生产流程调度配置ID
     */
    void pauseSchedule(String scheduleId);

    /**
     * 停止生产流程调度
     * 
     * @param scheduleId 生产流程调度配置ID
     */
    void stopSchedule(String scheduleId);

    /**
     * 获取生产流程调度的状态
     * 
     * @param scheduleId 生产流程调度配置ID
     * @return 生产流程调度的状态
     */
    ScheduleStatus getScheduleStatus(String scheduleId);

    /**
     * 提交设备消息到时序调度引擎
     * 
     * @param message 设备消息
     * @param scheduleId 生产流程调度配置ID
     * @param stepId 生产流程步骤ID
     */
    void submitMessage(Message message, String scheduleId, String stepId);

    /**
     * 获取生产流程调度的进度信息
     * 
     * @param scheduleId 生产流程调度配置ID
     * @return 生产流程调度的进度信息
     */
    ScheduleProgress getScheduleProgress(String scheduleId);

    /**
     * 生产流程调度状态枚举
     */
    enum ScheduleStatus {
        REGISTERED,
        RUNNING,
        PAUSED,
        STOPPED,
        COMPLETED,
        ERROR
    }

    /**
     * 生产流程调度进度信息类
     */
    class ScheduleProgress {
        private String scheduleId;
        private ScheduleStatus status;
        private int totalSteps;
        private int completedSteps;
        private long startTimeMs;
        private long currentStepStartTimeMs;
        private long estimatedRemainingTimeMs;
        private Map<String, Object> stepProgresses;

        // Getters and Setters
        public String getScheduleId() {
            return scheduleId;
        }

        public void setScheduleId(String scheduleId) {
            this.scheduleId = scheduleId;
        }

        public ScheduleStatus getStatus() {
            return status;
        }

        public void setStatus(ScheduleStatus status) {
            this.status = status;
        }

        public int getTotalSteps() {
            return totalSteps;
        }

        public void setTotalSteps(int totalSteps) {
            this.totalSteps = totalSteps;
        }

        public int getCompletedSteps() {
            return completedSteps;
        }

        public void setCompletedSteps(int completedSteps) {
            this.completedSteps = completedSteps;
        }

        public long getStartTimeMs() {
            return startTimeMs;
        }

        public void setStartTimeMs(long startTimeMs) {
            this.startTimeMs = startTimeMs;
        }

        public long getCurrentStepStartTimeMs() {
            return currentStepStartTimeMs;
        }

        public void setCurrentStepStartTimeMs(long currentStepStartTimeMs) {
            this.currentStepStartTimeMs = currentStepStartTimeMs;
        }

        public long getEstimatedRemainingTimeMs() {
            return estimatedRemainingTimeMs;
        }

        public void setEstimatedRemainingTimeMs(long estimatedRemainingTimeMs) {
            this.estimatedRemainingTimeMs = estimatedRemainingTimeMs;
        }

        public Map<String, Object> getStepProgresses() {
            return stepProgresses;
        }

        public void setStepProgresses(Map<String, Object> stepProgresses) {
            this.stepProgresses = stepProgresses;
        }
    }
}