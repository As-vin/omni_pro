<template>
  <div class="login-container">
    <!-- 核心翻转卡片容器（带流光背景） -->
    <div class="flip-card-wrapper">
      <!-- 流光特效背景层 -->
      <div class="glow-bg"></div>
      
      <div 
        class="flip-card"
        :class="{ 'flipped': isFlipped }"
        ref="flipCardRef"
        @mouseenter="handleCardMouseEnter"
        @mouseleave="handleCardMouseLeave"
        @click="handleCardClick"
      >
        <!-- 卡片正面（壁纸展示面） -->
        <div class="card-face front-face">
          <div class="dynamic-bg"></div>
          
          <!-- 动态壁纸区域 -->
          <div class="wallpaper-content">
            <div class="wallpaper-container" ref="wallpaperContainer">
              <!-- 图片类型壁纸 -->
              <template v-for="(media, index) in filteredMedia" :key="`media-${index}`">
                <img 
                  v-if="getMediaType(media) === 'image'"
                  :src="`/wallpaper/${media}`"
                  :class="['wallpaper-item', { 'active': currentMediaIndex === index }]"
                  :alt="`壁纸 ${index + 1}`"
                  @load="onMediaLoad"
                  @click.stop="handleFlipClick"
                />
                
                <!-- 视频类型壁纸 -->
                <video 
                  v-else-if="getMediaType(media) === 'video'"
                  :ref="el => setVideoRef(el, index)"
                  :class="['wallpaper-item', { 'active': currentMediaIndex === index }]"
                  :data-index="index"
                  muted
                  loop
                  preload="metadata"
                  playsinline
                  webkit-playsinline
                  @loadeddata="onMediaLoad"
                  @click.stop="handleFlipClick"
                >
                  <source :src="`/wallpaper/${media}`" :type="getVideoType(media)">
                  您的浏览器不支持视频播放
                </video>
              </template>
            </div>
            
            <!-- 系统图标（可点击切换轮播） -->
            <img 
              src="/login/HPG_CX.png" 
              alt="系统图标" 
              class="system-icon"
              @click.stop="toggleAutoPlay"
              :title="autoPlayEnabled ? '点击停止自动轮播' : '点击开启自动轮播'"
            >
            
            <!-- 翻转提示（悬浮显示） -->
            <div 
              class="flip-tip front-tip" 
              :class="{ 'visible': isFrontTipVisible }"
              @click.stop="handleFlipClick"
            >
              <span>点击任意位置 ↔ 翻转到登录界面</span>
            </div>
          </div>
        </div>
        
        <!-- 卡片背面（登录面） -->
        <div class="card-face back-face">
          <div class="login-content">
            <div class="login-header">
              <div class="system-logo" :class="{ 'animate': logoAnimating }" @click.stop="toggleLogo">
                <span class="logo-icon">{{ systemLogo }}</span>
              </div>
              
              <div class="system-title-wrapper" 
                   @mouseenter="startTitleAnimation" 
                   @mouseleave="stopTitleAnimation">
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
                  @click.stop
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
                  @click.stop
                >
                <div class="input-icon">🔒</div>
                <div 
                  class="password-toggle-icon"
                  @click.stop="togglePasswordVisibility"
                >
                  {{ showPassword ? '🙉' : '🙈' }}
                </div>
              </div>
              
              <div class="form-options">
                <label class="remember-me" @click.stop>
                  <input type="checkbox" v-model="rememberMe" @click.stop>
                  <span>记住我</span>
                </label>
                <div class="form-links">
                  <el-link type="primary" @click.stop="goToRegister">注册账号</el-link>
                  <el-link type="primary" @click.stop="goToForgetPwd">忘记密码</el-link>
                </div>
              </div>
              
              <button
                class="login-btn"
                @click.stop="handleLogin"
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
            
            <!-- 翻转提示（悬浮显示） -->
            <div 
              class="flip-tip back-tip" 
              :class="{ 'visible': isBackTipVisible }"
              @click.stop="handleFlipClick"
            >
              <span>点击任意位置 ↔ 返回壁纸界面</span>
            </div>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, reactive, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 核心状态管理
// 初始化时直接根据URL参数设置isFlipped的初始值
const isFlipped = ref(route.query.logout === 'true')    // 是否翻转
const flipCardRef = ref(null)         // 卡片DOM引用
const isMouseInCard = ref(false)      // 鼠标是否在卡片内
const hasShownTip = ref(false)        // 是否已显示过提示框
const tipTimer = ref(null)            // 提示框计时器

// 提示框显示控制
const isFrontTipVisible = ref(false)  // 正面提示框是否可见
const isBackTipVisible = ref(false)   // 背面提示框是否可见

// 基础响应式数据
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

// 动态壁纸核心配置
const WALLPAPER_CONFIG = {
  AUTO_SWITCH_INTERVAL: 5000,
  AUTO_SWITCH_ENABLED: false,
  DEFAULT_WALLPAPER_INDEX: 0,
  IMAGE_EXTENSIONS: ['.jpg', '.jpeg', '.png', '.gif', '.webp'],
  VIDEO_EXTENSIONS: ['.mp4', '.webm', '.ogg'],
  SCREEN_RATIO: 16 / 9
}

// 自动播放控制
const autoPlayEnabled = ref(WALLPAPER_CONFIG.AUTO_SWITCH_ENABLED)
const mediaFiles = ref([
  'wallpaper1.png',
  'wallpaper2.mp4',
  'wallpaper3.mp4',
  'wallpaper4.mp4',
  'wallpaper5.mp4'
])

// 过滤有效媒体文件
const filteredMedia = computed(() => {
  return mediaFiles.value.filter(file => {
    const lowerFile = file.toLowerCase()
    const isImage = WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    const isVideo = WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    return isImage || isVideo
  })
})

// 壁纸状态管理
const currentMediaIndex = ref(0)
const autoPlayTimer = ref(null)
const videoElements = ref([])
const loadedMediaCount = ref(0)

// 密码过期相关
const showPasswordExpiredDialog = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref()

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 核心计算属性
const dialogTitle = computed(() => changingPassword.value ? '正在修改密码...' : '密码已过期')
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
  if (!value) return callback(new Error('请输入密码'))
  if (value.length < 8) return callback(new Error('密码长度不少于8位'))
  
  const hasUpper = /[A-Z]/.test(value)
  const hasLower = /[a-z]/.test(value)
  const hasNum = /\d/.test(value)
  const hasSym = /[_@!]/.test(value)
  const typeCount = [hasUpper, hasLower, hasNum, hasSym].filter(Boolean).length
  
  typeCount < 3 ? callback(new Error('密码需包含大写、小写、数字、符号（任意三种）')) : callback()
}

const validateConfirmPassword = (rule, value, callback) => {
  value !== passwordForm.newPassword ? callback(new Error('两次输入的密码不一致')) : callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }]
}

// 媒体类型判断
const getVideoType = (filename) => {
  if (filename.endsWith('.mp4')) return 'video/mp4'
  if (filename.endsWith('.webm')) return 'video/webm'
  if (filename.endsWith('.ogg')) return 'video/ogg'
  return 'video/mp4'
}

const getMediaType = (filename) => {
  const lowerName = filename.toLowerCase()
  if (WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerName.endsWith(ext))) return 'image'
  if (WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerName.endsWith(ext))) return 'video'
  return 'unknown'
}

// 视频元素引用管理
const setVideoRef = (el, index) => {
  if (el) videoElements.value[index] = el
}

// 媒体加载统一处理
const onMediaLoad = () => {
  loadedMediaCount.value++
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video' && loadedMediaCount.value >= filteredMedia.value.length) {
    playCurrentVideo()
  }
}

// 视频播放控制
const playCurrentVideo = async () => {
  await nextTick()
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video') {
    const videoEl = videoElements.value[currentMediaIndex.value]
    if (videoEl) {
      try {
        videoEl.currentTime = 0
        const playPromise = videoEl.play()
        if (playPromise) playPromise.catch(() => {})
      } catch (e) {
        console.warn('视频播放失败:', e)
      }
    }
  }
}

const stopAllVideos = () => {
  videoElements.value.forEach(video => {
    if (video) {
      video.pause()
      video.currentTime = 0
    }
  })
}

// 壁纸切换逻辑
const switchToMedia = async (index) => {
  if (index < 0 || index >= filteredMedia.value.length) return
  
  // 停止当前视频
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video') {
    const videoEl = videoElements.value[currentMediaIndex.value]
    if (videoEl) {
      videoEl.pause()
      videoEl.currentTime = 0
    }
  }
  
  // 更新索引并播放新视频
  currentMediaIndex.value = index
  await nextTick()
  playCurrentVideo()
  localStorage.setItem('lastWallpaperIndex', index.toString())
}

const nextMedia = () => {
  if (filteredMedia.value.length === 0) return
  const nextIndex = (currentMediaIndex.value + 1) % filteredMedia.value.length
  switchToMedia(nextIndex)
}

// 自动播放控制
const toggleAutoPlay = () => {
  autoPlayEnabled.value = !autoPlayEnabled.value
  if (autoPlayEnabled.value) {
    startAutoPlay()
    ElMessage.success('已开启壁纸自动轮播')
  } else {
    stopAutoPlay()
    ElMessage.info('已停止壁纸自动轮播')
  }
  localStorage.setItem('autoPlayEnabled', autoPlayEnabled.value.toString())
}

const startAutoPlay = () => {
  stopAutoPlay()
  if (!autoPlayEnabled.value || filteredMedia.value.length <= 1) return
  
  autoPlayTimer.value = setInterval(() => {
    nextMedia()
  }, WALLPAPER_CONFIG.AUTO_SWITCH_INTERVAL)
}

const stopAutoPlay = () => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
    autoPlayTimer.value = null
  }
}

// 卡片翻转核心方法
const toggleFlip = () => {
  isFlipped.value = !isFlipped.value
  console.log('卡片翻转状态:', isFlipped.value)
  
  // 翻转时如果鼠标还在卡片内，显示对应提示框
  if (isMouseInCard.value) {
    showTipForCurrentFace()
  }
}

// 处理翻转点击（统一入口）
const handleFlipClick = () => {
  toggleFlip()
}

// 处理卡片内非交互区域点击
const handleCardClick = (e) => {
  // 检查点击的目标是否是卡片本身（非子元素），或者是无交互的子元素
  const target = e.target
  const isCardElement = target === flipCardRef.value
  const isNonInteractiveElement = 
    target.classList.contains('card-face') ||
    target.classList.contains('front-face') ||
    target.classList.contains('back-face') ||
    target.classList.contains('login-content') ||
    target.classList.contains('wallpaper-content') ||
    target.classList.contains('dynamic-bg') ||
    target.classList.contains('login-header') ||
    target.classList.contains('system-title-wrapper') ||
    target.classList.contains('system-title') ||
    target.classList.contains('system-title-decoration') ||
    target.classList.contains('login-footer') ||
    target.classList.contains('copyright') ||
    target.classList.contains('version')
  
  if (isCardElement || isNonInteractiveElement) {
    toggleFlip()
  }
}

// 显示当前面的提示框
const showTipForCurrentFace = () => {
  // 清除现有计时器
  if (tipTimer.value) {
    clearTimeout(tipTimer.value)
    tipTimer.value = null
  }
  
  // 重置所有提示框
  isFrontTipVisible.value = false
  isBackTipVisible.value = false
  
  // 标记为已显示
  hasShownTip.value = true
  
  // 显示对应提示框
  if (isFlipped.value) {
    isBackTipVisible.value = true
  } else {
    isFrontTipVisible.value = true
  }
  
  // 1秒后隐藏
  tipTimer.value = setTimeout(() => {
    isFrontTipVisible.value = false
    isBackTipVisible.value = false
  }, 1000)
}

// 处理卡片鼠标进入
const handleCardMouseEnter = () => {
  isMouseInCard.value = true
  
  // 只有未显示过提示框时才显示
  if (!hasShownTip.value) {
    showTipForCurrentFace()
  }
}

// 处理卡片鼠标离开
const handleCardMouseLeave = () => {
  isMouseInCard.value = false
  
  // 清除计时器并隐藏提示框
  if (tipTimer.value) {
    clearTimeout(tipTimer.value)
    tipTimer.value = null
  }
  
  isFrontTipVisible.value = false
  isBackTipVisible.value = false
  
  // 重置提示框显示标记，下次进入重新显示
  hasShownTip.value = false
}

// Logo切换动画
const toggleLogo = () => {
  logoAnimating.value = true
  setTimeout(() => {
    const currentIndex = logoOptions.value.indexOf(systemLogo.value)
    const nextIndex = (currentIndex + 1) % logoOptions.value.length
    systemLogo.value = logoOptions.value[nextIndex]
    logoAnimating.value = false
  }, 300)
}

// 标题动画控制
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

// 密码可见性切换
const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value
}

// 标题字符样式
const getCharClass = (index) => {
  const classes = ['title-char']
  if (index >= 3 && index <= 4) classes.push('highlight-char')
  if (isTitleHovered.value) classes.push('hover-animate')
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

// 登录处理
const handleLogin = async () => {
  if (!username.value || !password.value) return ElMessage.error('请输入账号和密码')
  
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
        localStorage.setItem('user', JSON.stringify({ name: '系统管理员', role: 'admin' }))
        if (rememberMe.value) localStorage.setItem(`lastLogin_${username.value}`, new Date().toISOString())
        
        // 跳转到仪表盘
        router.push('/dashboard')
      } else {
        ElMessage.error('账号或密码错误')
      }
    } catch (error) {
      ElMessage.error('登录失败，请稍后重试')
      console.error('登录错误:', error)
    } finally {
      loading.value = false
    }
  }, 800)
}

// 密码过期检查
const checkPasswordExpired = () => {
  const lastPasswordChange = localStorage.getItem(`lastPasswordChange_${username.value}`)
  if (!lastPasswordChange) return false
  
  const lastChangeDate = new Date(lastPasswordChange)
  const now = new Date()
  const daysSinceLastChange = Math.floor((now - lastChangeDate) / (1000 * 60 * 60 * 24))
  return daysSinceLastChange > 30
}

// 强度条样式
const getStrengthClass = (index) => {
  if (index <= strengthLevel.value) {
    const colors = ['weak', 'weak', 'medium', 'strong', 'very-strong']
    return colors[strengthLevel.value]
  }
  return ''
}

// 密码修改处理
const handleConfirmPasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    if (passwordForm.oldPassword !== password.value) return ElMessage.error('旧密码不正确')
    if (passwordForm.newPassword === password.value) return ElMessage.error('新密码不能与旧密码相同')
    
    changingPassword.value = true
    setTimeout(() => {
      password.value = passwordForm.newPassword
      localStorage.setItem(`lastPasswordChange_${username.value}`, new Date().toISOString())
      
      // 重置表单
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
    console.error('密码修改验证失败:', error)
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
  })
}

const handleDialogClosed = () => {
  if (passwordFormRef.value) passwordFormRef.value.resetFields()
}

// 路由跳转
const goToRegister = () => router.push('/register')
const goToForgetPwd = () => router.push('/resetPassword')

// 检查是否从退出登录跳转而来
const checkLogoutState = () => {
  const isFromLogout = route.query.logout === 'true'
  if (isFromLogout) {
    // 默认显示登录框面
    //isFlipped.value = true
    // 清除URL参数
    router.replace({ query: {} })
  }
}

// 生命周期
onMounted(() => {
  console.log('登录页面已挂载，开始初始化')
  
  // 检查是否从退出登录跳转
  checkLogoutState()
  
  // 恢复Logo设置
  const savedLogo = localStorage.getItem('systemLogo')
  if (savedLogo) systemLogo.value = savedLogo

  // 处理URL参数和本地存储的用户名
  const urlParams = new URLSearchParams(window.location.search)
  const usernameFromUrl = urlParams.get('username')
  const usernameFromStorage = localStorage.getItem('lastRegisteredUsername')
  
  if (usernameFromUrl) {
    username.value = usernameFromUrl
  } else if (usernameFromStorage) {
    username.value = usernameFromStorage
    localStorage.removeItem('lastRegisteredUsername')
  }
  
  // 恢复临时密码
  const tempPassword = localStorage.getItem(`tempPassword_${username.value}`)
  if (tempPassword) {
    password.value = tempPassword
    localStorage.removeItem(`tempPassword_${username.value}`)
  }

  // 恢复自动播放状态
  const savedAutoPlay = localStorage.getItem('autoPlayEnabled')
  if (savedAutoPlay !== null) autoPlayEnabled.value = savedAutoPlay === 'true'
  
  // 确定初始壁纸索引
  const urlWallpaperIndex = urlParams.get('wallpaper')
  let initialIndex = WALLPAPER_CONFIG.DEFAULT_WALLPAPER_INDEX
  
  if (urlWallpaperIndex !== null) {
    const parsedIndex = parseInt(urlWallpaperIndex)
    if (!isNaN(parsedIndex)) initialIndex = parsedIndex
  } else {
    const savedIndex = localStorage.getItem('lastWallpaperIndex')
    if (savedIndex !== null) {
      const parsedSavedIndex = parseInt(savedIndex)
      if (!isNaN(parsedSavedIndex)) initialIndex = parsedSavedIndex
    }
  }
  
  // 修正索引范围
  const mediaCount = filteredMedia.value.length
  let validIndex = initialIndex
  if (mediaCount === 0) {
    console.warn('没有找到可用的媒体文件')
    validIndex = 0
  } else if (initialIndex < 0) {
    console.warn('壁纸索引小于0，调整为0')
    validIndex = 0
  } else if (initialIndex >= mediaCount) {
    console.warn(`壁纸索引${initialIndex}超出范围，调整为${mediaCount - 1}`)
    validIndex = mediaCount - 1
  }
  
  // 初始化壁纸
  setTimeout(() => {
    console.log('初始化壁纸，索引:', validIndex)
    switchToMedia(validIndex)
    if (autoPlayEnabled.value && filteredMedia.value.length > 1) startAutoPlay()
  }, 500)
  
  // 调试信息
  console.log('配置中的默认索引:', WALLPAPER_CONFIG.DEFAULT_WALLPAPER_INDEX)
  console.log('自动切换是否启用:', autoPlayEnabled.value)
  console.log('过滤后的媒体文件:', filteredMedia.value)
})

onUnmounted(() => {
  stopTitleAnimation()
  stopAutoPlay()
  stopAllVideos()
  
  // 清除所有计时器
  if (tipTimer.value) clearTimeout(tipTimer.value)
  if (autoPlayTimer.value) clearInterval(autoPlayTimer.value)
  if (titleAnimation.value) clearInterval(titleAnimation.value)
})

// 监听Logo变化
watch(systemLogo, (newLogo) => {
  localStorage.setItem('systemLogo', newLogo)
})

// 监听自动播放状态
watch(autoPlayEnabled, (newVal) => {
  newVal ? startAutoPlay() : stopAutoPlay()
})

// 监听翻转状态变化，调试用
watch(isFlipped, (newVal) => {
  console.log('卡片翻转状态:', newVal)
})

// 监听路由变化，处理退出登录场景
watch(() => route.query, (newQuery) => {
  if (newQuery.logout === 'true') {
    checkLogoutState()
  }
})
</script>

<style lang="scss" scoped>
// 基础布局
.login-container {
  width: 100vw;
  height: 100vh;
  margin: 0;
  padding: 0;
  overflow: hidden;
  // 深色背景配合流光特效
  background: #0f172a;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  position: relative;
  cursor: default; // 背景区域默认光标
}

// 翻转卡片外层容器
.flip-card-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  perspective: 2000px; // 3D透视效果
  position: relative;
  z-index: 1;
  
  // 流光特效背景层
  .glow-bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: 
      radial-gradient(circle at 20% 80%, rgba(66, 153, 225, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(159, 127, 234, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 40% 40%, rgba(236, 72, 153, 0.1) 0%, transparent 50%);
    // 流光动画
    background-size: 200% 200%;
    animation: glow-flow 15s ease infinite;
    z-index: -1;
    
    // 流光线条装饰
    &::before,
    &::after {
      content: '';
      position: absolute;
      width: 600px;
      height: 600px;
      border-radius: 50%;
      background: linear-gradient(45deg, rgba(66, 153, 225, 0.08), rgba(159, 127, 234, 0.08));
      filter: blur(80px);
      z-index: -1;
    }
    
    &::before {
      top: -300px;
      right: -300px;
      animation: glow-move-1 20s ease infinite alternate;
    }
    
    &::after {
      bottom: -300px;
      left: -300px;
      animation: glow-move-2 25s ease infinite alternate;
    }
  }
}

// 翻转卡片核心样式（中心旋转版）
.flip-card {
  width: 85vw;
  max-width: 1000px;
  height: 77vh;
  max-height: 700px;
  position: relative;
  transform-style: preserve-3d; // 启用3D效果
  transition: transform 0.8s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  cursor: pointer; // 卡片区域显示指针光标
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.2);
  border-radius: 20px;
  // 中心旋转（Y轴）
  transform-origin: center center;
  
  // 翻转状态 - 中心Y轴旋转180度
  &.flipped {
    transform: rotateY(180deg);
  }
  
  // 卡片正反面通用样式
  .card-face {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    backface-visibility: hidden; // 隐藏背面
    border-radius: 20px;
    overflow: hidden;
    background: rgba(255, 255, 255, 0.95);
    // 半透明背景配合流光效果
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    cursor: pointer; // 正反面区域也显示指针光标
  }
  
  // 正面（壁纸面）
  .front-face {
    z-index: 2;
    transform: rotateY(0deg);
    
    .dynamic-bg {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: 
        linear-gradient(135deg, rgba(248, 250, 252, 0.8) 0%, rgba(232, 244, 248, 0.8) 100%),
        linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
      background-size: 
        100% 100%,
        40px 40px,
        40px 40px;
      opacity: 0.8;
      z-index: 1;
    }
    
    .wallpaper-content {
      position: relative;
      width: 100%;
      height: 100%;
      z-index: 2;
      cursor: pointer; // 壁纸区域显示指针光标
      
      .wallpaper-container {
        width: 100%;
        height: 100%;
        position: relative;
        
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
      
      .system-icon {
        position: absolute;
        top: 25px;
        left: 25px;
        width: 70px;
        height: 70px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.9);
        padding: 10px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        z-index: 10;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
          transform: scale(1.05);
          box-shadow: 0 12px 25px rgba(0, 0, 0, 0.15);
        }
      }
      
      // 翻转提示（默认隐藏，悬浮显示）
      .flip-tip {
        position: absolute;
        bottom: 25px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        background: rgba(255, 255, 255, 0.9);
        padding: 10px 20px;
        border-radius: 30px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        opacity: 0;
        visibility: hidden;
        transition: all 0.3s ease;
        transform: translateX(-50%) translateY(10px);
        cursor: pointer;
        
        &.visible {
          opacity: 1;
          visibility: visible;
          transform: translateX(-50%) translateY(0);
        }
        
        span {
          color: #4a5568;
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
  }
  
  // 背面（登录面）
  .back-face {
    z-index: 1;
    transform: rotateY(180deg);
    
    .login-content {
      width: 100%;
      height: 100%;
      padding: 40px;
      box-sizing: border-box;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      cursor: pointer; // 登录内容区域显示指针光标
      
      .login-header {
        text-align: center;
        margin-bottom: 40px;
        
        .system-logo {
          width: 80px;
          height: 80px;
          background: linear-gradient(135deg, #4299e1 0%, #9f7aea 100%);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 20px;
          cursor: pointer;
          box-shadow: 0 10px 25px rgba(66, 153, 225, 0.2);
          transition: all 0.3s ease;
          
          &.animate {
            animation: logo-spin 0.6s ease-out;
          }
          
          &:hover {
            transform: scale(1.08);
            box-shadow: 0 15px 30px rgba(66, 153, 225, 0.3);
          }
          
          .logo-icon {
            color: white;
            font-size: 32px;
            font-weight: bold;
          }
        }
        
        .system-title-wrapper {
          position: relative;
          
          .system-title {
            font-size: 28px;
            font-weight: 700;
            color: #2d3748;
            margin: 0;
            display: flex;
            justify-content: center;
            gap: 4px;
            
            .title-char {
              transition: all 0.3s ease;
              
              &.highlight-char {
                color: #4299e1;
                font-weight: 800;
              }
              
              &.hover-animate:hover {
                transform: translateY(-5px);
                color: #9f7aea;
              }
            }
          }
          
          .system-title-decoration {
            width: 120px;
            height: 3px;
            background: linear-gradient(90deg, #4299e1 0%, #9f7aea 100%);
            margin: 10px auto 0;
            border-radius: 3px;
          }
        }
      }
      
      .login-form {
        width: 100%;
        max-width: 420px;
        
        .form-group {
          position: relative;
          margin-bottom: 25px;
          
          .form-input {
            width: 100%;
            padding: 15px 15px 15px 45px;
            border: 1px solid #e2e8f0;
            border-radius: 10px;
            font-size: 16px;
            transition: all 0.3s ease;
            box-sizing: border-box;
            background: rgba(255, 255, 255, 0.8);
            
            &:focus {
              outline: none;
              border-color: #4299e1;
              box-shadow: 0 0 0 3px rgba(66, 153, 225, 0.1);
            }
            
            &::placeholder {
              color: #a0aec0;
            }
          }
          
          .input-icon {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #718096;
            font-size: 18px;
          }
          
          .password-toggle-icon {
            position: absolute;
            right: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #718096;
            font-size: 18px;
            cursor: pointer;
            transition: color 0.3s ease;
            
            &:hover {
              color: #4299e1;
            }
          }
        }
        
        .form-options {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 30px;
          
          .remember-me {
            display: flex;
            align-items: center;
            cursor: pointer;
            
            input {
              width: 18px;
              height: 18px;
              margin-right: 8px;
              accent-color: #4299e1;
            }
            
            span {
              color: #4a5568;
              font-size: 14px;
            }
          }
          
          .form-links {
            display: flex;
            gap: 15px;
            
            .el-link {
              font-size: 14px;
              color: #4299e1;
            }
          }
        }
        
        .login-btn {
          width: 100%;
          padding: 15px;
          background: linear-gradient(135deg, #4299e1 0%, #9f7aea 100%);
          border: none;
          border-radius: 10px;
          color: white;
          font-size: 16px;
          font-weight: 600;
          cursor: pointer;
          transition: all 0.3s ease;
          margin-bottom: 30px;
          
          &:disabled {
            opacity: 0.7;
            cursor: not-allowed;
          }
          
          &.pulse {
            animation: pulse 2s infinite;
          }
          
          &:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(66, 153, 225, 0.2);
          }
          
          .loading-spinner {
            display: inline-block;
            width: 20px;
            height: 20px;
            border: 2px solid rgba(255, 255, 255, 0.3);
            border-radius: 50%;
            border-top-color: white;
            animation: spin 1s linear infinite;
            margin-right: 8px;
          }
        }
        
        .login-footer {
          text-align: center;
          
          .copyright {
            color: #718096;
            font-size: 12px;
            margin: 0 0 5px 0;
          }
          
          .version {
            color: #a0aec0;
            font-size: 11px;
            margin: 0;
          }
        }
      }
      
      // 翻转提示（默认隐藏，悬浮显示）
      .flip-tip {
        position: absolute;
        bottom: 25px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        background: rgba(255, 255, 255, 0.9);
        padding: 10px 20px;
        border-radius: 30px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        opacity: 0;
        visibility: hidden;
        transition: all 0.3s ease;
        transform: translateX(-50%) translateY(10px);
        cursor: pointer;
        
        &.visible {
          opacity: 1;
          visibility: visible;
          transform: translateX(-50%) translateY(0);
        }
        
        span {
          color: #4a5568;
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
  }
}

// 密码过期弹窗样式
.password-expired-dialog {
  :deep(.el-dialog) {
    border-radius: 15px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
    border: none;
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    
    .el-dialog__header {
      padding: 25px 25px 15px;
      border-bottom: 1px solid #f1f5f9;
      
      .el-dialog__title {
        font-size: 20px;
        font-weight: 600;
        color: #2d3748;
      }
    }
    
    .el-dialog__body {
      padding: 20px 25px;
    }
    
    .el-dialog__footer {
      padding: 15px 25px 25px;
      border-top: 1px solid #f1f5f9;
    }
  }
  
  .dialog-header-icon {
    text-align: center;
    margin-bottom: 25px;
    
    .icon-wrapper {
      width: 70px;
      height: 70px;
      background: linear-gradient(135deg, #4299e1 0%, #9f7aea 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 15px;
      box-shadow: 0 10px 25px rgba(66, 153, 225, 0.2);
      
      .icon {
        font-size: 30px;
        color: white;
      }
    }
    
    .dialog-subtitle {
      color: #718096;
      font-size: 14px;
      margin: 0;
    }
  }
  
  .password-change-form {
    .el-form-item {
      margin-bottom: 20px;
      
      .el-form-item__label {
        font-weight: 500;
        color: #4a5568;
        margin-bottom: 8px;
      }
    }
    
    .custom-input {
      :deep(.el-input__wrapper) {
        border-radius: 10px;
        border: 1px solid #e2e8f0;
        box-shadow: none;
        background: rgba(255, 255, 255, 0.8);
        
        &:focus-within {
          border-color: #4299e1;
          box-shadow: 0 0 0 3px rgba(66, 153, 225, 0.1);
        }
      }
    }
    
    .password-strength {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 12px;
      background: #f8fafc;
      border-radius: 8px;
      margin: 15px 0;
      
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
          border-radius: 3px;
          background: #e2e8f0;
          
          &.weak { background: #fc8181; }
          &.medium { background: #f6ad55; }
          &.strong { background: #68d391; }
          &.very-strong { background: #38a169; }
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
      
      .hint-item {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 12px;
        color: #718096;
        padding: 6px 10px;
        border-radius: 6px;
        background: #f8fafc;
        
        &.valid {
          color: #38a169;
          background: #f0fdf4;
          
          .hint-icon {
            color: #38a169;
          }
        }
        
        .hint-icon {
          font-size: 10px;
          color: #a0aec0;
        }
      }
    }
  }
  
  .dialog-footer {
    display: flex;
    gap: 15px;
    
    .cancel-btn {
      flex: 1;
      padding: 10px;
      border-radius: 8px;
      border: 1px solid #e2e8f0;
      background: rgba(255, 255, 255, 0.8);
      color: #4a5568;
      transition: all 0.3s ease;
      
      &:hover:not(:disabled) {
        border-color: #cbd5e0;
        background: #f8fafc;
      }
    }
    
    .confirm-btn {
      flex: 1;
      padding: 10px;
      border-radius: 8px;
      background: linear-gradient(135deg, #4299e1 0%, #9f7aea 100%);
      border: none;
      color: white;
      transition: all 0.3s ease;
      
      &:hover:not(:disabled) {
        transform: translateY(-2px);
        box-shadow: 0 8px 20px rgba(66, 153, 225, 0.2);
      }
      
      &:disabled {
        opacity: 0.7;
      }
    }
  }
}

// 动画定义
@keyframes logo-spin {
  0% { transform: rotate(0deg) scale(1); }
  50% { transform: rotate(180deg) scale(1.1); }
  100% { transform: rotate(360deg) scale(1); }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(66, 153, 225, 0.4); }
  70% { box-shadow: 0 0 0 10px rgba(66, 153, 225, 0); }
  100% { box-shadow: 0 0 0 0 rgba(66, 153, 225, 0); }
}

// 流光特效动画
@keyframes glow-flow {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

@keyframes glow-move-1 {
  0% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-20px, -30px) scale(1.1); }
  100% { transform: translate(0, 0) scale(1); }
}

@keyframes glow-move-2 {
  0% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, 20px) scale(1.1); }
  100% { transform: translate(0, 0) scale(1); }
}

// 响应式适配
@media (max-width: 768px) {
  .flip-card {
    width: 95vw;
    height: 85vh;
  }
  
  .login-content {
    padding: 20px !important;
  }
  
  .system-title {
    font-size: 24px !important;
  }
  
  .form-group {
    margin-bottom: 20px !important;
  }
  
  .form-input {
    padding: 12px 12px 12px 40px !important;
    font-size: 14px !important;
  }
}
</style>