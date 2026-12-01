package com.as.ky.omniscient.entity.DTO.busi;

import lombok.Data;
import javax.validation.constraints.NotBlank;
/**
 * @ClassName SecurityQuestionVerifyDTO
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class SecurityQuestionVerifyDTO {

    private Long userId;

    @NotBlank(message = "问题不能为空")
    private String question;

    @NotBlank(message = "答案不能为空")
    private String answer;
}
