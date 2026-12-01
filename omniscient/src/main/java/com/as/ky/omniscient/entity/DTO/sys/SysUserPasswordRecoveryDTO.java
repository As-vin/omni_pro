package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName SysUserPasswordRecoveryDTO
 * @Description TODO  密码找回表
 * @Author ***shenjinwen***
 * @Date 2025/12/29
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserPasswordRecoveryDTO extends BaseDTO {
    /**
     * 密码找回ID，主键（雪花算法）
     */
    private Long recoveryId;

    /**
     * 用户ID，主键（雪花算法）
     */
    private Long userId;

    /**
     * 找回问题
     */
    private String question;

    /**
     * 答案
     */
    private String answer;

    /**
     * 状态：0-失效，1-有效
     */
    private String status;



}
