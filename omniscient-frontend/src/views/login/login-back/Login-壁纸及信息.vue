<template>
  <div class="login-container">
    <!-- 左侧动态背景区域（包含动态壁纸） -->
    <div class="login-background">
      <!-- 动态网格背景 -->
      <div class="dynamic-bg"></div>
      
      <!-- 动态壁纸区域 -->
      <div class="dynamic-wallpaper">
        <div class="wallpaper-container" ref="wallpaperContainer">
          <!-- 图片类型壁纸 -->
          <template v-for="(media, index) in filteredMedia" :key="`media-${index}`">
            <img 
              v-if="getMediaType(media) === 'image'"
              :src="`/wallpaper/${media}`"
              :class="['wallpaper-item', { 'active': currentMediaIndex === index }]"
              :alt="`壁纸 ${index + 1}`"
              @load="onImageLoad"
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
              @loadeddata="onVideoLoaded"
            >
              <source :src="`/wallpaper/${media}`" :type="getVideoType(media)">
              您的浏览器不支持视频播放
            </video>
          </template>
        </div>
        
        <!-- 壁纸信息展示 -->
        <div class="wallpaper-info">
          <div class="media-title">{{ currentMediaTitle }}</div>
          <div class="media-progress">
            {{ currentMediaIndex + 1 }}/{{ filteredMedia.length }} 
            <span v-if="autoPlayEnabled">({{ autoPlayStatusText }})</span>
          </div>
        </div>
      </div>
      
      <!-- 系统图标（可点击切换轮播） -->
      <img 
        src="/login/HPG_CX.png" 
        alt="系统图标" 
        class="background-image"
        @click="toggleAutoPlay"
        :title="autoPlayEnabled ? '点击停止自动轮播' : '点击开启自动轮播'"
      >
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

// 动态壁纸配置
const WALLPAPER_CONFIG = {
  // 自动切换时间（毫秒）
  AUTO_SWITCH_INTERVAL: 3000,
  // 默认是否启用自动切换
  AUTO_SWITCH_ENABLED: false,
  // 默认展示的壁纸索引（当不自动切换时）（从0开始）
  DEFAULT_WALLPAPER_INDEX: 0,
  // 支持的图片格式
  IMAGE_EXTENSIONS: ['.jpg', '.jpeg', '.png', '.gif', '.webp'],
  // 支持的视频格式
  VIDEO_EXTENSIONS: ['.mp4', '.webm', '.ogg'],
  // 电脑屏幕比例（16:9）
  SCREEN_RATIO: 16 / 9
}

// 动态控制自动播放状态
const autoPlayEnabled = ref(WALLPAPER_CONFIG.AUTO_SWITCH_ENABLED)

// 动态媒体文件列表
const mediaFiles = ref([
  'wallpaper1.png',
  'wallpaper2.mp4',
  'wallpaper3.mp4',
  'wallpaper4.mp4',
  'wallpaper5.mp4'
])

// 过滤有效的媒体文件
const filteredMedia = computed(() => {
  const result = mediaFiles.value.filter(file => {
    const lowerFile = file.toLowerCase()
    const isImage = WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    const isVideo = WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    return isImage || isVideo
  })
  
  console.log('过滤后的媒体文件:', result)
  return result
})

// 壁纸状态
const currentMediaIndex = ref(0)
const autoPlayTimer = ref(null)
const videoElements = ref([])
const loadedMediaCount = ref(0)

// 自动播放状态文本
const autoPlayStatusText = computed(() => {
  return autoPlayEnabled.value ? '自动播放中' : '已暂停'
})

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

const currentMediaTitle = computed(() => {
  if (filteredMedia.value.length === 0) return '无可用壁纸'
  
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (!currentFile) return ''
  
  // 移除扩展名获取文件名
  const fileName = currentFile.replace(/\.[^/.]+$/, "")
  // 转换为友好名称（将 camelCase 或 snake_case 转换为空格分隔）
  return fileName
    .replace(/([A-Z])/g, ' $1')
    .replace(/_/g, ' ')
    .replace(/^./, str => str.toUpperCase())
    .trim()
})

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
const getVideoType = (filename) => {
  if (filename.endsWith('.mp4')) return 'video/mp4'
  if (filename.endsWith('.webm')) return 'video/webm'
  if (filename.endsWith('.ogg')) return 'video/ogg'
  return 'video/mp4'
}

const getMediaType = (filename) => {
  const lowerName = filename.toLowerCase()
  if (WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerName.endsWith(ext))) {
    return 'image'
  }
  if (WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerName.endsWith(ext))) {
    return 'video'
  }
  return 'unknown'
}

// 设置视频元素引用
const setVideoRef = (el, index) => {
  if (el) {
    videoElements.value[index] = el
  }
}

// 媒体加载完成回调
const onImageLoad = () => {
  loadedMediaCount.value++
  if (loadedMediaCount.value >= filteredMedia.value.length) {
    console.log('所有媒体文件加载完成')
  }
}

const onVideoLoaded = (event) => {
  const video = event.target
  const index = parseInt(video.dataset.index)
  console.log(`视频 ${index} 加载完成`, video)
  
  // 如果是当前视频，开始播放
  if (index === currentMediaIndex.value) {
    playCurrentVideo()
  }
  
  loadedMediaCount.value++
}

// 播放当前视频
const playCurrentVideo = async () => {
  await nextTick()
  
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video') {
    const videoEl = videoElements.value[currentMediaIndex.value]
    if (videoEl) {
      try {
        // 重置视频到开头
        videoEl.currentTime = 0
        
        // 尝试播放
        const playPromise = videoEl.play()
        if (playPromise !== undefined) {
          playPromise.then(() => {
            console.log(`视频 ${currentMediaIndex.value} 开始播放`)
          }).catch(error => {
            console.warn(`视频播放被阻止:`, error)
            // 如果是用户手势要求，可以在这里处理
          })
        }
      } catch (error) {
        console.error('播放视频失败:', error)
      }
    }
  }
}

// 停止所有视频
const stopAllVideos = () => {
  videoElements.value.forEach(video => {
    if (video && video.pause) {
      video.pause()
      video.currentTime = 0
    }
  })
}

const switchToMedia = async (index) => {
  if (index < 0 || index >= filteredMedia.value.length) {
    console.error('壁纸索引超出范围:', index)
    return
  }
  
  // 停止当前媒体
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video') {
    const videoEl = videoElements.value[currentMediaIndex.value]
    if (videoEl) {
      videoEl.pause()
      videoEl.currentTime = 0
    }
  }
  
  // 更新索引
  currentMediaIndex.value = index
  
  // 播放新视频（如果是视频类型）
  await nextTick()
  playCurrentVideo()
  
  // 保存到本地存储
  localStorage.setItem('lastWallpaperIndex', index.toString())
  
  console.log('切换到壁纸索引:', index)
}

const nextMedia = () => {
  if (filteredMedia.value.length === 0) return
  
  const nextIndex = (currentMediaIndex.value + 1) % filteredMedia.value.length
  switchToMedia(nextIndex)
}

// 切换自动播放状态
const toggleAutoPlay = () => {
  autoPlayEnabled.value = !autoPlayEnabled.value
  
  if (autoPlayEnabled.value) {
    // 开启自动播放
    startAutoPlay()
    ElMessage.success('已开启壁纸自动轮播')
  } else {
    // 停止自动播放
    stopAutoPlay()
    ElMessage.info('已停止壁纸自动轮播')
  }
  
  // 更新本地存储状态
  localStorage.setItem('autoPlayEnabled', autoPlayEnabled.value.toString())
}

const startAutoPlay = () => {
  stopAutoPlay()
  
  // 检查是否需要自动切换
  if (!autoPlayEnabled.value) {
    console.log('自动切换已禁用')
    return
  }
  
  if (filteredMedia.value.length <= 1) {
    console.log('媒体文件不足，不启动自动切换')
    return
  }
  
  autoPlayTimer.value = setInterval(() => {
    nextMedia()
  }, WALLPAPER_CONFIG.AUTO_SWITCH_INTERVAL)
  
  console.log('自动播放已启动，间隔:', WALLPAPER_CONFIG.AUTO_SWITCH_INTERVAL, 'ms')
}

const stopAutoPlay = () => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
    autoPlayTimer.value = null
    console.log('自动播放已停止')
  }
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

  // 从本地存储恢复自动播放状态
  const savedAutoPlay = localStorage.getItem('autoPlayEnabled')
  if (savedAutoPlay !== null) {
    autoPlayEnabled.value = savedAutoPlay === 'true'
  }
  
  // 优先从URL参数获取壁纸索引
  const urlWallpaperIndex = urlParams.get('wallpaper')
  let initialIndex = WALLPAPER_CONFIG.DEFAULT_WALLPAPER_INDEX
  
  // 如果有URL参数，使用URL指定的索引
  if (urlWallpaperIndex !== null) {
    const parsedIndex = parseInt(urlWallpaperIndex)
    if (!isNaN(parsedIndex)) {
      initialIndex = parsedIndex
      console.log('使用URL指定的壁纸索引:', initialIndex)
    }
  } else {
    // 检查是否有保存的最后一个索引
    const savedIndex = localStorage.getItem('lastWallpaperIndex')
    if (savedIndex !== null) {
      const parsedSavedIndex = parseInt(savedIndex)
      if (!isNaN(parsedSavedIndex)) {
        initialIndex = parsedSavedIndex
        console.log('使用保存的壁纸索引:', initialIndex)
      }
    }
  }
  
  // 确保索引在有效范围内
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
  
  console.log('最终使用的壁纸索引:', validIndex, '，媒体总数:', mediaCount)
  
  // 初始切换到指定的壁纸
  setTimeout(() => {
    console.log('开始切换壁纸到索引:', validIndex)
    switchToMedia(validIndex)
    
    // 如果启用自动切换且有多个壁纸时启动自动播放
    if (autoPlayEnabled.value && filteredMedia.value.length > 1) {
      console.log('自动播放已启用，启动自动播放')
      startAutoPlay()
    }
  }, 500)
  
  // 控制台输出调试信息
  console.log('配置中的默认索引:', WALLPAPER_CONFIG.DEFAULT_WALLPAPER_INDEX)
  console.log('自动切换当前状态:', autoPlayEnabled.value)
  console.log('媒体文件列表:', mediaFiles.value)
})

onUnmounted(() => {
  stopTitleAnimation()
  stopAutoPlay()
  stopAllVideos()
})

watch(systemLogo, (newLogo) => {
  localStorage.setItem('systemLogo', newLogo)
})

// 监听自动播放状态变化
watch(autoPlayEnabled, (newVal) => {
  if (newVal) {
    startAutoPlay()
  } else {
    stopAutoPlay()
  }
})
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  /* 统一背景色，使左右两侧视觉协调 */
  background: linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);;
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
  /* 统一左侧背景色，与右侧协调 */
  background: linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);;

  /* 固定左上角图标，不受窗口缩放影响 */
  .background-image {
    position: fixed; /* 改为fixed定位 */
    top: 20px;
    left: 20px;
    width: 80px;
    height: 80px;
    object-fit: contain;
    z-index: 999; /* 提高层级确保不被遮挡 */
    filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.2));
    transition: all 0.3s ease;
    cursor: pointer; /* 添加上手型光标 */
    
    &:hover {
      transform: scale(1.05);
      filter: drop-shadow(0 4px 12px rgba(74, 108, 183, 0.4));
    }
    
    &:active {
      transform: scale(0.98);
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
      /* 统一背景色 */
      linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);;
    background-image: 
      linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px),
      linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);;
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
    width: 80%;
    height: 70%;
    background: rgba(0, 0, 0, 0.2);
    border-radius: 12px;
    overflow: hidden;
    z-index: 2;
    box-shadow: 
      0 25px 50px rgba(0, 0, 0, 0.5),
      0 0 0 1px rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(10px);
    display: flex;
    flex-direction: column;
    
    // 16:9 电脑比例
    aspect-ratio: 16 / 9;
    max-width: calc(70vh * 16 / 9);
    
    .wallpaper-container {
      flex: 1;
      position: relative;
      overflow: hidden;
      border-radius: 8px 8px 0 0;
      background: #000; // 添加黑色背景防止空白
      
      .wallpaper-item {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        object-fit: cover;
        opacity: 0;
        transition: opacity 1.5s ease-in-out;
        pointer-events: none;
        
        &.active {
          opacity: 1;
        }
      }
      
      // 视频元素特殊样式
      video {
        background: #000;
        
        &.active {
          opacity: 1;
        }
      }
    }
    
    // 壁纸信息
    .wallpaper-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 20px;
      background: rgba(0, 0, 0, 0.7);
      border-top: 1px solid rgba(255, 255, 255, 0.1);
      color: white;
      font-size: 14px;
      font-weight: 500;
      min-height: 44px;
      backdrop-filter: blur(5px);
      
      .media-title {
        flex: 1;
        text-overflow: ellipsis;
        white-space: nowrap;
        overflow: hidden;
        padding-right: 10px;
        text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
      }
      
      .media-progress {
        background: rgba(74, 108, 183, 0.6);
        padding: 4px 12px;
        border-radius: 20px;
        font-size: 12px;
        font-weight: 600;
        white-space: nowrap;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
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
  /* 统一右侧背景色，与左侧协调 */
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

// 密码修改弹窗样式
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

// 壁纸加载动画
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>