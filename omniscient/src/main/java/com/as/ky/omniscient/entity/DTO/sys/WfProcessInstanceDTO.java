package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
/**
 * @ClassName WfProcessInstanceDTO
 * @Description TODO 流程实例表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WfProcessInstanceDTO extends BaseDTO {

    /**
     * 流程实例ID，主键（雪花算法）
     */
    private Long instanceId;

    /**
     * 流程定义ID
     */
    private Long definitionId;

    /**
     * 流程标识KEY
     */
    private String processKey;

    /**
     * 业务标识
     */
    private String businessKey;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 发起人ID
     */
    private Long startUserId;

    /**
     * 发起部门编码
     */
    private String startDeptCode;

    /**
     * 当前节点名称
     */
    private String currentNode;

    /**
     * 当前节点类型：01-单人审批，02-多人会签，03-交叉审批
     */
    private String currentNodeType;

    /**
     * 状态：01-进行中，02-已完成，03-已取消，04-已终止，05-已驳回
     */
    private String status;

    /**
     * 驳回次数
     */
    private Integer rejectCount;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 流程耗时（毫秒）
     */
    private Long duration;

    /**
     * 流程变量（JSON格式）
     */
    private String variables;
}
