package com.as.ky.omniscient.entity.DTO.busi;

import com.as.ky.omniscient.entity.DTO.sys.SysUserPasswordRecoveryDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName UserRegisterDTO
 * @Description TODO  用户注册
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class UserRegisterDTO {

    private Long userId;

    private String loginName;

    private String realName;

    private String nickName;

    private String password;

    private String confirmPassword;

    private String idCard;

    private LocalDate birthDate;

    private String gender;

    private String phone;

    private String email;

    private String status = "1";

    private String isAdmin = "0";

    private Long createUserId;

    private LocalDateTime createTime;

    private String delFlag = "01";

    private List<SysUserPasswordRecoveryDTO> securityQuestions;
}
