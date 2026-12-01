package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysRoleDTO
 * @Description TODO 系统角色表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRoleDTO extends BaseDTO {

    /**
     * 角色ID，主键（雪花算法）
     */
    private Long roleId;

    /**
     * 角色编码，唯一
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色类型：01-系统角色，02-研发角色，03-数据库角色，04-测试角色，05-业务角色，06-普通角色
     */
    private String roleType;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 数据权限范围：01-全部，02-本部门，03-本部门及下级，04-仅本人
     */
    private String dataScope;

    /**
     * 状态：0-禁用，1-启用
     */
    private String status;
}