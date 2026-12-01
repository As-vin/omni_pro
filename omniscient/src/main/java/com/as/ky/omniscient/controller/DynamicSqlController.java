package com.as.ky.omniscient.controller;

import com.as.ky.omniscient.config.SqlService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

/**
 * @ClassName DynamicSqlController
 * @Description TODO 动态SQL执行控制器
 * 接口设计原则：
 *  1. RESTful风格
 *  2. 统一响应格式
 *  3. 统一异常处理
 *  4. 参数验证
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 2.0
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/dynamic-sql")
public class DynamicSqlController {

    /**
     * 通用执行接口
     * POST /api/dynamic-sql/execute
     * 用途：执行任意类型的SQL（SELECT/INSERT/UPDATE/DELETE）
     *
     * @param map SQL执行请求对象
     * @return 统一格式的响应
     */
    @PostMapping("/execute")
    public ResponseEntity<?> execute(@Valid @RequestBody Map<String, Object> map) {
        logRequest("通用执行接口", map);
        Object result = null;
        String sqlType = map.get("sqlType").toString();
        Boolean returnSingle = (Boolean) map.get("returnSingle");
        String sqlId = map.get("sqlId").toString();
        Map<String, Object> params = (Map<String,Object>)map.get("params");
        List<Map<String, Object>> batchParams = (List<Map<String, Object>>) map.get("batchParams");
        // 根据SQL类型调用对应方法
        switch (sqlType.toUpperCase()) {
            case "SELECT":
                if (returnSingle) {
                    result = SqlService.getData(sqlId, params, Object.class);
                } else {
                    result = SqlService.getListData(sqlId, params, Object.class);
                }
                break;
            case "INSERT":
                if (batchParams != null && !batchParams.isEmpty()) {
                    result = SqlService.batchInsertData(sqlId, batchParams);
                } else {
                    result = SqlService.insertData(sqlId, params);
                }
                break;
            case "UPDATE":
                result = SqlService.updateData(sqlId, params);
                break;
            case "DELETE":
                result = SqlService.deleteData(sqlId, params);
                break;
            default:
                throw new RuntimeException("不支持的SQL类型：" + sqlType);
        }

        return ResponseEntity.ok(buildSuccessResponse(result, "执行成功"));
    }

    /**
     * 根据登录名查询用户（示例接口）
     * GET /api/dynamic-sql/usersByLoginName
     * 用途：演示查询多条数据
     *
     * @param loginName 登录名（URL参数）
     * @return 用户列表
     */
    @GetMapping("/usersByLoginName")
    public ResponseEntity<?> getUsersByLoginName(@RequestParam String loginName) {
        logRequest("根据登录名查询用户", loginName);

        Map<String, Object> params = new HashMap<>();
        params.put("loginName", loginName);
        // 调用SqlService查询列表
        List<Map<String, Object>> result = SqlService.getListData("select_user_info_by_loginname", params,
                (Class<Map<String, Object>>) (Class<?>) Map.class);

        return ResponseEntity.ok(buildSuccessResponse(result, "查询成功"));
    }

    /**
     * 查询单个用户（示例接口）
     * GET /api/dynamic-sql/userByLoginName
     *
     * @param loginName 登录名
     * @return 单个用户信息
     */
    @GetMapping("/userByLoginName")
    public ResponseEntity<?> getUserByLoginName(@RequestParam String loginName) {
        logRequest("查询单个用户", loginName);

        Map<String, Object> params = new HashMap<>();
        params.put("loginName", loginName);
        // 调用SqlService查询单条数据
        Map<String, Object> result = SqlService.getData("select_user_info_by_loginname", params, Map.class);

        return ResponseEntity.ok(buildSuccessResponse(result, "查询成功"));
    }

    /**
     * 查询用户数量（示例接口）
     * GET /api/dynamic-sql/userCount
     *
     * @param loginName 登录名（可选）
     * @return 用户数量
     */
    @GetMapping("/userCount")
    public ResponseEntity<?> getUserCount(@RequestParam(required = false) String loginName) {
        logRequest("查询用户数量", loginName);

        Map<String, Object> params = new HashMap<>();
        if (loginName != null) {
            params.put("loginName", loginName);
        }
        // 调用SqlService查询单值（复杂泛型适配）
        TypeReference<Map<String, Integer>> typeRef = new TypeReference<Map<String, Integer>>() {};
        Map<String, Integer> resultMap = SqlService.getData("select_user_count", params, typeRef);
        Integer result = resultMap != null ? resultMap.get("count") : 0;

        return ResponseEntity.ok(buildSuccessResponse(result, "查询成功"));
    }

    /**
     * 分页查询用户（示例接口）
     * GET /api/dynamic-sql/usersByPage
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @GetMapping("/usersByPage")
    public ResponseEntity<?> getUsersByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        logRequest("分页查询用户", "pageNum=" + pageNum + ", pageSize=" + pageSize);

        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        // 调用SqlService分页查询（无TypeReference版）
        PageInfo<Map<String, Object>> result = SqlService.getPageInfo(
                "select_user_list",
                params,
                (Class<Map<String, Object>>) (Class<?>) Map.class
        );
        return ResponseEntity.ok(buildSuccessResponse(result, "查询成功"));
    }

    /**
     * 新增用户（示例接口）
     * POST /api/dynamic-sql/addUser
     *
     * @param userData 用户数据（JSON格式）
     * @return 操作结果
     */
    @PostMapping("/addUser")
    public ResponseEntity<?> addUser(@RequestBody Map<String, Object> userData) {
        logRequest("新增用户", userData);

        // 调用SqlService新增数据
        int affectedRows = SqlService.insertData("insert_user_info", userData);

        Map<String, Object> result = new HashMap<>();
        result.put("affectedRows", affectedRows);
        result.put("message", "新增成功");

        return ResponseEntity.ok(buildSuccessResponse(result, "新增成功"));
    }

    /**
     * 批量新增用户（示例接口）
     * POST /api/dynamic-sql/batchAddUsers
     *
     * @param users 用户列表
     * @return 操作结果
     */
    @PostMapping("/batchAddUsers")
    public ResponseEntity<?> batchAddUsers(@RequestBody List<Map<String, Object>> users) {
        logRequest("批量新增用户", "用户数量: " + users.size());

        // 调用SqlService批量新增
        int affectedRows = SqlService.batchInsertData("insert_user_info", users);

        Map<String, Object> result = new HashMap<>();
        result.put("affectedRows", affectedRows);
        result.put("message", "批量新增成功");

        return ResponseEntity.ok(buildSuccessResponse(result, "批量新增成功"));
    }

    /**
     * 更新用户（示例接口）
     * PUT /api/dynamic-sql/updateUser
     *
     * @param userData 用户数据
     * @return 操作结果
     */
    @PutMapping("/updateUser")
    public ResponseEntity<?> updateUser(@RequestBody Map<String, Object> userData) {
        logRequest("更新用户", userData);

        // 调用SqlService更新数据
        int affectedRows = SqlService.updateData("update_user_info", userData);

        Map<String, Object> result = new HashMap<>();
        result.put("affectedRows", affectedRows);
        result.put("message", "更新成功");

        return ResponseEntity.ok(buildSuccessResponse(result, "更新成功"));
    }

    /**
     * 删除用户（示例接口）
     * DELETE /api/dynamic-sql/deleteUser
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/deleteUser")
    public ResponseEntity<?> deleteUser(@RequestParam String userId) {
        logRequest("删除用户", "userId=" + userId);

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        // 调用SqlService删除数据
        int affectedRows = SqlService.deleteData("delete_user_info", params);

        Map<String, Object> result = new HashMap<>();
        result.put("affectedRows", affectedRows);
        result.put("message", "删除成功");

        return ResponseEntity.ok(buildSuccessResponse(result, "删除成功"));
    }

    // ===================== 公共工具方法 =====================
    /**
     * 记录请求日志（优化为Slf4j）
     *
     * @param method 方法名
     * @param params 参数
     */
    private void logRequest(String method, Object params) {
        log.info("[{}] {} 请求参数: {}", new Date(), method, params);
    }

    /**
     * 构建成功响应
     *
     * @param data    业务数据
     * @param message 成功消息
     * @return 统一响应格式
     */
    private Map<String, Object> buildSuccessResponse(Object data, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("code", 200);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    /**
     * 构建错误响应
     *
     * @param code    错误码
     * @param message 错误消息
     * @return 统一响应格式
     */
    private Map<String, Object> buildErrorResponse(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("code", code);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    // ===================== 统一异常处理 =====================
    /**
     * 全局异常处理 - 处理所有未捕获的异常
     *
     * @param e 异常对象
     * @return 错误响应
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        log.error("[{}] 发生异常: {}", new Date(), e.getMessage(), e);
        Map<String, Object> response = buildErrorResponse(500, "服务器内部错误：" + e.getMessage());
        return ResponseEntity.status(500).body(response);
    }

    /**
     * 参数验证异常处理
     *
     * @param e 验证异常
     * @return 错误响应
     */
    @ExceptionHandler(javax.validation.ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationException(
            javax.validation.ConstraintViolationException e) {
        String message = e.getConstraintViolations().iterator().next().getMessage();
        Map<String, Object> response = buildErrorResponse(400, "参数验证失败: " + message);
        return ResponseEntity.status(400).body(response);
    }

    /**
     * 业务异常处理（适配SqlService抛出的RuntimeException）
     *
     * @param e 业务异常
     * @return 错误响应
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException e) {
        log.warn("[{}] 业务异常: {}", new Date(), e.getMessage());
        Map<String, Object> response = buildErrorResponse(400, e.getMessage());
        return ResponseEntity.status(400).body(response);
    }
}