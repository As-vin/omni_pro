<template>
  <div class="login-container">
    <!-- 左侧动态背景区域（包含动态壁纸） -->
    <div class="login-background">
      <!-- 动态网格背景 -->
      <div class="dynamic-bg"></div>
      
      <!-- 动态壁纸区域 -->
      <div class="dynamic-wallpaper">
        <div class="wallpaper-container" ref="wallpaperContainer">
          <img 
            v-for="(wallpaper, index) in wallpapers" 
            :key="index"
            :src="`/wallpaper/${wallpaper}`"
            :class="['wallpaper-item', { 'active': currentWallpaperIndex === index }]"
            :alt="`动态壁纸 ${index + 1}`"
            @click="setCurrentWallpaper(index)"
          />
        </div>
        
        <!-- 壁纸控制按钮 -->
        <div class="wallpaper-controls">
          <div class="control-btn" @click="prevWallpaper" title="上一张">
            <span>◀</span>
          </div>
          <div class="wallpaper-info">
            <span class="current-index">{{ currentWallpaperIndex + 1 }} / {{ wallpapers.length }}</span>
            <span class="wallpaper-title">{{ getWallpaperTitle(currentWallpaperIndex) }}</span>
          </div>
          <div class="control-btn" @click="nextWallpaper" title="下一张">
            <span>▶</span>
          </div>
          <div 
            class="control-btn play-btn" 
            @click="toggleAutoPlay"
            :title="autoPlay ? '暂停轮播' : '开始轮播'"
          >
            <span>{{ autoPlay ? '❚❚' : '▶' }}</span>
          </div>
        </div>
        
        <!-- 壁纸缩略图预览 -->
        <div class="wallpaper-thumbnails">
          <div 
            v-for="(wallpaper, index) in wallpapers" 
            :key="index"
            class="thumbnail-item"
            :class="{ 'active': currentWallpaperIndex === index }"
            @click="setCurrentWallpaper(index)"
            @mouseenter="showThumbnailPreview(index)"
            @mouseleave="hideThumbnailPreview"
          >
            <img 
              :src="`/wallpaper/${wallpaper}`"
              :alt="`缩略图 ${index + 1}`"
            />
            <div class="thumbnail-overlay" v-if="currentWallpaperIndex === index">
              <span>✓</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 系统图标 -->
      <img src="/login/HPG_CX.png" alt="系统图标" class="background-image">
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-wrapper">
      <div class="login-card">
        <div class="login-header">
          <div class="system-logo" :class="{ 'animate': logoAnimating }" @click="toggleLogo">
            <span class="logo-icon">{{ systemLogo }}</span>
          </div>
          
          <div class="system-title-wrapper" @mouseenter="startTitleAnimation" @mouseleave="stopTitleAnimation">
            <h1 class="system-title">
              <span 
                v-for="(char, index) in systemNameChars" 
                :key="index" 
                :class="getCharClass(index)"
                :style="getCharStyle(index)"
                class="title-char"
              >
                {{ char }}
              </span>
            </h1>
            <div class="system-title-decoration"></div>
          </div>
        </div>
        
        <div class="login-form">
          <div class="form-group">
            <input
              v-model="username"
              type="text"
              placeholder="请输入账号"
              class="form-input"
              @keyup.enter="handleLogin"
            >
            <div class="input-icon">👤</div>
          </div>
          
          <div class="form-group">
            <input
              v-model="password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              class="form-input"
              @keyup.enter="handleLogin"
            >
            <div class="input-icon">🔒</div>
            <div 
              class="password-toggle-icon"
              @click="togglePasswordVisibility"
            >
              {{ showPassword ? '☹' : '☺' }}
            </div>
          </div>
          
          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" v-model="rememberMe">
              <span>记住我</span>
            </label>
            <el-link type="primary" @click="goToRegister">注册账号</el-link>
            <el-link type="primary" @click="goToForgetPwd">忘记密码</el-link>
          </div>
          
          <button
            class="login-btn"
            @click="handleLogin"
            :disabled="loading"
            :class="{ 'pulse': !loading }"
          >
            <span v-if="loading" class="loading-spinner"></span>
            <span v-else>登录系统</span>
          </button>
          
          <div class="login-footer">
            <p class="copyright">© {{ currentYear }} {{ companyName }} 版权所有</p>
            <p class="version">版本 {{ systemVersion }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 密码过期弹窗 -->
    <el-dialog
      v-model="showPasswordExpiredDialog"
      :title="dialogTitle"
      width="460px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      class="password-expired-dialog"
      @closed="handleDialogClosed"
      align-center
    >
      <div class="dialog-header-icon">
        <div class="icon-wrapper">
          <span class="icon">🔐</span>
        </div>
        <p class="dialog-subtitle">为了账户安全，请修改您的密码</p>
      </div>
      
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-position="top"
        class="password-change-form"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入当前使用的密码"
            show-password
            class="custom-input"
            @keyup.enter="handleConfirmPasswordChange"
          />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请设置新密码"
            show-password
            class="custom-input"
            @keyup.enter="handleConfirmPasswordChange"
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
            class="custom-input"
            @keyup.enter="handleConfirmPasswordChange"
          />
        </el-form-item>
        
        <div class="password-strength" v-if="passwordForm.newPassword">
          <div class="strength-label">密码强度：</div>
          <div class="strength-bar">
            <div 
              class="strength-segment" 
              :class="getStrengthClass(0)"
            ></div>
            <div 
              class="strength-segment" 
              :class="getStrengthClass(1)"
            ></div>
            <div 
              class="strength-segment" 
              :class="getStrengthClass(2)"
            ></div>
            <div 
              class="strength-segment" 
              :class="getStrengthClass(3)"
            ></div>
          </div>
          <div class="strength-text">{{ strengthText }}</div>
        </div>
        
        <div class="password-hint">
          <div class="hint-item" :class="{ 'valid': hasUpperCase }">
            <span class="hint-icon">{{ hasUpperCase ? '✓' : '○' }}</span>
            <span>大写字母 (A-Z)</span>
          </div>
          <div class="hint-item" :class="{ 'valid': hasLowerCase }">
            <span class="hint-icon">{{ hasLowerCase ? '✓' : '○' }}</span>
            <span>小写字母 (a-z)</span>
          </div>
          <div class="hint-item" :class="{ 'valid': hasNumber }">
            <span class="hint-icon">{{ hasNumber ? '✓' : '○' }}</span>
            <span>数字 (0-9)</span>
          </div>
          <div class="hint-item" :class="{ 'valid': hasSymbol }">
            <span class="hint-icon">{{ hasSymbol ? '✓' : '○' }}</span>
            <span>特殊符号 ( _ @ ! )</span>
          </div>
          <div class="hint-item" :class="{ 'valid': hasMinLength }">
            <span class="hint-icon">{{ hasMinLength ? '✓' : '○' }}</span>
            <span>至少8个字符</span>
          </div>
        </div>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button 
            class="cancel-btn"
            @click="handleCancelPasswordChange"
            :disabled="changingPassword"
          >
            取消
          </el-button>
          <el-button 
            class="confirm-btn"
            type="primary" 
            @click="handleConfirmPasswordChange"
            :loading="changingPassword"
            :disabled="!isFormValid"
          >
            {{ changingPassword ? '修改中...' : '确认修改' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 缩略图预览大图 -->
    <div 
      v-if="showPreview" 
      class="thumbnail-preview"
      @mouseleave="hideThumbnailPreview"
    >
      <img :src="`/wallpaper/${wallpapers[previewIndex]}`" alt="预览" />
      <div class="preview-info">
        <span>{{ getWallpaperTitle(previewIndex) }}</span>
        <span class="preview-size">{{ previewIndex + 1 }}/{{ wallpapers.length }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, reactive, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

// 响应式数据
const username = ref('admin')
const password = ref('admin123')
const rememberMe = ref(true)
const loading = ref(false)
const showPassword = ref(false)
const systemLogo = ref('Ky')
const logoAnimating = ref(false)
const logoOptions = ref(['As.Ky','Ky'])
const titleHue = ref(0)
const titleAnimation = ref(null)
const isTitleHovered = ref(false)

// 动态壁纸相关
const wallpapers = ref([
  'wallpaper1.png',
  'wallpaper2.png', 
  'wallpaper3.png',
  'wallpaper4.png',
  'wallpaper5.png'
])
const currentWallpaperIndex = ref(0)
const autoPlay = ref(true)
const autoPlayTimer = ref(null)
const wallpaperContainer = ref(null)
const showPreview = ref(false)
const previewIndex = ref(0)

// 壁纸标题映射
const wallpaperTitles = {
  'wallpaper1.jpg': '山脉日出',
  'wallpaper2.jpg': '城市夜景',
  'wallpaper3.jpg': '森林湖泊',
  'wallpaper4.jpg': '星空极光',
  'wallpaper5.jpg': '海滩日落'
}

// 密码过期相关
const showPasswordExpiredDialog = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref()

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算属性
const dialogTitle = computed(() => {
  return changingPassword.value ? '正在修改密码...' : '密码已过期'
})

const systemNameChars = computed(() => '全方位自研智慧系统'.split(''))
const currentYear = computed(() => new Date().getFullYear())
const companyName = '这里有只猫🐱'
const systemVersion = 'V1.0.3'

// 密码强度计算
const hasUpperCase = computed(() => /[A-Z]/.test(passwordForm.newPassword))
const hasLowerCase = computed(() => /[a-z]/.test(passwordForm.newPassword))
const hasNumber = computed(() => /\d/.test(passwordForm.newPassword))
const hasSymbol = computed(() => /[_@!]/.test(passwordForm.newPassword))
const hasMinLength = computed(() => passwordForm.newPassword.length >= 8)

const strengthLevel = computed(() => {
  if (!passwordForm.newPassword) return 0
  
  let score = 0
  if (hasUpperCase.value) score++
  if (hasLowerCase.value) score++
  if (hasNumber.value) score++
  if (hasSymbol.value) score++
  if (hasMinLength.value) score++
  
  return Math.min(4, Math.floor(score * 0.8))
})

const strengthText = computed(() => {
  const levels = ['极弱', '弱', '中', '强', '极强']
  return levels[strengthLevel.value]
})

const isFormValid = computed(() => {
  return passwordForm.oldPassword && 
         passwordForm.newPassword && 
         passwordForm.confirmPassword &&
         strengthLevel.value >= 2
})

// 密码验证规则
const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入密码'))
    return
  }
  
  if (value.length < 8) {
    callback(new Error('密码长度不少于8位'))
    return
  }
  
  const hasUpper = /[A-Z]/.test(value)
  const hasLower = /[a-z]/.test(value)
  const hasNum = /\d/.test(value)
  const hasSym = /[_@!]/.test(value)
  const typeCount = [hasUpper, hasLower, hasNum, hasSym].filter(Boolean).length
  
  if (typeCount < 3) {
    callback(new Error('密码需包含大写、小写、数字、符号（任意三种）'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 动态壁纸方法
const getWallpaperTitle = (index) => {
  const filename = wallpapers.value[index]
  return wallpaperTitles[filename] || `壁纸 ${index + 1}`
}

const setCurrentWallpaper = (index) => {
  currentWallpaperIndex.value = index
  saveWallpaperPreference()
}

const nextWallpaper = () => {
  currentWallpaperIndex.value = (currentWallpaperIndex.value + 1) % wallpapers.value.length
  saveWallpaperPreference()
}

const prevWallpaper = () => {
  currentWallpaperIndex.value = (currentWallpaperIndex.value - 1 + wallpapers.value.length) % wallpapers.value.length
  saveWallpaperPreference()
}

const toggleAutoPlay = () => {
  autoPlay.value = !autoPlay.value
  if (autoPlay.value) {
    startAutoPlay()
  } else {
    stopAutoPlay()
  }
  saveWallpaperPreference()
}

const startAutoPlay = () => {
  stopAutoPlay()
  autoPlayTimer.value = setInterval(() => {
    nextWallpaper()
  }, 5000) // 5秒切换一次
}

const stopAutoPlay = () => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
    autoPlayTimer.value = null
  }
}

const saveWallpaperPreference = () => {
  localStorage.setItem('wallpaperPreference', JSON.stringify({
    index: currentWallpaperIndex.value,
    autoPlay: autoPlay.value
  }))
}

const loadWallpaperPreference = () => {
  const saved = localStorage.getItem('wallpaperPreference')
  if (saved) {
    try {
      const preference = JSON.parse(saved)
      currentWallpaperIndex.value = preference.index || 0
      autoPlay.value = preference.autoPlay !== false
    } catch (e) {
      console.error('加载壁纸偏好设置失败:', e)
    }
  }
}

const showThumbnailPreview = (index) => {
  showPreview.value = true
  previewIndex.value = index
}

const hideThumbnailPreview = () => {
  showPreview.value = false
}

// 模拟检查密码是否过期
const checkPasswordExpired = () => {
  const lastPasswordChange = localStorage.getItem(`lastPasswordChange_${username.value}`)
  
  if (lastPasswordChange) {
    const lastChangeDate = new Date(lastPasswordChange)
    const now = new Date()
    const daysSinceLastChange = Math.floor((now - lastChangeDate) / (1000 * 60 * 60 * 24))
    
    return daysSinceLastChange > 30
  }
  
  return false
}

// 获取强度条样式
const getStrengthClass = (index) => {
  if (index <= strengthLevel.value) {
    const colors = ['weak', 'weak', 'medium', 'strong', 'very-strong']
    return colors[strengthLevel.value]
  }
  return ''
}

// 方法
const handleLogin = async () => {
  if (!username.value || !password.value) {
    ElMessage.error('请输入账号和密码')
    return
  }
  
  loading.value = true
  
  setTimeout(async () => {
    try {
      if (username.value === 'admin' && password.value === 'admin123') {
        const isPasswordExpired = checkPasswordExpired()
        
        if (isPasswordExpired) {
          showPasswordExpiredDialog.value = true
          loading.value = false
          return
        }
        
        localStorage.setItem('token', 'mock-token')
        localStorage.setItem('user', JSON.stringify({
          name: '系统管理员',
          role: 'admin'
        }))
        
        if (rememberMe.value) {
          localStorage.setItem(`lastLogin_${username.value}`, new Date().toISOString())
        }
        
        router.push('/dashboard')
      } else {
        ElMessage.error('账号或密码错误')
      }
    } catch (error) {
      ElMessage.error('登录失败，请稍后重试')
    } finally {
      loading.value = false
    }
  }, 800)
}

const handleConfirmPasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    if (passwordForm.oldPassword !== password.value) {
      ElMessage.error('旧密码不正确')
      return
    }
    
    if (passwordForm.newPassword === password.value) {
      ElMessage.error('新密码不能与旧密码相同')
      return
    }
    
    changingPassword.value = true
    
    setTimeout(() => {
      password.value = passwordForm.newPassword
      
      localStorage.setItem(`lastPasswordChange_${username.value}`, new Date().toISOString())
      
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      
      showPasswordExpiredDialog.value = false
      changingPassword.value = false
      
      ElMessage.success('密码修改成功！')
      
      password.value = ''
      
      localStorage.setItem(`tempPassword_${username.value}`, passwordForm.newPassword)
      
    }, 1000)
    
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const handleCancelPasswordChange = () => {
  ElMessageBox.confirm('取消修改密码将无法登录系统，是否确认？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '继续修改',
    type: 'warning',
    customClass: 'confirm-dialog'
  }).then(() => {
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    showPasswordExpiredDialog.value = false
    loading.value = false
  }).catch(() => {
    // 用户选择继续修改
  })
}

const handleDialogClosed = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

const toggleLogo = () => {
  logoAnimating.value = true
  setTimeout(() => {
    const currentIndex = logoOptions.value.indexOf(systemLogo.value)
    const nextIndex = (currentIndex + 1) % logoOptions.value.length
    systemLogo.value = logoOptions.value[nextIndex]
    logoAnimating.value = false
  }, 300)
}

const startTitleAnimation = () => {
  isTitleHovered.value = true
  if (!titleAnimation.value) {
    titleAnimation.value = setInterval(() => {
      titleHue.value = (titleHue.value + 1) % 360
    }, 50)
  }
}

const stopTitleAnimation = () => {
  isTitleHovered.value = false
  if (titleAnimation.value) {
    clearInterval(titleAnimation.value)
    titleAnimation.value = null
  }
}

const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value
}

const getCharClass = (index) => {
  const classes = ['title-char']
  if (index >= 3 && index <= 4) {
    classes.push('highlight-char')
  }
  if (isTitleHovered.value) {
    classes.push('hover-animate')
  }
  return classes
}

const getCharStyle = (index) => {
  if (isTitleHovered.value) {
    const delay = index * 50
    const hue = (titleHue.value + index * 30) % 360
    const color1 = `hsl(${hue}, 70%, 55%)`
    const color2 = `hsl(${(hue + 40) % 360}, 70%, 55%)`
    
    return {
      animationDelay: `${delay}ms`,
      background: `linear-gradient(135deg, ${color1} 0%, ${color2} 100%)`,
      backgroundClip: 'text',
      WebkitBackgroundClip: 'text',
      color: 'transparent'
    }
  }
  return {}
}

const goToRegister = () => {
  router.push('/register')
}

const goToForgetPwd = () => {
  router.push('/resetPassword')
}

onMounted(() => {
  const savedLogo = localStorage.getItem('systemLogo')
  if (savedLogo) {
    systemLogo.value = savedLogo
  }

  const urlParams = new URLSearchParams(window.location.search)
  const usernameFromUrl = urlParams.get('username')
  const usernameFromStorage = localStorage.getItem('lastRegisteredUsername')
  
  if (usernameFromUrl) {
    username.value = usernameFromUrl
  } else if (usernameFromStorage) {
    username.value = usernameFromStorage
    localStorage.removeItem('lastRegisteredUsername')
  }
  
  const tempPassword = localStorage.getItem(`tempPassword_${username.value}`)
  if (tempPassword) {
    password.value = tempPassword
    localStorage.removeItem(`tempPassword_${username.value}`)
  }
  
  // 加载壁纸偏好设置
  loadWallpaperPreference()
  
  // 启动壁纸自动轮播
  if (autoPlay.value) {
    startAutoPlay()
  }
})

onUnmounted(() => {
  stopTitleAnimation()
  stopAutoPlay()
})

watch(systemLogo, (newLogo) => {
  localStorage.setItem('systemLogo', newLogo)
})
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);
  position: relative;
}

.login-background {
  width: 65vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;

  .background-image {
    position: absolute;
    top: 20px;
    left: 20px;
    width: 100px;
    height: 100px;
    object-fit: contain;
    z-index: 3;
    filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.2));
    transition: transform 0.3s ease;
    
    &:hover {
      transform: scale(1.05);
    }
  }

  // 动态网格背景
  .dynamic-bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 1;
    background: 
      radial-gradient(circle at 20% 20%, rgba(75, 108, 183, 0.15) 0%, transparent 25%),
      radial-gradient(circle at 80% 80%, rgba(123, 67, 151, 0.15) 0%, transparent 25%),
      linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);
    background-image: 
      linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px),
      linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);
    background-size: 
      40px 40px,
      40px 40px,
      100% 100%;
    animation: 
      bgMove 20s linear infinite,
      bgPulse 8s ease-in-out infinite alternate,
      gridShift 15s linear infinite;
  }

  // 动态壁纸区域
  .dynamic-wallpaper {
    position: relative;
    width: 75%;
    height: 75%;
    background: rgba(0, 0, 0, 0.3);
    border-radius: 20px;
    overflow: hidden;
    z-index: 2;
    box-shadow: 
      0 20px 60px rgba(0, 0, 0, 0.4),
      0 0 0 2px rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(5px);
    display: flex;
    flex-direction: column;
    
    .wallpaper-container {
      flex: 1;
      position: relative;
      overflow: hidden;
      border-radius: 15px 15px 0 0;
      
      .wallpaper-item {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        object-fit: cover;
        opacity: 0;
        transition: opacity 1s ease-in-out;
        
        &.active {
          opacity: 1;
        }
      }
    }
    
    .wallpaper-controls {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px 20px;
      background: rgba(0, 0, 0, 0.6);
      border-top: 1px solid rgba(255, 255, 255, 0.1);
      
      .control-btn {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        transition: all 0.3s ease;
        color: white;
        font-size: 18px;
        user-select: none;
        
        &:hover {
          background: rgba(255, 255, 255, 0.2);
          transform: scale(1.1);
        }
        
        &.play-btn {
          background: rgba(74, 108, 183, 0.6);
          
          &:hover {
            background: rgba(74, 108, 183, 0.8);
          }
        }
      }
      
      .wallpaper-info {
        display: flex;
        flex-direction: column;
        align-items: center;
        color: white;
        text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
        
        .current-index {
          font-size: 14px;
          opacity: 0.8;
          margin-bottom: 2px;
        }
        
        .wallpaper-title {
          font-size: 16px;
          font-weight: 500;
        }
      }
    }
    
    .wallpaper-thumbnails {
      display: flex;
      padding: 12px;
      background: rgba(0, 0, 0, 0.5);
      gap: 8px;
      justify-content: center;
      border-radius: 0 0 15px 15px;
      
      .thumbnail-item {
        width: 60px;
        height: 40px;
        border-radius: 6px;
        overflow: hidden;
        cursor: pointer;
        position: relative;
        border: 2px solid transparent;
        transition: all 0.3s ease;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        &.active {
          border-color: #4b6cb7;
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(74, 108, 183, 0.4);
        }
        
        &:hover:not(.active) {
          border-color: rgba(255, 255, 255, 0.5);
          transform: translateY(-2px);
        }
        
        .thumbnail-overlay {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background: rgba(74, 108, 183, 0.6);
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          font-size: 20px;
          font-weight: bold;
        }
      }
    }
  }
}

.login-wrapper {
  width: 35vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  position: relative;
}

.login-card {
  width: 65%;
  max-width: 440px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 10px;
  padding: 38px;
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  z-index: 2;
  position: relative;
}

.login-header {
    margin: 0 0 18px 0;
}

.system-logo {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #4b6cb7 0%, #7b4397 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: -5px auto 10px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  box-shadow: 
    0 10px 30px rgba(74, 108, 183, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.1);
  
  &.animate {
    animation: logoSpin 0.6s ease-out;
  }
  
  &:hover {
    transform: scale(1.1) rotate(15deg);
    box-shadow: 
      0 15px 40px rgba(74, 108, 183, 0.6),
      0 0 0 3px rgba(255, 255, 255, 0.2);
  }
  
  .logo-icon {
    color: white;
    font-size: 36px;
    font-weight: bold;
  }
}

.system-title-wrapper {
  display: inline-block;
  position: relative;
  cursor: pointer;
}

.system-title {
  font-size: 28px;
  font-weight: 800;
  position: relative;
  display: flex;
  justify-content: center;
  gap: 2px;
  margin: 0;
  
  .title-char {
    display: inline-block;
    transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
    position: relative;
    background: linear-gradient(135deg, #4b6cb7 0%, #7b4397 100%);
    background-clip: text;
    -webkit-background-clip: text;
    color: transparent;
    
    &.highlight-char {
      font-weight: 900;
    }
    
    &.hover-animate:hover {
      transform: translateY(-8px) scale(1.1);
      z-index: 10;
    }
  }
}

.system-title-decoration {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 3px;
  background: linear-gradient(90deg, 
    transparent 0%, 
    rgba(74, 108, 183, 0.6) 25%,
    rgba(123, 67, 151, 0.8) 50%,
    rgba(74, 108, 183, 0.6) 75%,
    transparent 100%
  );
  border-radius: 2px;
  opacity: 0.7;
  animation: shimmer 3s infinite linear;
}

.system-title-wrapper:hover .system-title-decoration {
  opacity: 1;
  animation-duration: 1.5s;
}

.login-form {
  .form-group {
    margin-bottom: 24px;
    position: relative;
    
    .form-input {
      width: 85%;
      padding: 15px 0px 15px 48px;
      border: 2px solid rgba(208, 218, 230, 0.8);
      border-radius: 12px;
      font-size: 18px;
      transition: all 0.3s ease;
      background: rgba(255, 255, 255, 0.9);
      backdrop-filter: blur(5px);
      
      &:focus {
        outline: none;
        border-color: #4b6cb7;
        box-shadow: 
          0 0 0 3px rgba(74, 108, 183, 0.15),
          inset 0 2px 4px rgba(0, 0, 0, 0.05);
        transform: translateY(-2px);
      }
      
      &::placeholder {
        color: #a0aec0;
      }
    }
    
    .input-icon {
      position: absolute;
      left: 16px;
      top: 50%;
      transform: translateY(-50%);
      color: #718096;
      font-size: 18px;
      transition: color 0.3s ease;
    }
    
    .password-toggle-icon {
      position: absolute;
      right: 16px;
      top: 50%;
      transform: translateY(-50%);
      color: #718096;
      font-size: 18px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        color: #4b6cb7;
        transform: translateY(-50%) scale(1.1);
      }
    }
    
    &:focus-within {
      .input-icon {
        color: #4b6cb7;
      }
    }
  }
  
  .form-options {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 32px;
    
    .remember-me {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      input {
        margin-right: 8px;
        width: 18px;
        height: 18px;
        accent-color: #4b6cb7;
        cursor: pointer;
      }
      
      span {
        font-size: 14px;
        color: #4a5568;
        user-select: none;
      }
    }
  }
  
  .login-btn {
    width: 100%;
    padding: 16px;
    background: linear-gradient(135deg, #4b6cb7 0%, #7b4397 100%);
    border: none;
    border-radius: 8px;
    color: white;
    font-size: 18px;
    font-weight: 600;
    letter-spacing: 1px;
    margin-bottom: 32px;
    position: relative;
    overflow: hidden;
    z-index: 1;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &.pulse {
      animation: pulse 2s infinite;
    }
    
    &:disabled {
      opacity: 0.7;
      cursor: not-allowed;
      animation: none;
    }
    
    .loading-spinner {
      display: inline-block;
      width: 20px;
      height: 20px;
      border: 3px solid rgba(255, 255, 255, 0.3);
      border-radius: 50%;
      border-top-color: white;
      animation: spin 1s ease-in-out infinite;
    }
    
    &:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 
        0 10px 25px rgba(74, 108, 183, 0.4),
        0 0 0 1px rgba(255, 255, 255, 0.1);
    }
  }
  
  .login-footer {
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid rgba(228, 237, 245, 0.8);
    text-align: center;
    
    .copyright {
      font-size: 12px;
      color: #718096;
      margin-bottom: 8px;
    }
    
    .version {
      font-size: 11px;
      color: #a0aec0;
      margin-bottom: 24px;
    }
  }
}

// 缩略图预览大图
.thumbnail-preview {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 400px;
  height: 300px;
  z-index: 1000;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  animation: previewFadeIn 0.3s ease;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .preview-info {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    background: rgba(0, 0, 0, 0.7);
    padding: 12px;
    color: white;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .preview-size {
      font-size: 14px;
      opacity: 0.8;
    }
  }
}

@keyframes previewFadeIn {
  from {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

// 密码修改弹窗样式（保持不变）
.password-expired-dialog {
  :deep(.el-dialog) {
    --el-dialog-margin-top: 2vh !important; 
    --el-dialog-width: 460px !important;
    border-radius: 12px;
    overflow: hidden;
    background: linear-gradient(145deg, #ffffff 0%, #f8fafc 100%);
    box-shadow: 
      0 25px 50px rgba(0, 0, 0, 0.15),
      0 0 0 1px rgba(255, 255, 255, 0.3);
    position: fixed !important;
    top: 50% !important;
    left: 50% !important;
    transform: translate(-50%, -50%) !important;
    margin: 0 !important;
    max-height: 90vh;
    
    .el-dialog__header {
      margin: 0;
      padding: 24px 24px 16px;
      border-bottom: 1px solid rgba(226, 232, 240, 0.8);
      
      .el-dialog__title {
        font-size: 20px;
        font-weight: 600;
        color: #2d3748;
        letter-spacing: 0.5px;
      }
    }
    
    .el-dialog__body {
      padding: 20px 24px;
    }
    
    .el-dialog__footer {
      padding: 16px 24px 24px;
      border-top: 1px solid rgba(226, 232, 240, 0.8);
    }
  }
}

.dialog-header-icon {
  text-align: center;
  margin-bottom: 24px;
  
  .icon-wrapper {
    width: 64px;
    height: 64px;
    background: linear-gradient(135deg, #4b6cb7 0%, #7b4397 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12px;
    box-shadow: 
      0 8px 20px rgba(74, 108, 183, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
    
    .icon {
      font-size: 28px;
      color: white;
    }
  }
  
  .dialog-subtitle {
    color: #718096;
    font-size: 14px;
    margin: 0;
    line-height: 1.4;
  }
}

.password-change-form {
  .el-form-item {
    margin-bottom: 20px;
    
    .el-form-item__label {
      padding-bottom: 6px;
      font-weight: 500;
      color: #4a5568;
      font-size: 14px;
    }
  }
  
  .custom-input {
    :deep(.el-input__wrapper) {
      border-radius: 8px;
      border: 1px solid #e2e8f0;
      transition: all 0.3s ease;
      background: white;
      box-shadow: 
        inset 0 2px 4px rgba(0, 0, 0, 0.02),
        0 1px 0 rgba(255, 255, 255, 0.5);
      
      &:hover {
        border-color: #cbd5e0;
        box-shadow: 
          inset 0 2px 4px rgba(0, 0, 0, 0.02),
          0 2px 8px rgba(74, 108, 183, 0.1);
      }
      
      &.is-focus {
        border-color: #4b6cb7;
        box-shadow: 
          0 0 0 3px rgba(74, 108, 183, 0.15),
          inset 0 2px 4px rgba(0, 0, 0, 0.02);
      }
    }
  }
}

.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 16px 0 20px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  
  .strength-label {
    font-size: 13px;
    color: #4a5568;
    font-weight: 500;
    white-space: nowrap;
  }
  
  .strength-bar {
    flex: 1;
    display: flex;
    gap: 4px;
    height: 6px;
    
    .strength-segment {
      flex: 1;
      background: #e2e8f0;
      border-radius: 3px;
      transition: all 0.3s ease;
      
      &.weak {
        background: #fc8181;
      }
      
      &.medium {
        background: #f6ad55;
      }
      
      &.strong {
        background: #68d391;
      }
      
      &.very-strong {
        background: #4caf50;
      }
    }
  }
  
  .strength-text {
    font-size: 13px;
    font-weight: 600;
    min-width: 40px;
    text-align: right;
  }
}

.password-hint {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-top: 16px;
  
  .hint-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #a0aec0;
    padding: 6px 10px;
    border-radius: 6px;
    background: #f8fafc;
    transition: all 0.3s ease;
    
    &.valid {
      color: #38a169;
      background: rgba(56, 161, 105, 0.1);
      
      .hint-icon {
        color: #38a169;
        font-weight: bold;
      }
    }
    
    .hint-icon {
      font-size: 10px;
      color: #a0aec0;
    }
  }
}

.dialog-footer {
  display: flex;
  gap: 12px;
  
  .cancel-btn {
    flex: 1;
    padding: 10px;
    border-radius: 8px;
    border: 1px solid #e2e8f0;
    background: white;
    color: #4a5568;
    font-weight: 500;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      border-color: #cbd5e0;
      background: #f8fafc;
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    }
  }
  
  .confirm-btn {
    flex: 1;
    padding: 10px;
    border-radius: 8px;
    background: linear-gradient(135deg, #4b6cb7 0%, #7b4397 100%);
    border: none;
    color: white;
    font-weight: 500;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      transform: translateY(-1px);
      box-shadow: 
        0 4px 12px rgba(74, 108, 183, 0.3),
        0 0 0 1px rgba(255, 255, 255, 0.1);
    }
    
    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  }
}

.confirm-dialog {
  :deep(.el-message-box) {
    border-radius: 12px;
    box-shadow: 
      0 25px 50px rgba(0, 0, 0, 0.15),
      0 0 0 1px rgba(255, 255, 255, 0.3);
    
    .el-message-box__header {
      padding: 20px 24px 16px;
    }
    
    .el-message-box__content {
      padding: 16px 24px;
    }
    
    .el-message-box__btns {
      padding: 16px 24px 20px;
    }
  }
}

// 动画定义
@keyframes bgMove {
  0% {
    background-position: 0 0, 0 0, 0 0;
  }
  100% {
    background-position: 40px 40px, 40px 40px, 0 0;
  }
}

@keyframes bgPulse {
  0% {
    opacity: 1;
    filter: brightness(1);
  }
  100% {
    opacity: 1;
    filter: brightness(1.05);
  }
}

@keyframes gridShift {
  0% {
    background-position: 0 0, 0 0, 0 0;
  }
  50% {
    background-position: 20px 20px, 20px 20px, 0 0;
  }
  100% {
    background-position: 40px 40px, 40px 40px, 0 0;
  }
}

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

@keyframes shimmer {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

@keyframes pulse {
  0% {
    box-shadow: 
      0 0 0 0 rgba(74, 108, 183, 0.4),
      0 6px 20px rgba(74, 108, 183, 0.2);
  }
  70% {
    box-shadow: 
      0 0 0 10px rgba(74, 108, 183, 0),
      0 6px 20px rgba(74, 108, 183, 0.2);
  }
  100% {
    box-shadow: 
      0 0 0 0 rgba(74, 108, 183, 0),
      0 6px 20px rgba(74, 108, 183, 0.2);
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes wallpaperFade {
  0% {
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    opacity: 0;
  }
}
</style>