/*
 * @Author: sjw
 * @Date: 2025-12-12 20:02:49
 * @LastEditTime: 2026-01-03 01:35:37
 * @Description: 全局常量定义，全局使用这些常量值，不用多个文件重复搜索修改
 * 可通过 import { SYSTEM_NAME, SYSTEM_VERSION, COMPANY_NAME, COPYRIGHT_YEAR} from '@/utils/constants'
 * @FilePath: \omniscient-frontend\src\utils\constants.js
 */
export const SYSTEM_NAME = '全方位自研智慧系统' // 系统名称
export const SYSTEM_VERSION = 'V1.0.0' // 当前版本
export const COMPANY_NAME = '这里有只猫🐱' // 可修改成公司地址或公司名称
export const COPYRIGHT_YEAR = new Date().getFullYear()  //当前年份 - 用于版权信息

// 请求成功
export const SUCCESS_CODES = ['200', 200]
// 登录已过期
export const TOKEN_EXPIRED_CODE = 'U-01-001'