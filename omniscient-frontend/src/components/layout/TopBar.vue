<template>
  <div class="top-bar">
    <div class="art-text">
      <span 
        v-for="(char, index) in characters" 
        :key="index"
        :class="['char', `char-${char}`]"
        @mouseenter="handleMouseEnter"
        @mouseleave="handleMouseLeave"
        :ref="el => { if (el) charRefs[index] = el }"
      >
        {{ char }}
      </span>
    </div>
    
    <div class="top-bar-actions">
      <!-- 通知按钮 -->
      <div class="action-btn notification-btn" @click="toggleNotifications">
        <div class="notification-icon">
          <span>🔔</span>
          <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
        </div>
        <transition name="slide-down">
          <div v-if="showNotifications" class="notifications-panel">
            <div class="notifications-header">
              <h4>通知</h4>
              <span class="mark-all-read" @click.stop="markAllRead">全部已读</span>
            </div>
            <div class="notifications-list">
              <div 
                v-for="(notification, index) in notifications" 
                :key="index"
                class="notification-item"
                :class="{ 'unread': !notification.read }"
                @click="markAsRead(index)"
              >
                <div class="notification-icon">{{ notification.icon }}</div>
                <div class="notification-content">
                  <div class="notification-title">{{ notification.title }}</div>
                  <div class="notification-time">{{ notification.time }}</div>
                </div>
              </div>
            </div>
            <div class="notifications-footer">
              <span @click="viewAllNotifications">查看全部</span>
            </div>
          </div>
        </transition>
      </div>
      
      <!-- 用户信息 -->
      <div class="user-info" @click="toggleUserMenu">
        <div class="avatar"><img  src="/login/HPG_CX.png"  class="system-icon" style="width: 30px;"></div>
        <div class="user-details">
          <span class="user-name">{{ userInfo.nickName || '昵称' }}</span>
          <span class="user-role">{{ userInfo.realName || '你的名称' }}</span>
        </div>
        <span class="dropdown-arrow">▼</span>
        
        <transition name="slide-down">
          <div v-if="showUserMenu" class="user-menu">
            <div class="user-menu-header">
              <div class="menu-avatar"><img  src="/login/HPG_CX.png"  class="system-icon" style="width: 45px;"></div>
              <div class="menu-user-info">
                <div class="menu-user-name">{{ userInfo.realName || '你的名称' }}</div>
                <div class="menu-user-email">{{ userInfo.email || userInfo.loginName || 'admin@system.com' }}</div>
              </div>
            </div>
            <div class="user-menu-items">
              <div class="menu-item" @click="goToProfile">
                <span class="menu-icon">👤</span>
                <span class="menu-text">个人中心</span>
              </div>
              <div class="menu-item" @click="goToSettings">
                <span class="menu-icon">⚙️</span>
                <span class="menu-text">账户设置</span>
              </div>
              <div class="menu-divider"></div>
              <div class="menu-item logout" @click="handleLogout">
                <span class="menu-icon">🚪</span>
                <span class="menu-text">退出登录</span>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const props = defineProps({
  text: {
    type: String,
    default: '全方位自研智慧系统'
  }
})

const characters = ref(props.text.split(''))
const charRefs = ref([])

let hue = 0
let animationFrame = null

// 鼠标交互
const handleMouseEnter = (event) => {
  event.target.style.transform = 'translateY(-5px)'
}

const handleMouseLeave = (event) => {
  event.target.style.transform = 'translateY(0)'
}

// 更新渐变色彩
const updateGradient = () => {
  hue = (hue + 0.5) % 360
  const color1 = `hsl(${hue}, 70%, 50%)`
  const color2 = `hsl(${(hue + 40) % 360}, 70%, 50%)`
  
  const gradientChars = document.querySelectorAll('.char-自, .char-研')
  gradientChars.forEach(char => {
    char.style.background = `linear-gradient(90deg, ${color1} 0%, ${color2} 100%)`
    char.style.webkitBackgroundClip = 'text'
    char.style.backgroundClip = 'text'
  })
  
  animationFrame = requestAnimationFrame(updateGradient)
}

onUnmounted(() => {
  if (animationFrame) {
    cancelAnimationFrame(animationFrame)
  }
})

const router = useRouter()

// Logo相关状态
const currentLogo = ref('☇')
const logoAnimating = ref(false)
const logoHovered = ref(false)
const logoOptions = ['☇', '⚡', '🔮', '🌀', '🌟', '💎', '🌐', '🔭']

// 标题动画相关
const titleHue = ref(0)
const titleAnimation = ref(null)
const isTitleHovered = ref(false)
const hoveredCharIndex = ref(-1)

// 通知相关状态
const showNotifications = ref(false)
const unreadCount = ref(3)
const notifications = ref([
  { icon: '📊', title: '系统性能报告已生成', time: '刚刚', read: false },
  { icon: '🔔', title: '有新用户注册', time: '10分钟前', read: false },
  { icon: '⚠️', title: '磁盘空间即将不足', time: '1小时前', read: true },
  { icon: '✅', title: '数据备份完成', time: '今天 08:30', read: true },
  { icon: '👥', title: '团队成员邀请', time: '昨天', read: true }
])

// 用户菜单状态
const showUserMenu = ref(false)

// 用户信息默认值（可以从store或localStorage获取）
const userInfo = ref({
  nickName:'',
  realName: '',
  loginName: '',
  role: '',
  email: ''
})

// 计算属性
const unreadNotifications = computed(() => notifications.value.filter(n => !n.read).length)


const loadLogoFromStorage = () => {
  const savedLogo = localStorage.getItem('systemLogo')
  if (savedLogo && logoOptions.includes(savedLogo)) {
    currentLogo.value = savedLogo
  }
}


const stopTitleAnimation = () => {
  isTitleHovered.value = false
  hoveredCharIndex.value = -1
  if (titleAnimation.value) {
    clearInterval(titleAnimation.value)
    titleAnimation.value = null
  }
}

// 通知相关方法
const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value
  if (showUserMenu.value) showUserMenu.value = false
}

const markAsRead = (index) => {
  notifications.value[index].read = true
  unreadCount.value = unreadNotifications.value
}

const markAllRead = () => {
  notifications.value.forEach(n => n.read = true)
  unreadCount.value = 0
}

const viewAllNotifications = () => {
  console.log('查看全部通知')
  showNotifications.value = false
  // 这里可以跳转到通知页面
}

// 用户菜单方法
const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value
  if (showNotifications.value) showNotifications.value = false
}

const goToProfile = () => {
  console.log('跳转到个人中心')
  showUserMenu.value = false
  // 这里可以跳转到个人中心页面
}

const goToSettings = () => {
  console.log('跳转到账户设置')
  showUserMenu.value = false
  // 这里可以跳转到设置页面
}

const handleLogout = () => {
  // if (confirm('确定要退出登录吗？')) {}
  localStorage.removeItem('user')
  localStorage.removeItem('token')
  // localStorage.clear();
  showUserMenu.value = false
  // 2. 跳转到登录页，并携带 logout=true 参数（关键！）
  // 这个参数会被登录页识别，从而默认展示登录框面
  router.push({ 
    path: '/login', 
    query: { logout: 'true' }
  })
    
    ElMessage.success('退出登录成功！')
}

// 点击外部关闭菜单
const handleClickOutside = (event) => {
  const userMenu = document.querySelector('.user-info')
  const notificationsBtn = document.querySelector('.notification-btn')
  
  if (showUserMenu.value && !userMenu.contains(event.target)) {
    showUserMenu.value = false
  }
  
  if (showNotifications.value && !notificationsBtn.contains(event.target)) {
    showNotifications.value = false
  }
}

// 生命周期
onMounted(() => {
  loadLogoFromStorage()
  // 从localStorage加载用户信息
  const savedUser = localStorage.getItem('user')
  if (savedUser) {
    const parsedUser = JSON.parse(savedUser)
    // 兼容嵌套结构
    const userData = parsedUser.userInfo || parsedUser
    userInfo.value = userData
  }

  // 监听用户信息更新事件
  window.addEventListener('userInfoUpdated', handleUserInfoUpdate)
  
  // 更新未读通知数量
  unreadCount.value = unreadNotifications.value
  
  // 添加点击外部关闭菜单的监听
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  window.removeEventListener('userInfoUpdated', handleUserInfoUpdate)

  stopTitleAnimation()
  document.removeEventListener('click', handleClickOutside)

})

// 更新用户信息
const handleUserInfoUpdate = (event) => {
  const newInfo = event.detail.userInfo || event.detail
  userInfo.value = { ...userInfo.value, ...newInfo }
}

// 监听logo变化保存到所有页面
watch(currentLogo, (newLogo) => {
  // 可以通过事件总线或store通知其他组件
  window.dispatchEvent(new CustomEvent('logoChanged', { detail: newLogo }))
})
</script>

<style lang="scss" scoped>

.top-bar {
  height: 70px;
  border-bottom: 1px solid rgba(vars.get-gray(2), 0.8);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 vars.$spacing-xl;
  background: rgba(vars.get-color('white'), 0.95);
  backdrop-filter: blur(10px);
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.05);
  
  .system-name-display {
    display: flex;
    align-items: center;
    gap: vars.$spacing-base;
  }
  
  .top-bar-actions {
    display: flex;
    align-items: center;
    gap: vars.$spacing-base;
    
    .action-btn {
      position: relative;
      
      &.notification-btn {
        .notification-icon {
          position: relative;
          width: 40px;
          height: 40px;
          @include mixins.flex-center;
          background: rgba(vars.get-gray(1), 0.8);
          border-radius: 50%;
          cursor: pointer;
          transition: all 0.3s ease;
          font-size: 18px;
          
          &:hover {
            background: rgba(vars.get-color('primary'), 0.1);
            transform: scale(1.05);
          }
          
          .notification-badge {
            position: absolute;
            top: -2px;
            right: -2px;
            background: vars.get-color('error');
            color: vars.get-color('white');
            font-size: 11px;
            font-weight: bold;
            min-width: 18px;
            height: 18px;
            border-radius: 9px;
            @include mixins.flex-center;
            padding: 0 4px;
            animation: pulse 2s infinite;
          }
        }
        
        .notifications-panel {
          position: absolute;
          top: 50px;
          right: 0;
          width: 320px;
          background: vars.get-color('white');
          border-radius: vars.$border-radius-lg;
          box-shadow: 
            0 10px 40px rgba(0, 0, 0, 0.15),
            0 0 0 1px rgba(0, 0, 0, 0.05);
          z-index: 1001;
          overflow: hidden;
          
          .notifications-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: vars.$spacing-lg;
            border-bottom: 1px solid vars.get-gray(2);
            
            h4 {
              margin: 0;
              font-size: 16px;
              color: vars.get-gray(7);
            }
            
            .mark-all-read {
              font-size: 13px;
              color: vars.get-color('primary');
              cursor: pointer;
              padding: 4px 8px;
              border-radius: 4px;
              
              &:hover {
                background: rgba(vars.get-color('primary'), 0.1);
              }
            }
          }
          
          .notifications-list {
            max-height: 300px;
            overflow-y: auto;
            
            .notification-item {
              display: flex;
              align-items: center;
              padding: vars.$spacing-base vars.$spacing-lg;
              border-bottom: 1px solid vars.get-gray(1);
              cursor: pointer;
              transition: background-color 0.2s;
              
              &:hover {
                background: vars.get-gray(1);
              }
              
              &.unread {
                background: rgba(vars.get-color('primary'), 0.03);
                
                .notification-title {
                  font-weight: 600;
                }
              }
              
              &:last-child {
                border-bottom: none;
              }
              
              .notification-icon {
                width: 32px;
                height: 32px;
                @include mixins.flex-center;
                background: rgba(vars.get-gray(2), 0.6);
                border-radius: 8px;
                margin-right: vars.$spacing-base;
                font-size: 16px;
              }
              
              .notification-content {
                flex: 1;
                
                .notification-title {
                  font-size: 14px;
                  color: vars.get-gray(7);
                  margin-bottom: 2px;
                }
                
                .notification-time {
                  font-size: 12px;
                  color: vars.get-gray(5);
                }
              }
            }
          }
          
          .notifications-footer {
            padding: vars.$spacing-base vars.$spacing-lg;
            text-align: center;
            border-top: 1px solid vars.get-gray(1);
            
            span {
              font-size: 13px;
              color: vars.get-color('primary');
              cursor: pointer;
              padding: 6px 12px;
              border-radius: 4px;
              
              &:hover {
                background: rgba(vars.get-color('primary'), 0.1);
              }
            }
          }
        }
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: vars.$spacing-sm;
      padding: 8px 12px;
      border-radius: vars.$border-radius-lg;
      cursor: pointer;
      position: relative;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(vars.get-gray(1), 0.8);
        
        .dropdown-arrow {
          transform: rotate(180deg);
        }
      }
      
      .avatar {
        width: 36px;
        height: 36px;
        background: var(--gradient-primary);
        border-radius: 50%;
        @include mixins.flex-center;
        color: vars.get-color('white');
        font-weight: 600;
        font-size: 16px;
        flex-shrink: 0;
      }
      
      .user-details {
        display: flex;
        flex-direction: column;
        
        .user-name {
          font-size: 14px;
          font-weight: 600;
          color: vars.get-gray(7);
          line-height: 1.2;
        }
        
        .user-role {
          font-size: 11px;
          color: vars.get-gray(5);
          line-height: 1.2;
        }
      }
      
      .dropdown-arrow {
        font-size: 10px;
        color: vars.get-gray(4);
        margin-left: 4px;
        transition: transform 0.3s ease;
      }
      
      .user-menu {
        position: absolute;
        top: 56px;
        right: 0;
        width: 280px;
        background: vars.get-color('white');
        border-radius: vars.$border-radius-lg;
        box-shadow: 
          0 10px 40px rgba(0, 0, 0, 0.15),
          0 0 0 1px rgba(0, 0, 0, 0.05);
        z-index: 1001;
        overflow: hidden;
        
        .user-menu-header {
          display: flex;
          align-items: center;
          padding: vars.$spacing-lg;
          background: linear-gradient(135deg, 
            rgba(vars.get-color('primary'), 0.1) 0%, 
            rgba(vars.get-color('secondary'), 0.1) 100%
          );
          border-bottom: 1px solid vars.get-gray(2);
          
          .menu-avatar {
            width: 48px;
            height: 48px;
            background: var(--gradient-primary);
            border-radius: 50%;
            @include mixins.flex-center;
            color: vars.get-color('white');
            font-weight: 600;
            font-size: 20px;
            margin-right: vars.$spacing-base;
          }
          
          .menu-user-info {
            flex: 1;
            
            .menu-user-name {
              font-size: 16px;
              font-weight: 600;
              color: vars.get-gray(7);
              margin-bottom: 2px;
            }
            
            .menu-user-email {
              font-size: 12px;
              color: vars.get-gray(5);
            }
          }
        }
        
        .user-menu-items {
          padding: vars.$spacing-sm 0;
          
          .menu-item {
            display: flex;
            align-items: center;
            padding: 12px vars.$spacing-lg;
            cursor: pointer;
            transition: all 0.2s ease;
            
            &:hover {
              background: rgba(vars.get-gray(1), 0.8);
            }
            
            &.logout {
              color: vars.get-color('error');
              
              &:hover {
                background: rgba(vars.get-color('error'), 0.1);
              }
            }
            
            .menu-icon {
              width: 24px;
              font-size: 16px;
              margin-right: vars.$spacing-base;
            }
            
            .menu-text {
              font-size: 14px;
              color: vars.get-gray(7);
            }
          }
          
          .menu-divider {
            height: 1px;
            background: vars.get-gray(2);
            margin: vars.$spacing-sm 0;
          }
        }
      }
    }
  }
}

// 动画定义
@keyframes logoSpin {
  0% {
    transform: scale(1) rotate(0deg);
  }
  50% {
    transform: scale(1.2) rotate(180deg);
  }
  100% {
    transform: scale(1) rotate(360deg);
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s vars.$ease-out-back;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

// 响应式调整
@media (max-width: 768px) {
  .top-bar {
    padding: 0 vars.$spacing-base;
    
    .system-name-display {
      .system-title {
        font-size: 20px;
      }
    }
    
    .top-bar-actions {
      .user-info {
        .user-details {
          display: none;
        }
      }
    }
  }
}



.art-text {
  position: relative;
  font-size: 0;
  letter-spacing: 0;
}

.char {
  display: inline-block;
  font-weight: 500;
  font-size: 43px;
  line-height: 1;
  color: #222;
  position: relative;
  transition: all 0.3s ease;
  margin: 0 5px;
  cursor: default;
}

/* 特殊处理部分字符 */
.char-全, .char-方, .char-位 {
  color: #2c3e50;
}

.char-自, .char-研 {
  background: linear-gradient(90deg, #4b6cb7 0%, #7b4397 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  position: relative;
}

.char-智, .char-慧 {
  color: #3498db;
}

.char-系, .char-统 {
  color: #2c3e50;
}

@media (max-width: 900px) {
  .char {
    font-size: 62px;
  }
}

@media (max-width: 700px) {
  .char {
    font-size: 48px;
  }
  
  .connector {
    display: none;
  }
}

@media (max-width: 500px) {
  .char {
    font-size: 36px;
    margin: 0 1px;
  }
}

</style>