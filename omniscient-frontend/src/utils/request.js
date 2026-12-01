/*
 * @Author: sjw
 * @Date: 2025-12-12 20:02:38
 * @LastEditTime: 2026-01-03 01:23:48
 * @Description: 统一拦截器，不用每个js接口上都定义 response error了
 * @FilePath: \omniscient-frontend\src\utils\request.js
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import {SUCCESS_CODES,TOKEN_EXPIRED_CODE} from '@/utils/constants'

// 创建axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 全局开启跨域携带 Cookie
service.defaults.withCredentials = true

// ======== 白名单：不需要 Token 的接口 ========
const requestWhiteList = [
  '/user/login',                    // 登录
  '/user/register',                 // 注册
  '/user/resetPassword',            // 重置密码
  '/user/securityQuestions',        // 询找回密码的安全问题
  '/user/verifySecurityQuestion',   // 验证安全问题答案
  '/user/updateSecurityQuestions',  // 更新安全问题
  '/user/registerValidate',         // 用户注册时身份信息验证
  '/user/logout'                    // 登出
]

//第二步：请求拦截器：添加token 兼容平铺 & 嵌套）
service.interceptors.request.use(
  (config) => {
    if (requestWhiteList.includes(config.url)) {
      return config
    }

    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`

      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          const user = JSON.parse(userStr)

          // 兼容平铺和嵌套结构
          let userId = user.userInfo?.userId || user.userId

          if (userId) {
            config.headers['X-User-Id'] = String(userId)
          }
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
    }

    return config
  },
  (error) => Promise.reject(error)
)

//第四步： 响应拦截器（处理响应结果）：统一处理 HTTP 错误 & 业务错误
service.interceptors.response.use(
  response => {
    const res = response.data
    // 白名单接口直接返回数据，不做 code 校验
    if (requestWhiteList.includes(response.config.url)) {
      return res
    }
    if (!SUCCESS_CODES.includes(res.code)) {
      if (res.code === TOKEN_EXPIRED_CODE) {
        ElMessage.error('登录已过期，请重新登录')
      } else {
        ElMessage.error(res.message || '业务请求失败')
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    const { response } = error
    
    if (response) {
      switch (response.status) {
        case 400:
          // token过期，清除token并跳转到登录页
          const authStore = useAuthStore()
          authStore.logout()
          ElMessage.error('登录已过期，请重新登录')
          break
        case 401:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(error.message || '请求失败')
      }
    } else {
      ElMessage.error('网络异常，请联系管理员')
    }
    
    return Promise.reject(error)
  }
)

export default service