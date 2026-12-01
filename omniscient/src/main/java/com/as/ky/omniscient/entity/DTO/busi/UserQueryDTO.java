package com.as.ky.omniscient.entity.DTO.busi;

import lombok.Data;

/**
 * @ClassName UserQueryDTO
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class UserQueryDTO {

    private Long userId;

    private String loginName;

    private String realName;

    private String nickName;

    private String phone;

    private String email;

    private String status;

    private String deptCode;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}