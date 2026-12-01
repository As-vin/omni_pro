package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName WfProcessDefinitionDTO
 * @Description TODO 流程定义表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WfProcessDefinitionDTO extends BaseDTO {

    /**
     * 流程定义ID，主键（雪花算法）
     */
    private Long definitionId;

    /**
     * 流程标识KEY，唯一
     */
    private String processKey;

    /**
     * 流程名称
     */
    private String processName;

    /**
     * 流程版本
     */
    private Integer processVersion;

    /**
     * 流程分类
     */
    private String category;

    /**
     * 流程描述
     */
    private String description;

    /**
     * 表单类型：01-内置表单，02-外部URL
     */
    private String formType;

    /**
     * 表单配置（JSON格式）
     */
    private String formConfig;

    /**
     * 审批类型：01-单签，02-会签，03-交叉审批
     */
    private String approvalType;

    /**
     * 并行审批节点配置（JSON格式）
     */
    private String parallelNodes;

    /**
     * 允许驳回：0-否，1-是
     */
    private String allowReject;

    /**
     * 允许转办：0-否，1-是
     */
    private String allowTransfer;

    /**
     * 允许撤回：0-否，1-是
     */
    private String allowWithdraw;

    /**
     * 最大驳回次数
     */
    private Integer maxRejectCount;

    /**
     * 状态：0-停用，1-启用，2-草稿
     */
    private String status;

    /**
     * 流程XML内容
     */
    private String xmlContent;
}
