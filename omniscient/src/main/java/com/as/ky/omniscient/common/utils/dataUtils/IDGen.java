package com.as.ky.omniscient.common.utils.dataUtils;

import com.as.ky.omniscient.config.SnowflakeConfig;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.security.SecureRandom;
import java.util.Enumeration;
import java.util.concurrent.atomic.AtomicLong;
/**
 * @ClassName IDGen
 * @Description TODO 雪花算法ID生成器
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Slf4j
@Component
public class IDGen {
    // ============ 标准版本配置 ============
    private static final long STANDARD_WORKER_ID_BITS = 10L;     // 机器ID位数
    private static final long STANDARD_SEQUENCE_BITS = 12L;      // 序列号位数
    private static final long STANDARD_MAX_WORKER_ID = (1L << STANDARD_WORKER_ID_BITS) - 1;  // 最大机器ID
    private static final long STANDARD_MAX_SEQUENCE = (1L << STANDARD_SEQUENCE_BITS) - 1;    // 最大序列号
    private static final long STANDARD_TIMESTAMP_SHIFT = STANDARD_WORKER_ID_BITS + STANDARD_SEQUENCE_BITS;
    private static final long STANDARD_WORKER_ID_SHIFT = STANDARD_SEQUENCE_BITS;

    // ============ 扩展版本配置 ============
    private static final long EXTENDED_DATACENTER_ID_BITS = 5L;  // 数据中心ID位数
    private static final long EXTENDED_WORKER_ID_BITS = 5L;      // 机器ID位数
    private static final long EXTENDED_SEQUENCE_BITS = 12L;      // 序列号位数
    private static final long EXTENDED_MAX_DATACENTER_ID = (1L << EXTENDED_DATACENTER_ID_BITS) - 1;
    private static final long EXTENDED_MAX_WORKER_ID = (1L << EXTENDED_WORKER_ID_BITS) - 1;
    private static final long EXTENDED_MAX_SEQUENCE = (1L << EXTENDED_SEQUENCE_BITS) - 1;
    private static final long EXTENDED_TIMESTAMP_SHIFT = EXTENDED_DATACENTER_ID_BITS + EXTENDED_WORKER_ID_BITS + EXTENDED_SEQUENCE_BITS;
    private static final long EXTENDED_DATACENTER_ID_SHIFT = EXTENDED_WORKER_ID_BITS + EXTENDED_SEQUENCE_BITS;
    private static final long EXTENDED_WORKER_ID_SHIFT = EXTENDED_SEQUENCE_BITS;

    private final SnowflakeConfig properties;
    private final long epoch;
    private final long workerId;
    private final long datacenterId;
    private final boolean extended;
    private final long maxWorkerId;
    private final long maxSequence;
    private final long timestampShift;
    private final long workerIdShift;
    private final long datacenterIdShift;
    private final long maxClockBackwardMs;
    private final boolean waitOnClockBackward;

    private final AtomicLong sequence = new AtomicLong(0L);
    private volatile long lastTimestamp = -1L;

    @Autowired
    public IDGen(SnowflakeConfig properties) {
        this.properties = properties;

        if (!properties.isEnabled()) {
            throw new IllegalStateException("Snowflake ID generator is disabled");
        }

        this.epoch = properties.getEpoch();
        this.extended = properties.isExtended();
        this.maxClockBackwardMs = properties.getMaxClockBackwardMs();
        this.waitOnClockBackward = properties.isWaitOnClockBackward();

        // 初始化ID配置
        if (extended) {
            // 扩展版本
            this.maxWorkerId = EXTENDED_MAX_WORKER_ID;
            this.maxSequence = EXTENDED_MAX_SEQUENCE;
            this.timestampShift = EXTENDED_TIMESTAMP_SHIFT;
            this.workerIdShift = EXTENDED_WORKER_ID_SHIFT;
            this.datacenterIdShift = EXTENDED_DATACENTER_ID_SHIFT;

            // 验证数据中心ID
            long dcId = properties.getDatacenterId();
            if (dcId < 0 || dcId > EXTENDED_MAX_DATACENTER_ID) {
                throw new IllegalArgumentException(
                        String.format("Datacenter ID must be between 0 and %d", EXTENDED_MAX_DATACENTER_ID));
            }
            this.datacenterId = dcId;

            // 获取或生成机器ID
            long wId = properties.getWorkerId();
            if (wId == -1L) {
                this.workerId = generateExtendedWorkerId();
            } else if (wId < 0 || wId > EXTENDED_MAX_WORKER_ID) {
                throw new IllegalArgumentException(
                        String.format("Worker ID must be between 0 and %d", EXTENDED_MAX_WORKER_ID));
            } else {
                this.workerId = wId;
            }

        } else {
            // 标准版本
            this.maxWorkerId = STANDARD_MAX_WORKER_ID;
            this.maxSequence = STANDARD_MAX_SEQUENCE;
            this.timestampShift = STANDARD_TIMESTAMP_SHIFT;
            this.workerIdShift = STANDARD_WORKER_ID_SHIFT;
            this.datacenterIdShift = 0; // 标准版本没有数据中心ID
            this.datacenterId = 0;

            // 获取或生成机器ID
            long wId = properties.getWorkerId();
            if (wId == -1L) {
                this.workerId = generateStandardWorkerId();
            } else if (wId < 0 || wId > STANDARD_MAX_WORKER_ID) {
                throw new IllegalArgumentException(
                        String.format("Worker ID must be between 0 and %d", STANDARD_MAX_WORKER_ID));
            } else {
                this.workerId = wId;
            }
        }
    }

    @PostConstruct
    public void init() {
        // 雪花ID生成器已初始化完成
        log.info("雪花ID生成器已初始化完成" + "  - 当前运行模式：" + (extended ? "扩展模式" : "标准模式"));
        // 工作ID：在分布式系统中，每个节点有唯一的工作ID，防止不同机器生成相同的ID，通常范围：0-31（5位）或 0-1023（10位）
        // 数据ID：用于标识不同的数据中心，在多数据中心部署时确保ID唯一
        log.info("工作ID：" + workerId + "  - 数据ID：" + datacenterId);
        // 自定义的起始时间戳
        log.info("起始时间戳：: " + epoch + " (" + formatEpochTime(epoch) + ")");
        log.info("最大时钟回拨容忍时间: " + maxClockBackwardMs + "ms" +
                "  - 遇到时钟回拨时是否等待: " + waitOnClockBackward);
    }

    /**
     * 生成唯一ID
     */
    public synchronized long nextId() {
        long currentTimestamp = getCurrentTimestamp();

        // 处理时钟回拨
        currentTimestamp = handleClockBackward(currentTimestamp);

        // 如果是同一毫秒内生成的
        if (currentTimestamp == lastTimestamp) {
            long sequenceNum = sequence.incrementAndGet() & maxSequence;

            // 序列号用完，等待下一毫秒
            if (sequenceNum == 0) {
                currentTimestamp = waitUntilNextMillis(lastTimestamp);
            }
            return generateId(currentTimestamp, sequenceNum);
        } else {
            // 新的毫秒，重置序列号
            sequence.set(0);
            lastTimestamp = currentTimestamp;
            return generateId(currentTimestamp, 0);
        }
    }

    /**
     * 生成ID
     */
    private long generateId(long timestamp, long sequenceNum) {
        long id = ((timestamp - epoch) << timestampShift);

        if (extended) {
            id |= (datacenterId << datacenterIdShift);
            id |= (workerId << workerIdShift);
        } else {
            id |= (workerId << workerIdShift);
        }

        id |= sequenceNum;
        return id;
    }

    /**
     * 处理时钟回拨
     */
    private long handleClockBackward(long currentTimestamp) {
        if (currentTimestamp < lastTimestamp) {
            long backwardOffset = lastTimestamp - currentTimestamp;

            // 如果回拨时间在容忍范围内且配置为等待
            if (backwardOffset <= maxClockBackwardMs && waitOnClockBackward) {
                // 等待时钟追上
                while (currentTimestamp < lastTimestamp) {
                    currentTimestamp = getCurrentTimestamp();
                }
                System.out.println(String.format("Clock backward detected and recovered. Offset: %dms", backwardOffset));
            } else {
                // 回拨时间过长，抛出异常
                throw new RuntimeException(
                        String.format("Clock moved backward. Refusing to generate ID for %d milliseconds", backwardOffset));
            }
        }
        return currentTimestamp;
    }

    /**
     * 等待直到下一毫秒
     */
    private long waitUntilNextMillis(long lastTimestamp) {
        long timestamp = getCurrentTimestamp();
        while (timestamp <= lastTimestamp) {
            timestamp = getCurrentTimestamp();
        }
        return timestamp;
    }

    /**
     * 获取当前时间戳
     */
    private long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 从ID中提取时间戳
     */
    public long extractTimestamp(long id) {
        return (id >> timestampShift) + epoch;
    }

    /**
     * 从ID中提取机器ID
     */
    public long extractWorkerId(long id) {
        if (extended) {
            return (id >> workerIdShift) & maxWorkerId;
        } else {
            return (id >> workerIdShift) & maxWorkerId;
        }
    }

    /**
     * 从ID中提取数据中心ID（仅扩展版本）
     */
    public long extractDatacenterId(long id) {
        if (!extended) {
            throw new IllegalStateException("Datacenter ID is only available in extended mode");
        }
        return (id >> datacenterIdShift) & EXTENDED_MAX_DATACENTER_ID;
    }

    /**
     * 从ID中提取序列号
     */
    public long extractSequence(long id) {
        if (extended) {
            return id & EXTENDED_MAX_SEQUENCE;
        } else {
            return id & maxSequence;
        }
    }

    /**
     * 生成标准版本的机器ID
     */
    private long generateStandardWorkerId() {
        try {
            // 尝试获取本机IP地址的最后一段作为workerId的基础
            InetAddress localhost = InetAddress.getLocalHost();
            byte[] ip = localhost.getAddress();
            long ipBasedId = (ip[3] & 0xFF) % (STANDARD_MAX_WORKER_ID + 1);

            // 结合进程ID
            long processId = getProcessId();
            long combinedId = (ipBasedId + processId) % (STANDARD_MAX_WORKER_ID + 1);

            System.out.println("Generated standard worker ID: " + combinedId +
                    " (based on IP: " + localhost.getHostAddress() +
                    ", PID: " + processId + ")");
            return combinedId;
        } catch (Exception e) {
            System.err.println("Failed to generate worker ID from IP, using random: " + e.getMessage());
            return new SecureRandom().nextInt((int) STANDARD_MAX_WORKER_ID);
        }
    }

    /**
     * 生成扩展版本的机器ID
     */
    private long generateExtendedWorkerId() {
        try {
            // 使用MAC地址生成更稳定的workerId
            long macBasedId = generateMachineId() % (EXTENDED_MAX_WORKER_ID + 1);

            System.out.println("Generated extended worker ID: " + macBasedId + " (based on MAC address)");
            return macBasedId;
        } catch (Exception e) {
            System.err.println("Failed to generate extended worker ID, using random: " + e.getMessage());
            return new SecureRandom().nextInt((int) EXTENDED_MAX_WORKER_ID);
        }
    }

    /**
     * 基于MAC地址生成机器ID
     */
    private long generateMachineId() {
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                if (!networkInterface.isLoopback() && networkInterface.isUp()) {
                    byte[] mac = networkInterface.getHardwareAddress();
                    if (mac != null) {
                        long hash = 0L;
                        for (byte b : mac) {
                            hash = 31 * hash + (b & 0xFF);
                        }
                        return Math.abs(hash);
                    }
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return new SecureRandom().nextInt((int) EXTENDED_MAX_WORKER_ID);
    }

    /**
     * 获取进程ID
     */
    private long getProcessId() {
        try {
            String processName = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
            if (processName.contains("@")) {
                return Long.parseLong(processName.substring(0, processName.indexOf('@')));
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return Thread.currentThread().getId();
    }

    /**
     * 批量生成ID
     */
    public synchronized long[] nextIds(int count) {
        if (count <= 0 || count > 10000) {
            throw new IllegalArgumentException("Count must be between 1 and 10000");
        }

        long[] ids = new long[count];
        for (int i = 0; i < count; i++) {
            ids[i] = nextId();
        }
        return ids;
    }

    /**
     * 格式化时间戳为可读格式
     */
    private String formatEpochTime(long timestamp) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(timestamp));
    }

    /**
     * 获取当前序列号（用于监控）
     */
    public long getCurrentSequence() {
        return sequence.get();
    }

    /**
     * 获取配置信息
     */
    public String getConfigInfo() {
        return String.format(
                "Snowflake Config [mode=%s, epoch=%s, workerId=%d, datacenterId=%d, maxBackward=%dms]",
                extended ? "Extended" : "Standard",
                formatEpochTime(epoch),
                workerId,
                datacenterId,
                maxClockBackwardMs
        );
    }

    /**
     * 解析ID信息
     */
    public IdInfo parseId(long id) {
        return new IdInfo(
                id,
                extractTimestamp(id),
                extractWorkerId(id),
                extractSequence(id)
        );
    }

    /**
     * ID信息类
     */
    public static class IdInfo {
        private final long id;
        private final long timestamp;
        private final long workerId;
        private final long sequence;

        public IdInfo(long id, long timestamp, long workerId, long sequence) {
            this.id = id;
            this.timestamp = timestamp;
            this.workerId = workerId;
            this.sequence = sequence;
        }

        // Getters
        public long getId() { return id; }
        public long getTimestamp() { return timestamp; }
        public long getWorkerId() { return workerId; }
        public long getSequence() { return sequence; }

        @Override
        public String toString() {
            return String.format(
                    "ID: %d, Timestamp: %d (%s), WorkerId: %d, Sequence: %d",
                    id,
                    timestamp,
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS")
                            .format(new java.util.Date(timestamp)),
                    workerId,
                    sequence
            );
        }
    }

}
