/*
 * @Author: sjw
 * @Date: 2025-12-12 20:02:12
 * @LastEditTime: 2025-12-12 22:12:40
 * @Description: 
 * @FilePath: \omniscient-frontend\src\stores\auth.js
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    token: null
  }),
  
  persist: true,
  
  getters: {
    isAuthenticated: (state) => !!state.token,
    userInfo: (state) => state.user
  },
  
  actions: {
    login(credentials) {
      return new Promise((resolve, reject) => {
        setTimeout(() => {
          if (credentials.username === 'admin' && credentials.password === 'admin123') {
            this.user = {
              id: 1,
              username: 'admin',
              name: '系统管理员',
              role: 'admin',
              avatar: 'Ky'
            }
            this.token = 'mock-jwt-token-' + Date.now()
            localStorage.setItem('token', this.token)
            localStorage.setItem('user', JSON.stringify(this.user))
            resolve({ success: true })
          } else {
            reject(new Error('账号或密码错误'))
          }
        }, 800)
      })
    },
    
    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
    
    initialize() {
      const token = localStorage.getItem('token')
      const user = localStorage.getItem('user')
      
      if (token && user) {
        this.token = token
        this.user = JSON.parse(user)
      }
    }
  }
})