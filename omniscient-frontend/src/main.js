// Vue 3 的核心创建函数
import { createApp } from 'vue'
// 状态管理库
import { createPinia } from 'pinia'
// Pinia 数据持久化插件
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
// UI 组件库
import ElementPlus from 'element-plus'
// 所有图标组件
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// Element Plus 的样式文件
import 'element-plus/dist/index.css'

// 根组件
import App from './App.vue'
// 路由配置
import router from './router'

// 创建 Vue 应用实例，以 App.vue 作为根组件
const app = createApp(App)

/*
注册所有Element Plus图标
将 Element Plus 的所有图标注册为全局组件
这样可以在任何组件中直接使用如 <el-icon><Edit /></el-icon>
*/
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 创建 Pinia 实例，Vue 3 官方推荐的状态管理库（类似 Vuex）
const pinia = createPinia()
// 使用持久化插件，自动将状态保存到 localStorage/sessionStorage
pinia.use(piniaPluginPersistedstate)

// 安装顺序通常：状态管理 → 路由 → UI 库
app.use(pinia)  // 注册 Pinia
app.use(router) // 注册路由
app.use(ElementPlus)  // 注册 Element Plus UI 库

// 将 Vue 应用挂载到 HTML 中 id 为 "app" 的元素上
// 对应 index.html 中的 <div id="app"></div>
app.mount('#app')


/****
 * 模块	作用	使用场景
  Vue 3	核心框架	构建用户界面
  Pinia	状态管理	全局数据共享（用户信息、主题等）
  Pinia持久化插件	数据持久化	页面刷新后保持数据（如登录状态）
  Element Plus	UI组件库	快速构建美观界面
  Vue Router	路由管理	页面跳转、路由守卫
  App.vue	根组件	应用的主要布局和结构
 */