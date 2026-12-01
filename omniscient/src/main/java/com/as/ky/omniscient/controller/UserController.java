package com.as.ky.omniscient.controller;


import com.as.ky.omniscient.common.utils.configUtils.BaseResponse;
import com.as.ky.omniscient.entity.DTO.busi.*;
import com.as.ky.omniscient.service.UserInterface;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * @ClassName UserController
 * @Description TODO 用户管理
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Slf4j
@Validated
@RestController
@Api(tags = "用户管理")
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    @Autowired
    private UserInterface userService;

    @PostMapping("/registerValidate")
    @ApiOperation("用户注册表单验证")
    public BaseResponse<Map<String, Object>> registerValidate(@Valid @RequestBody UserRegisterDTO registerDTO) {
        log.info("用户注册表单验证，用户名：{}", registerDTO.getLoginName());
        return userService.registerValidate(registerDTO);
    }


    @PostMapping("/register")
    @ApiOperation("用户注册")
    public BaseResponse<Map<String, Object>> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        log.info("接收到用户注册请求，用户名：{}", registerDTO.getLoginName());
        return userService.register(registerDTO);
    }

    @PostMapping("/login")
    @ApiOperation("用户登录")
    public BaseResponse<Map<String, Object>> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        log.info("接收到用户登录请求，用户名：{}", loginDTO.getLoginName());
        return userService.login(loginDTO);
    }

    @PostMapping("/logout")
    @ApiOperation("用户登出")
    public BaseResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        log.info("接收到用户登出请求");
        return userService.logout(token);
    }

    @PostMapping("/resetPassword")
    @ApiOperation("重置密码")
    public BaseResponse<Void> resetPassword(@Valid @RequestBody PasswordResetDTO resetDTO,
                                            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        log.info("接收到重置密码请求，用户ID：{}", resetDTO.getUserId());

        // 如果请求中没有用户ID，则使用当前登录用户ID
        if (resetDTO.getUserId() == null && currentUserId != null) {
            resetDTO.setUserId(currentUserId);
        }

        return userService.resetPassword(resetDTO);
    }

    @DeleteMapping("/delete/{userId}")
    @ApiOperation("注销用户")
    public BaseResponse<Void> deleteUser(@PathVariable Long userId,
                                         @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        log.info("接收到注销用户请求，目标用户ID：{}", userId);
        return userService.deleteUser(userId, currentUserId);
    }

    @GetMapping("/detail/{userId}")
    @ApiOperation("根据ID查询用户详情")
    public BaseResponse<Map<String, Object>> getUserById(@PathVariable Long userId) {
        log.info("接收到查询用户详情请求，用户ID：{}", userId);
        return userService.getUserById(userId);
    }

    @GetMapping("/list")
    @ApiOperation("查询所有用户信息（分页）")
    public BaseResponse<Map<String, Object>> getAllUsers(@Valid UserQueryDTO queryDTO) {
        log.info("接收到查询所有用户请求，查询条件：{}", queryDTO);
        return userService.getAllUsers(queryDTO);
    }

    @GetMapping("/securityQuestions/{userId}")
    @ApiOperation("根据用户ID查询安全问题")
    public BaseResponse<Map<String, Object>> getSecurityQuestions(@PathVariable Long userId) {
        log.info("接收到查询安全问题请求，用户ID：{}", userId);
        return userService.getSecurityQuestions(userId);
    }

    @PostMapping("/verifySecurityQuestion")
    @ApiOperation("验证安全问题答案")
    public BaseResponse<Boolean> verifySecurityQuestion(@Valid @RequestBody SecurityQuestionVerifyDTO verifyDTO) {
        log.info("接收到验证安全问题请求，用户ID：{}", verifyDTO.getUserId());
        return userService.verifySecurityQuestion(verifyDTO);
    }

    @PostMapping("/updateInfo")
    @ApiOperation("更新用户信息")
    public BaseResponse<Void> updateUserInfo(@Valid @RequestBody UserUpdateDTO updateDTO,
                                             @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        log.info("接收到更新用户信息请求");

        // 如果请求中没有用户ID，则使用当前登录用户ID
        if (updateDTO.getUserId() == null && userId != null) {
            updateDTO.setUserId(userId);
        }

        return userService.updateUserInfo(updateDTO);
    }

    @PutMapping("/updateSecurityQuestions")
    @ApiOperation("更新安全问题")
    public BaseResponse<Void> updateSecurityQuestions(@Valid @RequestBody SecurityQuestionDTO questionDTO,
                                                      @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        log.info("接收到更新安全问题请求");

        // 如果请求中没有用户ID，则使用当前登录用户ID
        if (questionDTO.getUserId() == null && currentUserId != null) {
            questionDTO.setUserId(currentUserId);
        }

        return userService.updateSecurityQuestions(questionDTO);
    }

    @GetMapping("/checkUsername")
    @ApiOperation("检查用户名是否存在")
    public BaseResponse<Boolean> checkUsernameExists(@RequestParam String loginName) {
        log.info("接收到检查用户名请求，用户名：{}", loginName);
        return userService.checkUsernameExists(loginName);
    }

    @GetMapping("/checkIdCard")
    @ApiOperation("检查身份证号是否存在")
    public BaseResponse<Boolean> checkIdCardExists(@RequestParam String idCard) {
        log.info("接收到检查身份证号请求，身份证号：{}", idCard);
        return userService.checkIdCardExists(idCard);
    }

    @GetMapping("/current")
    @ApiOperation("获取当前用户信息")
    public BaseResponse<Map<String, Object>> getCurrentUser(@RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        log.info("接收到获取当前用户信息请求，用户ID：{}", currentUserId);

        if (currentUserId == null) {
            return BaseResponse.error("U-01-008", "用户未登录或会话已过期");
        }

        return userService.getUserById(currentUserId);
    }

    /**
     * 刷新 Token
     * @param refreshToken token刷新
     * @return 新的Token
     */
    @PostMapping("/refresh")
    public BaseResponse<Map<String, Object>> refreshToken(@RequestParam String refreshToken) {
       return userService.refreshToken(refreshToken);
    }
}
