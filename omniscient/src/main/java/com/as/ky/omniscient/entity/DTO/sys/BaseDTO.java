package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @ClassName BaseDTO
 * @Description TODO 基础DTO类，包含公共字段
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
public abstract class BaseDTO {

    /**
     * 创建人ID
     */
    private Long createUserId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 删除标识
     */
    private String delFlag;
}
