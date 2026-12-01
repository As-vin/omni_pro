package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysConfigDTO
 * @Description TODO 系统配置表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysConfigDTO extends BaseDTO {

    /**
     * 配置ID，主键（雪花算法）
     */
    private Long configId;

    /**
     * 配置键，唯一
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置类型：SYSTEM-系统，SECURITY-安全，NOTIFICATION-通知，WORKFLOW-流程
     */
    private String configType;

    /**
     * 配置描述
     */
    private String description;

    /**
     * 是否加密：0-否，1-是
     */
    private String isEncrypted;

    /**
     * 状态：0-禁用，1-启用
     */
    private String status;
}
