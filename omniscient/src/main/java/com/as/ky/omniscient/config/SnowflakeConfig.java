package com.as.ky.omniscient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
/**
 * @ClassName SnowflakeConfig
 * @Description TODO 自定义雪花ID算法配置
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Component
@ConfigurationProperties(prefix = "snowflake")
public class SnowflakeConfig {

    /**
     * 是否启用雪花算法
     */
    private boolean enabled = true;

    /**
     * 雪花算法起始时间戳（毫秒）
     * 建议设置为系统上线时间，默认为 2024-01-01 00:00:00
     */
    private long epoch = 1704067200000L;

    /**
     * 机器ID (0-1023)
     * 如果为-1，则自动生成
     */
    private long workerId = -1L;

    /**
     * 数据中心ID (0-31)，扩展版本使用
     */
    private long datacenterId = 0L;

    /**
     * 时钟回拨容忍时间（毫秒）
     * 默认容忍1000ms的回拨
     */
    private long maxClockBackwardMs = 1000L;

    /**
     * 时钟回拨时是否等待
     * true: 等待时钟追回
     * false: 直接抛出异常
     */
    private boolean waitOnClockBackward = true;

    /**
     * 是否使用扩展版本（包含数据中心ID）
     */
    private boolean extended = false;

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getEpoch() {
        return epoch;
    }

    public void setEpoch(long epoch) {
        this.epoch = epoch;
    }

    public long getWorkerId() {
        return workerId;
    }

    public void setWorkerId(long workerId) {
        this.workerId = workerId;
    }

    public long getDatacenterId() {
        return datacenterId;
    }

    public void setDatacenterId(long datacenterId) {
        this.datacenterId = datacenterId;
    }

    public long getMaxClockBackwardMs() {
        return maxClockBackwardMs;
    }

    public void setMaxClockBackwardMs(long maxClockBackwardMs) {
        this.maxClockBackwardMs = maxClockBackwardMs;
    }

    public boolean isWaitOnClockBackward() {
        return waitOnClockBackward;
    }

    public void setWaitOnClockBackward(boolean waitOnClockBackward) {
        this.waitOnClockBackward = waitOnClockBackward;
    }

    public boolean isExtended() {
        return extended;
    }

    public void setExtended(boolean extended) {
        this.extended = extended;
    }
}
