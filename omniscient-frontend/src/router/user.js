/*
 * @Author: sjw
 * @Date: 2025-12-26
 * @Description: 用户接口封装
 * @FilePath: \omniscient-frontend\src\router\user.js
 */
import request from '@/utils/request'


// =====================第三步，接口调用 接口定义 =====================

/**
 * 用户登录
 * @param {Object} params - 登录参数
 * @param {string} params.loginName - 用户名
 * @param {string} params.password - 密码
 * @returns {Promise}
 */
export const userLogin = (params) => {
  return request.post('/user/login', params)
}

/**
 * 用户注册表单验证
 * @param {Object} params - 注册参数
 * @param {string} params.loginName - 用户名
 * @param {string} params.idCard - 身份证号
 * @returns {Promise}
 */
export const registerValidate = (params) => {
  return request.post('/user/registerValidate', params)
}

/**
 * 用户注册
 * @param {Object} params - 注册参数
 * @param {string} params.loginName - 用户名
 * @param {string} params.password - 密码
 * @param {string} params.realName - 真实姓名
 * @param {string} params.idCard - 身份证号
 * @param {string} params.phone - 手机号（可选）
 * @returns {Promise}
 */
export const userRegister = (params) => {
  return request.post('/user/register', params)
}

export const updateUserNickname = (params) => {
  return request.post('/user/updateInfo', params)
}

/**
 * 用户登出
 * @returns {Promise}
 */
export const userLogout = () => {
  return request.post('/user/logout')
}

/**
 * 重置密码
 * @param {Object} params - 重置密码参数
 * @param {number} params.userId - 用户ID
 * @param {string} params.oldPassword - 旧密码
 * @param {string} params.newPassword - 新密码
 * @returns {Promise}
 */
export const resetPassword = (params) => {
  return request.post('/user/resetPassword', params)
}

/**
 * 检查用户名是否存在
 * @param {string} loginName - 用户名
 * @returns {Promise}
 */
export const checkUsernameExists = (loginName) => {
  return request.get('/user/checkUsername', {
    params: { loginName }
  })
}

/**
 * 检查身份证号是否存在
 * @param {string} idCard - 身份证号
 * @returns {Promise}
 */
export const checkIdCardExists = (idCard) => {
  return request.get('/user/checkIdCard', {
    params: { idCard }
  })
}

/**
 * 获取当前用户信息
 * @returns {Promise}
 */
export const getCurrentUser = () => {
  return request.get('/user/current')
}

/**
 * 根据用户ID查询用户详情
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export const getUserById = (userId) => {
  return request.get(`/user/detail/${userId}`)
}

export default request