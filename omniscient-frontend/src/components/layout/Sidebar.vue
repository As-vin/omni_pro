<template>
  <div class="sidebar">
    <div class="user-info">
      <div class="avatar">Ky</div>
      <div class="user-details">
        <h3>As.Ky</h3>
        <p>系统管理员</p>
      </div>
    </div>
    
    <div class="nav-menu">
      <div
        v-for="(item, index) in menuItems"
        :key="index"
        class="nav-item"
        :class="{ 'active': activeIndex === index }"
        @click="handleNavClick(index, item)"
      >
        <div class="nav-icon">{{ item.icon }}</div>
        <div class="nav-text">{{ item.text }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeIndex = ref(0)

const menuItems = [
  { icon: '📊', text: '仪表盘', path: '/dashboard' },
  { icon: '🔍', text: '数据分析', path: '/analysis' },
  { icon: '⚙️', text: '系统设置', path: '/system' },
  { icon: '👥', text: '用户管理', path: '/users' },
  { icon: '📈', text: '性能监控', path: '/monitor' },
  { icon: '🔒', text: '安全中心', path: '/security' },
  { icon: '📚', text: '帮助文档', path: '/help' }
]

const handleNavClick = (index, item) => {
  activeIndex.value = index
  if (item.path) {
    router.push(item.path)
  }
}
</script>

<style lang="scss" scoped>
.sidebar {
  width: 190px;
  background: var(--color-sidebar-bg);
  padding: var(--spacing-xl) var(--spacing-lg);
  display: flex;
  flex-direction: column;
  
  .user-info {
    display: flex;
    align-items: center;
    padding-bottom: var(--spacing-xl);
    border-bottom: 1px solid rgba-from-color('white', 0.1);
    margin-bottom: var(--spacing-xl);
    
    .avatar {
      width: 60px;
      height: 60px;
      background: var(--gradient-primary);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: var(--color-white);
      font-weight: 600;
      font-size: 20px;
      margin-right: var(--spacing-base);
    }
    
    .user-details {
      h3 {
        color: get-color('white');
        font-size: 18px;
        font-weight: 500;
        margin-bottom: var(--spacing-xs);
      }
      
      p {
        color: rgba-from-color('white', 0.7);
        font-size: 12px;
      }
    }
  }
  
  .nav-menu {
    flex: 1;
    
    .nav-item {
      color: rgba-from-color('white', 0.8);
      padding: var(--spacing-base) var(--spacing-lg);
      border-radius: var(--border-radius-base);
      margin-bottom: var(--spacing-xs);
      display: flex;
      align-items: center;
      transition: all 0.2s;
      cursor: pointer;
      
      &:hover {
        background-color: rgba-from-color('white', 0.1);
        color: get-color('white');
      }
      
      &.active {
        background-color: rgba-from-color('primary', 0.2);
        color: get-color('white');
        border-left: 3px solid get-color('primary');
      }
      
      .nav-icon {
        margin-right: var(--spacing-base);
        font-size: 18px;
      }
      
      .nav-text {
        font-size: 17px;
        font-weight: normal;
      }
    }
  }
}
</style>