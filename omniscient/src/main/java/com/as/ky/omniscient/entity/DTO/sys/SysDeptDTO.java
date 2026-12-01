package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysDeptDTO
 * @Description TODO 组织机构表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDeptDTO extends BaseDTO {

    /**
     * 部门ID，主键（雪花算法）
     */
    private Long deptId;

    /**
     * 部门编码，8位数字：两位单位+两位部门+两位科室+两位班组
     */
    private String deptCode;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 父部门ID，0表示顶级部门
     */
    private Long parentId;

    /**
     * 祖级列表，逗号分隔
     */
    private String ancestors;

    /**
     * 部门负责人ID
     */
    private Long leaderId;

    /**
     * 显示排序
     */
    private Integer sortOrder;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 部门级别：1-单位，2-部门，3-科室，4-班组
     */
    private Integer deptLevel;

    /**
     * 状态：0-停用，1-启用
     */
    private String status;
}
