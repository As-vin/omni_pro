/*
 * @Author: sjw
 * @Date: 2025-12-12 20:01:39
 * @LastEditTime: 2025-12-28 05:58:30
 * @Description: 
 * @FilePath: \omniscient-frontend\src\router\index.js
 */
import { createRouter, createWebHistory } from 'vue-router' 
import Login from '@/views/login/Login.vue' 
import Dashboard from '@/views/login/Dashboard.vue' 
import Register from '@/views/login/Register.vue' 
import ResetPassword from '@/views/login/ResetPassword.vue' 

const routes = [
  {
    path: '/',              // 匹配根路径
    redirect: '/login'      // 重定向到/login
  },
  {
    path: '/login',        // 路径
    name: 'Login',         // 路由名称
    component: Login,      // 对应组件：Login.vue
    meta: {                // 路由元信息
      title: '全方位自研智慧系统',  // 页面标题
      requiresAuth: false   // 不需要认证即可访问
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: {
      title: '全方位自研智慧系统',
      requiresAuth: true
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: {
      title: '全方位自研智慧系统',
      requiresAuth: false  //注册页面不需要登录
    }
  },
  {
    path: '/resetPassword',
    name: 'ResetPassword',
    component: ResetPassword,
    meta: {
      title: '全方位自研智慧系统',
      requiresAuth: false  //注册页面不需要登录
    }
  },
  {
    path: '/:pathMatch(.*)*',  // 匹配所有未定义的路径
    redirect: '/dashboard'      // 重定向到/dashboard
  }
]

const router = createRouter({
  history: createWebHistory(),  // 使用history模式
  routes                        // 路由配置数组
})

// 第一步：路由守卫,路由发生变化时，判断是否需要校验
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title
  }
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      next('/login')  // 没有token，跳转到登录页
    } else {
      next()          // 有token，允许访问
    }
  } else {
    next()            // 不需要认证，直接放行
  }
})

export default router