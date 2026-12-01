package com.as.ky.omniscient.entity.DTO.sys;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName SysMenuDTO
 * @Description TODO 系统菜单表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMenuDTO extends BaseDTO {

    /**
     * 主键ID，雪花算法
     */
    private Long id;

    /**
     * 父级菜单ID，NULL为一级菜单
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型：1=目录，2=菜单，3=按钮
     */
    private String menuType;

    /**
     * 图标类名
     */
    private String menuIcon;

    /**
     * 跳转URL
     */
    private String menuUrl;

    /**
     * 前端组件路径
     */
    private String component;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否显示：0=否，1=是
     */
    private Integer isShow;

    /**
     * 是否启用：0=否，1=是
     */
    private Integer isEnabled;
}
