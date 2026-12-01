/*
 * @Author: sjw
 * @Date: 2025-12-12 20:17:47
 * @LastEditTime: 2025-12-13 23:52:00
 * @Description: 
 * @FilePath: \omniscient-frontend\src\env.d.ts
 */
/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  readonly VITE_APP_TITLE: string
  readonly VITE_APP_VERSION: string
  readonly MODE: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}