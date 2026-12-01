package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
/**
 * @ClassName DbSqlDTO
 * @Description TODO SQL配置表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DbSqlDTO extends BaseDTO {

    /**
     * SQL唯一标识
     */
    private String sqlId;

    /**
     * SQL描述
     */
    private String description;

    /**
     * SQL语句内容
     */
    private String sqlContent;

    /**
     * SQL类型: SELECT/UPDATE/INSERT/DELETE
     */
    private String sqlType;

    /**
     * 参数配置（JSON格式）
     */
    private String paramsConfig;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 备注
     */
    private String note;

    /**
     * 创建时间
     * 注意：这里重写了父类的createTime，因为表中字段名是created_time
     * 如果使用BaseDTO的createTime，需要确保字段映射正确
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     * 注意：这里重写了父类的updateTime，因为表中字段名是updated_time
     * 如果使用BaseDTO的updateTime，需要确保字段映射正确
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;
}
