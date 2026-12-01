package com.as.ky.omniscient.service;

import com.as.ky.omniscient.common.utils.configUtils.BaseResponse;
import com.as.ky.omniscient.entity.DTO.busi.*;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserInterface {

    /**
     * 用户注册
     */
    BaseResponse<Map<String, Object>> registerValidate(UserRegisterDTO registerDTO);

    /**
     * 用户注册
     */
    BaseResponse<Map<String, Object>> register(UserRegisterDTO registerDTO);

    /**
     * 用户登录
     */
    BaseResponse<Map<String, Object>> login(UserLoginDTO loginDTO);

    /**
     * 重置密码
     */
    BaseResponse<Void> resetPassword(PasswordResetDTO resetDTO);

    /**
     * 用户注销
     */
    BaseResponse<Void> deleteUser(Long userId, Long currentUserId);

    /**
     * 根据ID查询用户详情
     */
    BaseResponse<Map<String, Object>> getUserById(Long userId);

    /**
     * 查询所有用户信息（分页）
     */
    BaseResponse<Map<String, Object>> getAllUsers(UserQueryDTO queryDTO);

    /**
     * 根据用户ID查询安全问题
     */
    BaseResponse<Map<String, Object>> getSecurityQuestions(Long userId);

    /**
     * 验证安全问题答案
     */
    BaseResponse<Boolean> verifySecurityQuestion(SecurityQuestionVerifyDTO verifyDTO);

    /**
     * 更新用户信息
     */
    BaseResponse<Void> updateUserInfo(UserUpdateDTO updateDTO);

    /**
     * 更新安全问题
     */
    BaseResponse<Void> updateSecurityQuestions(SecurityQuestionDTO questionDTO);

    /**
     * 检查用户名是否存在
     */
    BaseResponse<Boolean> checkUsernameExists(String loginName);

    /**
     * 检查身份证号是否存在
     */
    BaseResponse<Boolean> checkIdCardExists(String idCard);

    /**
     * 用户登出
     */
    BaseResponse<Void> logout(String token);


    BaseResponse<Map<String, Object>> refreshToken(String refreshToken);
}