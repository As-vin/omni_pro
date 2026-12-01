<template>
  <div class="dashboard-container">
    <TopBar />
    
    <div class="dashboard-content">
      <Sidebar />
      
      <div class="main-content">
        <div class="content-area">
          <div class="welcome-section">
            <h2 class="welcome-title">欢迎使用全方位自研智慧系统</h2>
            <p class="welcome-subtitle">项目技术栈： 框架: Vue 3 + Composition API， 构建工具: Vite (快速构建和热重载)，
              UI组件库: Element Plus ， 路由: Vue Router，状态管理: Pinia，HTTP客户端: Axios，样式: SCSS + CSS变量， Node.js版本 v20.19.6 (LTS)
            </p>
          </div>
          
          <div class="stats-cards">
            <div class="stat-card" v-for="(stat, index) in statsList" :key="index">
              <div class="stat-icon" :class="`icon-${index + 1}`">
                {{ stat.icon }}
              </div>
              <div class="stat-title">{{ stat.title }}</div>
              <div class="stat-value">{{ stat.value }}</div>
            </div>
          </div>
          
          <div class="recent-activity">
            <h3 class="section-title">最近系统活动</h3>
            <div class="activity-list">
              <div class="activity-item" v-for="(activity, index) in activities" :key="index">
                <div class="activity-time">{{ activity.time }}</div>
                <div class="activity-content">{{ activity.content }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import TopBar from '@/components/layout/TopBar.vue'
import Sidebar from '@/components/layout/Sidebar.vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { updateUserNickname } from '@/router/user'

const statsList = [
  {
    icon: '📊',
    title: '今日处理数据量',
    value: '1,247,893'
  },
  {
    icon: '⚡',
    title: '系统响应速度',
    value: '128ms'
  },
  {
    icon: '🔐',
    title: '安全运行天数',
    value: '247天'
  },
  {
    icon: '👥',
    title: '在线用户数',
    value: '1,248'
  }
]

const activities = ref([
  { time: '10:24 AM', content: '用户 李明 执行了数据分析任务' },
  { time: '09:45 AM', content: '智能监控模块 检测到异常并自动修复' },
  { time: '08:30 AM', content: '系统完成每日数据备份，耗时 3分42秒' },
  { time: '昨天 23:15', content: '系统维护完成，所有服务已恢复正常' }
])

// 从 localStorage 获取用户信息
const userInfo = ref(JSON.parse(localStorage.getItem('user') || '{}'))

onMounted(() => {
  const savedUser = JSON.parse(localStorage.getItem('user') || '{}')
  const userData = savedUser.userInfo || savedUser
  userInfo.value = userData
  if (!userInfo.value.nickName || userInfo.value.nickName.trim() === '') {
    showNicknameDialog()
  }
})

// 弹窗设置昵称
const showNicknameDialog = () => {
  ElMessageBox.prompt(
    '给自己起一个响当当的称呼吧！',
    {
      confirmButtonText: '保存',
      cancelButtonText: '稍后设置',
      inputPlaceholder: '请输入昵称',
      center: true,
      inputValidator: (value) => {
        if (!value.trim()) {
          return '昵称不能为空！'
        }
        return true
      }
    }
  ).then(async ({ value }) => {
    const newNickname = value.trim()
    const loginName = userInfo.value.loginName
    try {
      // 调用后端接口保存昵称
      const res = await updateUserNickname({
        loginName: loginName,
        nickName: newNickname
      })
      if (res.success) {
        if (res.data && res.data.userInfo) {
          userInfo.value = res.data.userInfo
        } else {
          // 否则手动更新昵称
          userInfo.value.nickName = newNickname
        }
        localStorage.setItem('user', JSON.stringify(userInfo.value))

        // 通知 TopBar 更新显示
        window.dispatchEvent(new CustomEvent('userInfoUpdated', { 
          detail: { userInfo: userInfo.value }
        }))

        ElMessage.success('昵称设置成功！')
      } else {
        ElMessage.error(res.message || '昵称保存失败，请稍后重试')
      }
    } catch (error) {
      console.log(error)
      ElMessage.error('昵称保存失败，请稍后重试')
    }
  }).catch(() => {
    ElMessage.info('你可以稍后在个人中心设置昵称。')
  })
}

</script>

<style lang="scss" scoped>
.dashboard-container {
  height: 97vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  .dashboard-content {
    flex: 1;
    display: flex;
    overflow: hidden;
    
    .main-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      overflow: hidden;
      
      .content-area {
        flex: 1;
        padding: var(--spacing-xl);
        overflow-y: auto;
        background-color: get-gray(1);
        @include mixins.custom-scrollbar;
        
        .welcome-section {
          @include mixins.card-with-header;
          margin-bottom: var(--spacing-xl);
          position: relative;
          
          .welcome-title {
            font-size: 24px;
            font-weight: 600;
            color: get-gray(7);
            margin-bottom: var(--spacing-base);
          }
          
          .welcome-subtitle {
            font-size: 16px;
            color: get-gray(5);
            line-height: 1.6;
            max-width: 700px;
          }
        }
        
        .stats-cards {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
          gap: var(--spacing-lg);
          margin-bottom: var(--spacing-xl);
          
          .stat-card {
            @include mixins.card;
            transition: transform 0.3s;
            
            &:hover {
              transform: translateY(-5px);
            }
            
            .stat-icon {
              width: 50px;
              height: 50px;
              border-radius: 10px;
              @include mixins.flex-center;
              margin-bottom: var(--spacing-lg);
              font-size: 22px;
              
              &.icon-1 {
                background-color: rgba-from-color('primary', 0.1);
                color: get-color('primary');
              }
              
              &.icon-2 {
                background-color: rgba-from-color('secondary', 0.1);
                color: get-color('secondary');
              }
              
              &.icon-3 {
                background-color: rgba-from-color('info', 0.1);
                color: get-color('info');
              }
              
              &.icon-4 {
                background-color: rgba-from-color('success', 0.1);
                color: get-color('success');
              }
            }
            
            .stat-title {
              font-size: 14px;
              color: get-gray(5);
              margin-bottom: var(--spacing-sm);
            }
            
            .stat-value {
              font-size: 28px;
              font-weight: 700;
              color: get-gray(7);
            }
          }
        }
        
        .recent-activity {
          @include mixins.card;
          
          .section-title {
            font-size: 18px;
            font-weight: 600;
            color: get-gray(7);
            margin-bottom: var(--spacing-lg);
            display: flex;
            align-items: center;
            
            &::before {
              content: "";
              width: 4px;
              height: 18px;
              background: var(--gradient-primary);
              margin-right: var(--spacing-sm);
              border-radius: 2px;
            }
          }
          
          .activity-list {
            display: flex;
            flex-direction: column;
            
            .activity-item {
              display: flex;
              padding: var(--spacing-base) 0;
              border-bottom: 1px solid get-gray(2);
              
              &:last-child {
                border-bottom: none;
              }
              
              .activity-time {
                font-size: 13px;
                color: get-gray(4);
                min-width: 90px;
              }
              
              .activity-content {
                flex: 1;
                color: get-gray(6);
              }
            }
          }
        }
      }
    }
  }
}
</style>