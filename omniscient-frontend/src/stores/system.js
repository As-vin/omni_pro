/*
 * @Author: sjw
 * @Date: 2025-12-12 20:02:19
 * @LastEditTime: 2025-12-12 20:10:18
 * @Description: 
 * @FilePath: \omniscient-frontend\src\stores\system.js
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useSystemStore = defineStore('system', {
  state: () => ({
    sidebarCollapsed: false,
    theme: 'light',
    systemStats: {
      dataProcessed: 1247893,
      responseTime: 128,
      safeDays: 247,
      onlineUsers: 1248
    },
    recentActivities: [
      { time: '10:24 AM', content: '用户 李明 执行了数据分析任务' },
      { time: '09:45 AM', content: '智能监控模块 检测到异常并自动修复' },
      { time: '08:30 AM', content: '系统完成每日数据备份，耗时 3分42秒' },
      { time: '昨天 23:15', content: '系统维护完成，所有服务已恢复正常' }
    ]
  }),
  
  getters: {
    isSidebarCollapsed: (state) => state.sidebarCollapsed,
    getSystemStats: (state) => state.systemStats,
    getRecentActivities: (state) => state.recentActivities
  },
  
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    
    updateSystemStats(stats) {
      this.systemStats = { ...this.systemStats, ...stats }
    },
    
    addActivity(activity) {
      this.recentActivities.unshift(activity)
      if (this.recentActivities.length > 10) {
        this.recentActivities.pop()
      }
    }
  }
})