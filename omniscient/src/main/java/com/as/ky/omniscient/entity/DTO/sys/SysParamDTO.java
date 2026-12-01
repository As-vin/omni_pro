package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysParamDTO
 * @Description TODO 参数配置表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysParamDTO extends BaseDTO {

    /**
     * 参数ID，主键（雪花算法）
     */
    private Long paramId;

    /**
     * 参数代码，唯一
     */
    private String paramCode;

    /**
     * 参数名称
     */
    private String paramName;

    /**
     * 参数值
     */
    private String paramValue;

    /**
     * 参数类型：TEXT-文本，NUMBER-数字，BOOLEAN-布尔，DATE-日期，OPTION-选项
     */
    private String paramType;

    /**
     * 选项值（JSON数组格式）
     */
    private String options;

    /**
     * 验证规则
     */
    private String validationRule;

    /**
     * 参数描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private String status;
}
