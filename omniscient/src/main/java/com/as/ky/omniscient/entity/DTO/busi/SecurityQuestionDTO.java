package com.as.ky.omniscient.entity.DTO.busi;

import lombok.Data;
import javax.validation.constraints.NotBlank;
/**
 * @ClassName SecurityQuestionDTO
 * @Description TODO
 * @Author ***shenjinwen***
 * @Date 2025/12/21
 * @Version 1.0
 */
@Data
public class SecurityQuestionDTO {

    private Long userId;

    @NotBlank(message = "问题不能为空")
    private String question1;

    @NotBlank(message = "答案不能为空")
    private String answer1;

    private String question2;

    private String answer2;

    private String question3;

    private String answer3;
}
