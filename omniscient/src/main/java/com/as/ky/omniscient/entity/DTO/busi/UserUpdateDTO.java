package com.as.ky.omniscient.entity.DTO.busi;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
/**
 * @ClassName UserUpdateDTO
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class UserUpdateDTO {

    private Long userId;

    private String loginName;

    @Size(min = 2, max = 64, message = "昵称长度必须在2-64个字符之间")
    private String nickName;

    @Size(min = 2, max = 50, message = "真实姓名长度必须在2-50个字符之间")
    private String realName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Pattern(regexp = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$", message = "邮箱格式不正确")
    private String email;

    private String gender;

    private String nativePlace;

    private String address;

    private String education;

    private String nation;
}
