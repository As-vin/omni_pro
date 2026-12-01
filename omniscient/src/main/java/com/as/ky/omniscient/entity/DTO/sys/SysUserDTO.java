package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @ClassName BaseDTO
 * @Description TODO 系统用户表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserDTO extends BaseDTO {

    /**
     * 用户ID，主键（雪花算法）
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long userId;

    /**
     * 登录账号，唯一
     */
    private String loginName;

    /**
     * 密码，加密存储
     */
    private String password;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 性别：0-女，1-男
     */
    private String gender;

    /**
     * 民族
     */
    private String nation;

    /**
     * 学历：00-小学，01-初中，02-高中，03-大专，04-本科，05-硕士，06-博士
     */
    private String education;

    /**
     * 籍贯
     */
    private String nativePlace;

    /**
     * 住址
     */
    private String address;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像文件ID
     */
    private Long avatarFileId;

    /**
     * 部门编码
     */
    private String deptCode;

    /**
     * 状态：0-禁用，1-启用，2-锁定
     */
    private String status;

    /**
     * 是否管理员：0-否，1-是
     */
    private String isAdmin;

    /**
     * 最后登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String loginIp;

    /**
     * 最后密码修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastPasswordChangeTime;
}