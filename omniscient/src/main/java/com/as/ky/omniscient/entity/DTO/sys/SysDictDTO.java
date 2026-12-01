package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysDictDTO
 * @Description TODO 数据字典表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictDTO extends BaseDTO {

    /**
     * 字典ID，主键（雪花算法）
     */
    private Long dictId;

    /**
     * 字典类型
     */
    private String dictType;

    /**
     * 字典编码
     */
    private String dictCode;

    /**
     * 字典名称
     */
    private String dictName;

    /**
     * 字典值
     */
    private String dictValue;

    /**
     * 父字典ID，0表示顶级
     */
    private Long parentId;

    /**
     * 祖级列表，逗号分隔
     */
    private String ancestors;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 样式类
     */
    private String styleClass;

    /**
     * 图标
     */
    private String icon;

    /**
     * 是否系统字典：0-否，1-是
     */
    private String isSystem;

    /**
     * 是否默认：0-否，1-是
     */
    private String isDefault;

    /**
     * 状态：0-禁用，1-启用
     */
    private String status;

    /**
     * 描述
     */
    private String description;
}
