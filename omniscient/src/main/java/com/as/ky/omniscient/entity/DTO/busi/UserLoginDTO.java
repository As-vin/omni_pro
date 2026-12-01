package com.as.ky.omniscient.entity.DTO.busi;

import lombok.Data;
import javax.validation.constraints.NotBlank;
/**
 * @ClassName UserLoginDTO
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class UserLoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String loginName;

    @NotBlank(message = "密码不能为空")
    private String password;
}