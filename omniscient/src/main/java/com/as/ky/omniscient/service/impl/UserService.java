package com.as.ky.omniscient.service.impl;

import com.as.ky.omniscient.common.utils.configUtils.BaseResponse;
import com.as.ky.omniscient.common.utils.configUtils.JwtUtil;
import com.as.ky.omniscient.common.utils.dataUtils.ConvertUtils;
import com.as.ky.omniscient.common.utils.dataUtils.DateTimeUtil;
import com.as.ky.omniscient.common.utils.dataUtils.IDGen;
import com.as.ky.omniscient.common.utils.dataUtils.StrUtils;
import com.as.ky.omniscient.entity.DTO.busi.*;
import com.as.ky.omniscient.entity.DTO.sys.SysUserDTO;
import com.as.ky.omniscient.entity.DTO.sys.SysUserPasswordRecoveryDTO;
import com.as.ky.omniscient.entity.enums.ErrorCode;
import com.as.ky.omniscient.entity.enums.SqlEnums;
import com.as.ky.omniscient.service.UserInterface;
import com.as.ky.omniscient.config.SqlService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.springframework.util.StringUtils.hasText;

/**
 * @ClassName UserService
 * @Description 用户服务实现类（适配最终版SqlService）
 * @Author ***shenjinwen***
 * @Date 2025/12/10
 * @Version 2.0（适配SqlService最终版）
 */
@Slf4j
@Service
@Transactional
public class UserService implements UserInterface {

    @Autowired
    private JwtUtil jwtUtil;  // token

    @Autowired
    private IDGen idGen; // 注入雪花算法ID生成器

    // 密码过期时间（3个月）
    @Value("${password.expiryMonths}")
    private int expiryMonths;

    /**
     * 生成MD5密码
     */
    private String generatePasswordHash(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public BaseResponse<Map<String, Object>> registerValidate(UserRegisterDTO registerDTO) {
        log.info("开始用户表单验证，用户名：{}", registerDTO.getLoginName());
        try {
            // 检查用户名是否已存在
            Map<String, Object> userCheckParams = new HashMap<>();
            userCheckParams.put("loginName", registerDTO.getLoginName());
            userCheckParams.put("delFlag", "01");
            Map<String, Object> existingUser = SqlService.getData(SqlEnums.CHECK_USERNAME_EXISTS.getSqlId(), userCheckParams, Map.class);
            if (existingUser != null) {
                log.error("用户名已存在：{}", registerDTO.getLoginName());
                return BaseResponse.error(ErrorCode.USERNAME_ALREADY_EXISTS);
            }

            // 检查身份证号是否已存在
            Map<String, Object> idCardParams = new HashMap<>();
            idCardParams.put("idCard", registerDTO.getIdCard());
            idCardParams.put("delFlag", "01");
            Map<String, Object> existingIdCard = SqlService.getData(SqlEnums.CHECK_IDCARD_EXISTS.getSqlId(), idCardParams, Map.class);
            if (existingIdCard != null) {
                log.error("身份证号已存在：{}", registerDTO.getIdCard());
                return BaseResponse.error(ErrorCode.IDCARD_ALREADY_REGISTERED);
            }
            return BaseResponse.success();
        } catch (Exception e) {
            log.error("用户表单验证异常，用户名：{}", registerDTO.getLoginName(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "表单验证过程中发生系统错误: " + e.getMessage());
        }
    }

    @Override
    public BaseResponse<Map<String, Object>> register(UserRegisterDTO registerDTO) {
        log.info("开始用户注册，用户名：{}", registerDTO.getLoginName());
        try {
            // 生成用户ID和密码哈希
            Long userId = idGen.nextId();
            String passwordHash = generatePasswordHash(registerDTO.getPassword());
            registerDTO.setUserId(idGen.nextId());
            registerDTO.setPassword(passwordHash);
            registerDTO.setGender(StrUtils.getGender(registerDTO.getIdCard()));
            String birthDate = StrUtils.getBirthDate(registerDTO.getIdCard());
            if(hasText(birthDate)){
                registerDTO.setBirthDate(LocalDate.parse(birthDate));
            }
            registerDTO.setCreateUserId(userId);  // 自己注册的

            // 插入用户数据
            int affectedRows = SqlService.insertData(SqlEnums.INSERT_USER_INFO.getSqlId(), registerDTO);

            if (affectedRows <= 0) {
                log.error("用户注册失败，插入数据行数为0");
                return BaseResponse.error(ErrorCode.USER_REGISTER_FAILED);
            }

            // 保存安全问题
            if(!registerDTO.getSecurityQuestions().isEmpty()){
                saveSecurityQuestions(userId, registerDTO);
            }

            // 创建密码期限记录
            createPasswordExpiryRecord(userId, registerDTO.getLoginName());

            // 返回成功结果
            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("message", "注册成功");

            log.info("用户注册成功，用户ID：{}，用户名：{}", userId, registerDTO.getLoginName());
            return BaseResponse.success(result);

        } catch (Exception e) {
            log.error("用户注册异常，用户名：{}", registerDTO.getLoginName(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "注册过程中发生系统错误: " + e.getMessage());
        }
    }

    /**
     * 保存安全问题
     */
    private void saveSecurityQuestions(Long userId, UserRegisterDTO registerDTO) {
        try {
            List<Map<String, Object>> questions = new ArrayList<>();
            for (SysUserPasswordRecoveryDTO recoveryDTO : registerDTO.getSecurityQuestions()){
                if (!Objects.isNull(recoveryDTO.getQuestion()) && !Objects.isNull(recoveryDTO.getAnswer())) {
                    Map<String, Object> q1 = new HashMap<>();
                    q1.put("recoveryId", idGen.nextId());
                    q1.put("userId", userId);
                    q1.put("question", recoveryDTO.getQuestion());
                    q1.put("answer", generatePasswordHash(recoveryDTO.getAnswer())); // 答案也加密存储
                    q1.put("status", "1");
                    q1.put("delFlag", "01");
                    questions.add(q1);
                }
            }
            if (!questions.isEmpty()) {
                // 批量新增
                SqlService.batchInsertData(SqlEnums.BATCH_INSERT_SECURITY_QUESTIONS.getSqlId(), questions);
            }
        } catch (Exception e) {
            log.error("保存安全问题失败，用户ID：{}", userId, e);
            // 这里不抛出异常，因为安全问题不是必须的
        }
    }

    /**
     * 创建密码期限记录
     */
    private void createPasswordExpiryRecord(Long userId, String loginName) {
        try {
            Map<String, Object> expiryParams = new HashMap<>();
            expiryParams.put("expiryId", idGen.nextId());
            expiryParams.put("userId", userId);
            expiryParams.put("loginName", loginName);
            expiryParams.put("expiryMonths", expiryMonths);

            // 计算到期时间（3个月后）
            LocalDateTime expiryDate = LocalDateTime.now().plusMonths(expiryMonths);
            expiryParams.put("expiryDate", expiryDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // 替换为SqlService新增
            SqlService.insertData(SqlEnums.INSERT_PASSWORD_EXPIRY.getSqlId(), expiryParams);

        } catch (Exception e) {
            log.error("创建密码期限记录失败，用户ID：{}", userId, e);
        }
    }

    @Override
    public BaseResponse<Map<String, Object>> login(UserLoginDTO loginDTO) {
        log.info("用户登录尝试，用户名：{}", loginDTO.getLoginName());

        try {
            String loginName = loginDTO.getLoginName();
            // 1. 查询用户信息
            Map<String, Object> userParams = new HashMap<>();
            userParams.put("loginName", loginName);
            userParams.put("delFlag", "01");

            SysUserDTO user = SqlService.getData(SqlEnums.QUERY_USER_BY_LOGINNAME.getSqlId(), userParams, SysUserDTO.class);

            if (user == null) {
                log.error("用户不存在或已被删除，用户名：{}", loginDTO.getLoginName());
                return BaseResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 2. 检查账户状态
            String status = user.getStatus();
            if ("0".equals(status)) {
                log.error("用户账户已禁用，用户名：{}", loginName);
                return BaseResponse.error(ErrorCode.USER_ACCOUNT_DISABLED);
            }

            if ("2".equals(status)) {
                log.error("用户账户已锁定，用户名：{}", loginName);
                return BaseResponse.error(ErrorCode.USER_ACCOUNT_LOCKED);
            }

            // 3. 验证密码
            String storedPassword = user.getPassword();
            String inputPasswordHash = generatePasswordHash(loginDTO.getPassword());

//            if (!storedPassword.equals(inputPasswordHash)) {
//                log.error("密码错误，用户名：{}", loginName);
//                return BaseResponse.error(ErrorCode.USER_CREDENTIAL_INVALID);
//            }

            // 4. 检查密码是否过期
            Long userId = user.getUserId();
            if (isPasswordExpired(userId)) {
                log.warn("用户密码已过期，用户名：{}", loginName);

                Map<String, Object> result = new HashMap<>();
                result.put("userId", userId);
                result.put("loginName", loginName);
                result.put("realName", user.getRealName());
                result.put("passwordExpired", true);
                result.put("message", "登录成功，但密码已过期，请修改密码");

                return BaseResponse.success(result);
            }


            // 7. 准备返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("passwordExpired", false); //密码未过期

            // 6. 生成短效token及长效token
            String accessToken = jwtUtil.generateAccessToken(loginName);
            result.put("token", accessToken);

            // 8. 处理用户信息，将日期时间字段转换为字符串
            Map<String, Object> userInfo = ConvertUtils.toMap(user);
            // 移除敏感信息
            userInfo.remove("password");
            // 转换日期时间字段
            DateTimeUtil.convertDateTimeFields(userInfo);
            result.put("userInfo", userInfo);

            // 5. 更新最后登录时间
            updateLastLoginTime(userId);
            log.info("用户登录成功，用户名：{}，用户ID：{}", loginDTO.getLoginName(), userId);
            return BaseResponse.success(result);

        } catch (Exception e) {
            log.error("用户登录异常，用户名：{}", loginDTO.getLoginName(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "登录过程中发生系统错误");
        }
    }

    /**
     * 检查密码是否过期
     */
    private boolean isPasswordExpired(Long userId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);

            // 替换为SqlService查询单条
            Map<String, Object> expiryRecord = SqlService.getData(SqlEnums.QUERY_PASSWORD_EXPIRY.getSqlId(), params, Map.class);

            if (expiryRecord != null) {
                String isExpired = (String) expiryRecord.get("is_expired");
                return "1".equals(isExpired);
            }

            return false;
        } catch (Exception e) {
            log.error("检查密码是否过期失败，用户ID：{}", userId, e);
            return false;
        }
    }

    /**
     * 更新最后登录时间
     */
    private void updateLastLoginTime(Long userId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("lastLoginTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // 替换为SqlService更新
            SqlService.updateData(SqlEnums.UPDATE_LAST_LOGIN_TIME.getSqlId(), params);

        } catch (Exception e) {
            log.error("更新最后登录时间失败，用户ID：{}", userId, e);
            // 这里不抛出异常，因为更新登录时间不是关键操作
        }
    }

    @Override
    public BaseResponse<Void> resetPassword(PasswordResetDTO resetDTO) {
        log.info("开始重置密码，用户ID：{}", resetDTO.getUserId());

        try {
            // 1. 验证新密码和确认密码是否一致
            if (!resetDTO.getNewPassword().equals(resetDTO.getConfirmPassword())) {
                log.error("新密码与确认密码不一致，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.PASSWORD_VALIDATE_FAILED, "新密码与确认密码不一致");
            }

            // 2. 验证原密码
            Map<String, Object> userParams = new HashMap<>();
            userParams.put("userId", resetDTO.getUserId());
            userParams.put("delFlag", "01"); // 只查询未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> user = SqlService.getData(SqlEnums.QUERY_USER_BY_ID.getSqlId(), userParams, Map.class);

            if (user == null) {
                log.error("用户不存在，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            String storedPassword = (String) user.get("password");
            String oldPasswordHash = generatePasswordHash(resetDTO.getOldPassword());

            if (!storedPassword.equals(oldPasswordHash)) {
                log.error("原密码错误，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.PASSWORD_VALIDATE_FAILED, "原密码错误");
            }

            // 3. 检查新密码是否与旧密码相同
            String newPasswordHash = generatePasswordHash(resetDTO.getNewPassword());
            if (storedPassword.equals(newPasswordHash)) {
                log.error("新密码不能与旧密码相同，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.PASSWORD_HISTORY_REUSE, "新密码不能与最近使用过的密码相同");
            }

            // 4. 检查密码历史（不能使用最近3次密码）
            if (isPasswordInHistory(resetDTO.getUserId(), newPasswordHash)) {
                log.error("新密码在最近使用过的密码中，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.PASSWORD_HISTORY_REUSE, "不能使用最近使用过的密码");
            }

            // 5. 更新密码（替换为SqlService更新）
            Map<String, Object> updateParams = new HashMap<>();
            updateParams.put("userId", resetDTO.getUserId());
            updateParams.put("password", newPasswordHash);
            updateParams.put("changeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            int affectedRows = SqlService.updateData(SqlEnums.UPDATE_USER_PASSWORD.getSqlId(), updateParams);

            if (affectedRows <= 0) {
                log.error("更新密码失败，用户ID：{}", resetDTO.getUserId());
                return BaseResponse.error(ErrorCode.PASSWORD_RESET_FAILED);
            }

            // 6. 保存密码历史
            savePasswordHistory(resetDTO.getUserId(), (String) user.get("login_name"), storedPassword);

            // 7. 更新密码期限记录
            updatePasswordExpiryRecord(resetDTO.getUserId());

            log.info("密码重置成功，用户ID：{}", resetDTO.getUserId());
            return BaseResponse.success();

        } catch (Exception e) {
            log.error("重置密码异常，用户ID：{}", resetDTO.getUserId(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "重置密码过程中发生系统错误");
        }
    }

    /**
     * 检查密码是否在历史记录中
     */
    private boolean isPasswordInHistory(Long userId, String passwordHash) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("limit", 3); // 检查最近3次

            // 替换为SqlService查询列表
            List<Map<String, Object>> history = SqlService.getListData(SqlEnums.QUERY_PASSWORD_HISTORY.getSqlId(), params,
                    (Class<Map<String, Object>>) (Class<?>) Map.class);

            for (Map<String, Object> record : history) {
                String historyPassword = (String) record.get("password");
                if (passwordHash.equals(historyPassword)) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            log.error("检查密码历史失败，用户ID：{}", userId, e);
            return false; // 如果查询失败，不阻止密码修改
        }
    }

    /**
     * 保存密码历史
     */
    private void savePasswordHistory(Long userId, String loginName, String oldPassword) {
        try {
            Map<String, Object> historyParams = new HashMap<>();
            historyParams.put("historyId", idGen.nextId());
            historyParams.put("userId", userId);
            historyParams.put("loginName", loginName);
            historyParams.put("password", oldPassword);
            historyParams.put("delFlag", "01");

            // 替换为SqlService新增
            SqlService.insertData(SqlEnums.INSERT_PASSWORD_HISTORY.getSqlId(), historyParams);

        } catch (Exception e) {
            log.error("保存密码历史失败，用户ID：{}", userId, e);
            // 这里不抛出异常，因为密码历史记录不是必须的
        }
    }

    /**
     * 更新密码期限记录
     */
    private void updatePasswordExpiryRecord(Long userId) {
        try {
            // 计算新的到期时间（3个月后）
            LocalDateTime expiryDate = LocalDateTime.now().plusMonths(expiryMonths);

            Map<String, Object> expiryParams = new HashMap<>();
            expiryParams.put("userId", userId);
            expiryParams.put("expiryDate", expiryDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            expiryParams.put("isExpired", "0");

            // 替换为SqlService更新
            SqlService.updateData(SqlEnums.UPDATE_PASSWORD_EXPIRY.getSqlId(), expiryParams);

        } catch (Exception e) {
            log.error("更新密码期限记录失败，用户ID：{}", userId, e);
            // 这里不抛出异常
        }
    }

    @Override
    public BaseResponse<Void> deleteUser(Long userId, Long currentUserId) {
        log.info("开始注销用户，目标用户ID：{}，操作人ID：{}", userId, currentUserId);

        try {
            // 1. 检查目标用户是否存在
            Map<String, Object> checkParams = new HashMap<>();
            checkParams.put("userId", userId);
            checkParams.put("delFlag", "01"); // 只查询未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> user = SqlService.getData(SqlEnums.QUERY_USER_BY_ID.getSqlId(), checkParams, Map.class);

            if (user == null) {
                log.error("要注销的用户不存在，用户ID：{}", userId);
                return BaseResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 2. 检查操作权限（不能删除自己，除非是管理员）
            // TODO: 这里应该检查当前用户是否是管理员
            if (userId.equals(currentUserId)) {
                log.error("用户不能注销自己，用户ID：{}", userId);
                return BaseResponse.error(ErrorCode.OPERATION_NOT_ALLOWED, "不能注销自己的账户");
            }

            // 3. 执行逻辑删除（替换为SqlService更新）
            Map<String, Object> deleteParams = new HashMap<>();
            deleteParams.put("userId", userId);
            deleteParams.put("delFlag", "02"); // 已删除

            int affectedRows = SqlService.updateData(SqlEnums.DELETE_USER_LOGICAL.getSqlId(), deleteParams);

            if (affectedRows <= 0) {
                log.error("用户注销失败，用户ID：{}", userId);
                return BaseResponse.error(ErrorCode.OPERATION_FAILED, "用户注销失败");
            }

            log.info("用户注销成功，用户ID：{}", userId);
            return BaseResponse.success();

        } catch (Exception e) {
            log.error("用户注销异常，用户ID：{}", userId, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "用户注销过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Map<String, Object>> getUserById(Long userId) {
        log.info("查询用户详情，用户ID：{}", userId);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("delFlag", "01"); // 只查询未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> user = SqlService.getData(SqlEnums.QUERY_USER_DETAIL.getSqlId(), params, Map.class);

            if (user == null) {
                log.error("用户不存在或已被删除，用户ID：{}", userId);
                return BaseResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 隐藏敏感信息
            user.remove("password");
            DateTimeUtil.convertDateTimeFields(user);
            log.info("查询用户详情成功，用户ID：{}", userId);
            return BaseResponse.success(user);

        } catch (Exception e) {
            log.error("查询用户详情异常，用户ID：{}", userId, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "查询用户详情过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Map<String, Object>> getAllUsers(UserQueryDTO queryDTO) {
        log.info("查询所有用户，页码：{}，页大小：{}", queryDTO.getPageNum(), queryDTO.getPageSize());

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("delFlag", "01"); // 只查询未删除的用户

            // 添加查询条件
            if (!Objects.isNull(queryDTO.getLoginName())) {
                params.put("loginName", "%" + queryDTO.getLoginName() + "%");
            }
            if (!Objects.isNull(queryDTO.getRealName())) {
                params.put("realName", "%" + queryDTO.getRealName() + "%");
            }
            if (!Objects.isNull(queryDTO.getNickName())) {
                params.put("nickName", "%" + queryDTO.getNickName() + "%");
            }
            if (!Objects.isNull(queryDTO.getPhone())) {
                params.put("phone", queryDTO.getPhone());
            }
            if (!Objects.isNull(queryDTO.getStatus())) {
                params.put("status", queryDTO.getStatus());
            }

            // 设置分页参数
            params.put("pageNum", queryDTO.getPageNum());
            params.put("pageSize", queryDTO.getPageSize());

            // 替换为SqlService分页查询
            PageInfo<Map<String, Object>> pageResult = SqlService.getPageInfo(SqlEnums.QUERY_ALL_USERS_PAGE.getSqlId(), params,
                    (Class<Map<String, Object>>) (Class<?>) Map.class);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("total", pageResult.getTotal());
            result.put("pageNum", pageResult.getPageNum());
            result.put("pageSize", pageResult.getPageSize());
            result.put("pages", pageResult.getPages());
            result.put("data", pageResult.getList());

            // 处理结果中的用户数据，隐藏敏感信息
            if (result.get("data") instanceof List) {
                List<Map<String, Object>> users = (List<Map<String, Object>>) result.get("data");
                for (Map<String, Object> user : users) {
                    user.remove("password");
                    DateTimeUtil.convertDateTimeFields(user);
                }
            }

            log.info("查询所有用户成功，返回记录数：{}", result.get("total"));
            return BaseResponse.success(result);

        } catch (Exception e) {
            log.error("查询所有用户异常", e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "查询用户列表过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Map<String, Object>> getSecurityQuestions(Long userId) {
        log.info("查询用户安全问题，用户ID：{}", userId);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);

            // 替换为SqlService查询列表
            List<Map<String, Object>> questions = SqlService.getListData(SqlEnums.QUERY_SECURITY_QUESTIONS.getSqlId(), params,
                    (Class<Map<String, Object>>) (Class<?>) Map.class);

            for (Map<String, Object> question : questions) {
                DateTimeUtil.convertDateTimeFields(question);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("questions", questions);
            result.put("count", questions.size());

            log.info("查询安全问题成功，用户ID：{}，问题数量：{}", userId, questions.size());
            return BaseResponse.success(result);

        } catch (Exception e) {
            log.error("查询安全问题异常，用户ID：{}", userId, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "查询安全问题过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Boolean> verifySecurityQuestion(SecurityQuestionVerifyDTO verifyDTO) {
        log.info("验证安全问题，用户ID：{}，问题：{}", verifyDTO.getUserId(), verifyDTO.getQuestion());

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", verifyDTO.getUserId());
            params.put("question", verifyDTO.getQuestion());

            // 替换为SqlService查询单条
            Map<String, Object> questionRecord = SqlService.getData(SqlEnums.QUERY_SECURITY_QUESTION_BY_USER_AND_QUESTION.getSqlId(), params, Map.class);

            if (questionRecord == null) {
                log.error("安全问题不存在，用户ID：{}，问题：{}", verifyDTO.getUserId(), verifyDTO.getQuestion());
                return BaseResponse.success(false);
            }

            // 验证答案（答案在存储时已经加密）
            String storedAnswer = (String) questionRecord.get("answer");
            String inputAnswerHash = generatePasswordHash(verifyDTO.getAnswer());

            boolean verified = storedAnswer.equals(inputAnswerHash);

            log.info("安全问题验证{}，用户ID：{}", verified ? "成功" : "失败", verifyDTO.getUserId());
            return BaseResponse.success(verified);

        } catch (Exception e) {
            log.error("验证安全问题异常，用户ID：{}", verifyDTO.getUserId(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "验证安全问题过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Void> updateUserInfo(UserUpdateDTO updateDTO) {
        log.info("更新用户信息，用户ID：{}", updateDTO.getUserId());

        try {
            // 1. 检查用户是否存在
            Map<String, Object> checkParams = new HashMap<>();
            checkParams.put("userId", updateDTO.getUserId());
            checkParams.put("delFlag", "01"); // 只查询未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> existingUser = SqlService.getData(SqlEnums.QUERY_USER_BY_ID.getSqlId(), checkParams, Map.class);

            if (existingUser == null) {
                log.error("用户不存在，用户ID：{}", updateDTO.getUserId());
                return BaseResponse.error(ErrorCode.USER_NOT_FOUND);
            }

            // 2. 准备更新参数
            Map<String, Object> updateParams = new HashMap<>();
            updateParams.put("userId", updateDTO.getUserId());

            if (!Objects.isNull(updateDTO.getRealName())) {
                updateParams.put("realName", updateDTO.getRealName());
            }
            if (!Objects.isNull(updateDTO.getNickName())) {
                updateParams.put("nickName", updateDTO.getNickName());
            }
            if (!Objects.isNull(updateDTO.getPhone())) {
                updateParams.put("phone", updateDTO.getPhone());
            }
            if (!Objects.isNull(updateDTO.getEmail())) {
                updateParams.put("email", updateDTO.getEmail());
            }
            if (!Objects.isNull(updateDTO.getGender())) {
                updateParams.put("gender", updateDTO.getGender());
            }
            if (!Objects.isNull(updateDTO.getNativePlace())) {
                updateParams.put("nativePlace", updateDTO.getNativePlace());
            }
            if (!Objects.isNull(updateDTO.getAddress())) {
                updateParams.put("address", updateDTO.getAddress());
            }
            if (!Objects.isNull(updateDTO.getEducation())) {
                updateParams.put("education", updateDTO.getEducation());
            }
            if (!Objects.isNull(updateDTO.getNation())) {
                updateParams.put("nation", updateDTO.getNation());
            }

            // 3. 执行更新（替换为SqlService更新）
            int affectedRows = SqlService.updateData(SqlEnums.UPDATE_USER_INFO.getSqlId(), updateParams);

            if (affectedRows <= 0) {
                log.error("更新用户信息失败，用户ID：{}", updateDTO.getUserId());
                return BaseResponse.error(ErrorCode.USER_PROFILE_UPDATE_FAILED);
            }

            log.info("更新用户信息成功，用户ID：{}", updateDTO.getUserId());
            return BaseResponse.success();

        } catch (Exception e) {
            log.error("更新用户信息异常，用户ID：{}", updateDTO.getUserId(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "更新用户信息过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Void> updateSecurityQuestions(SecurityQuestionDTO questionDTO) {
        log.info("更新安全问题，用户ID：{}", questionDTO.getUserId());

        try {
            // 1. 先删除旧的安全问题（替换为SqlService更新）
            Map<String, Object> deleteParams = new HashMap<>();
            deleteParams.put("userId", questionDTO.getUserId());

            SqlService.updateData(SqlEnums.DELETE_SECURITY_QUESTIONS.getSqlId(), deleteParams);

            // 2. 保存新的安全问题
            List<Map<String, Object>> questions = new ArrayList<>();

            if (!Objects.isNull(questionDTO.getQuestion1()) && !Objects.isNull(questionDTO.getAnswer1())) {
                Map<String, Object> q1 = new HashMap<>();
                q1.put("recoveryId", idGen.nextId());
                q1.put("userId", questionDTO.getUserId());
                q1.put("question", questionDTO.getQuestion1());
                q1.put("answer", generatePasswordHash(questionDTO.getAnswer1()));
                q1.put("status", "1");
                q1.put("delFlag", "01");
                questions.add(q1);
            }

            if (!Objects.isNull(questionDTO.getQuestion2()) && !Objects.isNull(questionDTO.getAnswer2())) {
                Map<String, Object> q2 = new HashMap<>();
                q2.put("recoveryId", idGen.nextId());
                q2.put("userId", questionDTO.getUserId());
                q2.put("question", questionDTO.getQuestion2());
                q2.put("answer", generatePasswordHash(questionDTO.getAnswer2()));
                q2.put("status", "1");
                q2.put("delFlag", "01");
                questions.add(q2);
            }

            if (!Objects.isNull(questionDTO.getQuestion3()) && !Objects.isNull(questionDTO.getAnswer3())) {
                Map<String, Object> q3 = new HashMap<>();
                q3.put("recoveryId", idGen.nextId());
                q3.put("userId", questionDTO.getUserId());
                q3.put("question", questionDTO.getQuestion3());
                q3.put("answer", generatePasswordHash(questionDTO.getAnswer3()));
                q3.put("status", "1");
                q3.put("delFlag", "01");
                questions.add(q3);
            }

            if (!questions.isEmpty()) {
                // 替换为SqlService批量新增
                SqlService.batchInsertData(SqlEnums.BATCH_INSERT_SECURITY_QUESTIONS.getSqlId(), questions);
            }

            log.info("更新安全问题成功，用户ID：{}，问题数量：{}", questionDTO.getUserId(), questions.size());
            return BaseResponse.success();

        } catch (Exception e) {
            log.error("更新安全问题异常，用户ID：{}", questionDTO.getUserId(), e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "更新安全问题过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Boolean> checkUsernameExists(String loginName) {
        log.info("检查用户名是否存在：{}", loginName);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("loginName", loginName);
            params.put("delFlag", "01"); // 只检查未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> user = SqlService.getData(SqlEnums.CHECK_USERNAME_EXISTS.getSqlId(), params, Map.class);

            boolean exists = user != null;

            log.info("用户名{}存在：{}", loginName, exists);
            return BaseResponse.success(exists);

        } catch (Exception e) {
            log.error("检查用户名是否存在异常：{}", loginName, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "检查用户名过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Boolean> checkIdCardExists(String idCard) {
        log.info("检查身份证号是否存在：{}", idCard);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("idCard", idCard);
            params.put("delFlag", "01"); // 只检查未删除的用户

            // 替换为SqlService查询单条
            Map<String, Object> user = SqlService.getData(SqlEnums.CHECK_IDCARD_EXISTS.getSqlId(), params, Map.class);

            boolean exists = user != null;

            log.info("身份证号{}存在：{}", idCard, exists);
            return BaseResponse.success(exists);

        } catch (Exception e) {
            log.error("检查身份证号是否存在异常：{}", idCard, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "检查身份证号过程中发生系统错误");
        }
    }

    @Override
    public BaseResponse<Void> logout(String token) {
        log.info("用户登出，token：{}", token);

        try {
            // TODO: 这里应该实现token失效逻辑，比如将token加入黑名单
            // 目前只是记录日志

            log.info("用户登出成功，token：{}", token);
            return BaseResponse.success();

        } catch (Exception e) {
            log.error("用户登出异常，token：{}", token, e);
            return BaseResponse.error(ErrorCode.SYSTEM_ERROR, "用户登出过程中发生系统错误");
        }
    }

    /**
     * 刷新token
     * @param refreshToken
     * @return
     */
    @Override
    public BaseResponse<Map<String, Object>> refreshToken(String refreshToken) {
        // 验证 refreshToken 是否有效
        if (jwtUtil.validateToken(refreshToken)) {
            String loginName = jwtUtil.getUsernameFromToken(refreshToken);
            Map<String, Object> result = new HashMap<>();
            String accessToken = jwtUtil.generateAccessToken(loginName);
            result.put("token", accessToken);
            return  BaseResponse.success(result);
        }
        throw new RuntimeException("刷新 Token 无效");
    }
}