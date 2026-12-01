package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
/**
 * @ClassName WfTaskDTO
 * @Description TODO 流程任务表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WfTaskDTO extends BaseDTO {

    /**
     * 任务ID，主键（雪花算法）
     */
    private Long taskId;

    /**
     * 流程实例ID
     */
    private Long instanceId;

    /**
     * 任务节点KEY
     */
    private String taskKey;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务类型：01-审批，02-会签，03-交叉审批
     */
    private String taskType;

    /**
     * 办理人类型：01-用户，02-角色，03-部门，04-岗位
     */
    private String assigneeType;

    /**
     * 办理人/角色/部门/岗位ID
     */
    private Long assigneeId;

    /**
     * 候选用户ID列表，逗号分隔
     */
    private String candidateUsers;

    /**
     * 候选角色ID列表，逗号分隔
     */
    private String candidateRoles;

    /**
     * 任务所有者
     */
    private Long ownerId;

    /**
     * 状态：01-待办，02-已办，03-已取消，04-已转办，05-已驳回
     */
    private String status;

    /**
     * 优先级：01-低，02-中，03-高，04-紧急
     */
    private String priority;

    /**
     * 到期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;

    /**
     * 任务开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 任务完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 任务处理耗时（毫秒）
     */
    private Long duration;

    /**
     * 操作动作：agree-同意，reject-驳回，transfer-转办
     */
    private String action;

    /**
     * 审批意见
     */
    private String comment;

    /**
     * 表单数据（JSON格式）
     */
    private String formData;
}