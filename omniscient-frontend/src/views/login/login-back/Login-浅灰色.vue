<template>
  <div class="login-container">
    <!-- 左侧动态背景区域 -->
    <div class="login-background">
      <!-- 动态网格背景 -->
      <div class="dynamic-bg"></div>
      
      <!-- 动态壁纸区域 -->
      <div class="dynamic-wallpaper" :class="`border-style-${borderStyle}`">
        <div class="wallpaper-container" ref="wallpaperContainer">
          <!-- 图片类型壁纸 -->
          <template v-for="(media, index) in filteredMedia" :key="`media-${index}`">
            <img 
              v-if="getMediaType(media) === 'image'"
              :src="`/wallpaper/${media}`"
              :class="['wallpaper-item', { 'active': currentMediaIndex === index }]"
              :alt="`壁纸 ${index + 1}`"
              @load="onMediaLoad"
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
            >
              <source :src="`/wallpaper/${media}`" :type="getVideoType(media)">
              您的浏览器不支持视频播放
            </video>
          </template>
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

// 边框样式配置 - 保留并新增创意样式
/****
 *  parallelogram     (大切角平行四边形)
 *  circle            (圆形)
 *  diamond           (菱形)
 *  triangle          (三角形切角)
 *  wave              (波浪形)
 *  star              (星型)
 *  gradient-cut      (渐变切角)
 *  capsule           (胶囊形)
 */
const borderStyle = ref('capsule') 

// 动态壁纸核心配置
const WALLPAPER_CONFIG = {
  // 自动切换时间（毫秒）
  AUTO_SWITCH_INTERVAL: 5000,
  // 是否启用自动切换
  AUTO_SWITCH_ENABLED: false,
  // 默认展示的壁纸索引（当不自动切换时）（从0开始）
  DEFAULT_WALLPAPER_INDEX: 4,
  // 支持的图片格式
  IMAGE_EXTENSIONS: ['.jpg', '.jpeg', '.png', '.gif', '.webp'],
  // 支持的视频格式
  VIDEO_EXTENSIONS: ['.mp4', '.webm', '.ogg'],
  // 电脑屏幕比例（16:9）
  SCREEN_RATIO: 16 / 9
}

// 自动播放控制
const autoPlayEnabled = ref(WALLPAPER_CONFIG.AUTO_SWITCH_ENABLED)
const mediaFiles = ref([
  'wallpaper1.png',
  'wallpaper2.png',
  'wallpaper3.png',
  'wallpaper4.png',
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
      } catch (e) {}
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
    
  } catch (error) {}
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
    // 修改标题渐变色为浅色系（暖灰+浅青）
    const color1 = `hsl(${hue < 180 ? 180 + hue : hue - 180}, 30%, 45%)`
    const color2 = `hsl(${(hue + 40) % 360 < 180 ? 180 + (hue + 40) % 360 : (hue + 40) % 360 - 180}, 30%, 55%)`
    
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

// 路由跳转
const goToRegister = () => router.push('/register')
const goToForgetPwd = () => router.push('/resetPassword')

// 生命周期
onMounted(() => {
  console.log('媒体文件列表：', mediaFiles.value)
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
  console.log('最终使用的壁纸索引:', validIndex, '，媒体总数:', mediaCount)
  // 初始化壁纸
  setTimeout(() => {
    console.log('开始切换壁纸到索引:', validIndex)
    switchToMedia(validIndex)
    if (autoPlayEnabled.value && filteredMedia.value.length > 1) startAutoPlay()
  }, 500)
// 在控制台输出调试信息
  console.log('配置中的默认索引:', WALLPAPER_CONFIG.DEFAULT_WALLPAPER_INDEX)
  console.log('自动切换是否启用:', WALLPAPER_CONFIG.AUTO_SWITCH_ENABLED = false ? '是' : '否' )
})

onUnmounted(() => {
  stopTitleAnimation()
  stopAutoPlay()
  stopAllVideos()
})

// 监听Logo变化
watch(systemLogo, (newLogo) => {
  localStorage.setItem('systemLogo', newLogo)
})

// 监听自动播放状态
watch(autoPlayEnabled, (newVal) => {
  newVal ? startAutoPlay() : stopAutoPlay()
})
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  /* 修改主背景为浅色系（暖灰+浅青） */
  background: linear-gradient(135deg, #f8fafc 0%, #e8f4f8 100%);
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
  /* 修改左侧背景为浅色系 */
  background: linear-gradient(135deg, #f8fafc 0%, #e8f4f8 100%);

  // 左上角系统图标 - 修复缩放问题
  .background-image {
    position: fixed;
    top: 20px;
    left: 20px;
    width: 80px !important;
    height: 80px !important;
    min-width: 80px;
    min-height: 80px;
    max-width: 80px;
    max-height: 80px;
    object-fit: contain;
    z-index: 999;
    filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.1));
    cursor: pointer;
    transform: none !important;
    transition: filter 0.3s ease !important;
    
    &:hover {
      filter: drop-shadow(0 4px 12px rgba(107, 114, 128, 0.2));
    }
    
    &:active {
      transform: scale(0.98) !important;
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
    /* 修改网格背景为浅色系 */
    background: 
      radial-gradient(circle at 20% 20%, rgba(107, 114, 128, 0.05) 0%, transparent 25%),
      radial-gradient(circle at 80% 80%, rgba(156, 163, 175, 0.05) 0%, transparent 25%),
      linear-gradient(135deg, #f8fafc 0%, #e8f4f8 100%);
    background-image: 
      linear-gradient(rgba(107, 114, 128, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(107, 114, 128, 0.03) 1px, transparent 1px),
      linear-gradient(135deg, #f8fafc 0%, #e8f4f8 100%);
    background-size: 
      40px 40px,
      40px 40px,
      100% 100%;
    animation: 
      bgMove 20s linear infinite,
      bgPulse 8s ease-in-out infinite alternate,
      gridShift 15s linear infinite;
  }

  // 动态壁纸区域 - 基础样式
  .dynamic-wallpaper {
    position: relative;
    width: 80%;
    height: 70%;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 12px;
    overflow: hidden;
    z-index: 2;
    box-shadow: 
      0 25px 50px rgba(0, 0, 0, 0.08),
      0 0 0 1px rgba(255, 255, 255, 0.5);
    backdrop-filter: blur(10px);
    display: flex;
    flex-direction: column;
    transition: all 0.5s ease;
    
    // 1. 大切角平行四边形
    &.border-style-parallelogram {
      clip-path: polygon(0 0, 90% 0, 100% 10%, 100% 100%, 10% 100%, 0 90%);
      border: 2px solid rgba(255, 255, 255, 0.9);
    }
    
    // 2. 圆形
    &.border-style-circle {
      clip-path: circle(50% at 50% 50%);
      border: 3px solid rgba(107, 114, 128, 0.6);
      aspect-ratio: 1 / 1;
      max-width: 70vh;
    }
    
    // 3. 3:2菱形
    &.border-style-diamond {
      clip-path: polygon(50% 0%, 100% 50%, 50% 100%, 0% 50%);
      border: 2px solid rgba(59, 130, 246, 0.5);
      aspect-ratio: 3 / 2;
      max-width: calc(70vh * 3 / 2);
    }
    
    // 4. 两边切三角形
    &.border-style-triangle {
      clip-path: polygon(10% 0, 90% 0, 100% 50%, 90% 100%, 10% 100%, 0 50%);
      border: 2px solid rgba(107, 114, 128, 0.6);
    }
    
    // 5. 波浪形（新增创意样式）
    &.border-style-wave {
      clip-path: polygon(
        0% 20%, 5% 0%, 10% 20%, 15% 0%, 20% 20%, 25% 0%, 30% 20%, 35% 0%, 40% 20%, 45% 0%, 50% 20%,
        55% 0%, 60% 20%, 65% 0%, 70% 20%, 75% 0%, 80% 20%, 85% 0%, 90% 20%, 95% 0%, 100% 20%,
        95% 40%, 100% 60%, 95% 80%, 100% 100%, 95% 80%, 90% 100%, 85% 80%, 80% 100%, 75% 80%, 70% 100%,
        65% 80%, 60% 100%, 55% 80%, 50% 100%, 45% 80%, 40% 100%, 35% 80%, 30% 100%, 25% 80%, 20% 100%,
        15% 80%, 10% 100%, 5% 80%, 0% 100%, 5% 80%, 0% 60%, 5% 40%
      );
      border: 2px solid rgba(59, 130, 246, 0.5);
      background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(243, 244, 246, 0.1) 100%);
    }
    
    // 6. 星型（新增创意样式）
    &.border-style-star {
      clip-path: polygon(
        50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%
      );
      border: 2px solid rgba(245, 158, 11, 0.6);
      aspect-ratio: 1 / 1;
      max-width: 70vh;
    }
    
    // 7. 渐变切角（新增创意样式）
    &.border-style-gradient-cut {
      clip-path: polygon(
        20% 0%, 80% 0%, 100% 20%, 100% 80%, 80% 100%, 20% 100%, 0% 80%, 0% 20%
      );
      border: none;
      background: linear-gradient(135deg, 
        rgba(255, 255, 255, 0.2) 0%, 
        rgba(243, 244, 246, 0.1) 50%, 
        rgba(229, 231, 235, 0.1) 100%
      );
      box-shadow: 
        inset 0 0 0 2px rgba(255, 255, 255, 0.5),
        0 0 40px rgba(0, 0, 0, 0.05);
    }
    
    // 8. 胶囊形（新增创意样式）
    &.border-style-capsule {
      clip-path: polygon(
        10% 0%, 90% 0%, 100% 0%, 100% 100%, 90% 100%, 10% 100%, 0% 100%, 0% 0%
      );
      border-radius: 50px;
      border: 2px solid rgba(16, 185, 129, 0.5);
      aspect-ratio: 4 / 2;
      max-width: calc(70vh * 2);
      background: linear-gradient(135deg, 
        rgba(255, 255, 255, 0.2) 0%, 
        rgba(243, 244, 246, 0.1) 50%, 
        rgba(229, 231, 235, 0.1) 100%
      );
      box-shadow: 
        inset 0 0 0 2px rgba(255, 255, 255, 0.5),
        0 0 40px rgba(0, 0, 0, 0.05);
    }
    
    .wallpaper-container {
      flex: 1;
      position: relative;
      overflow: hidden;
      border-radius: 8px 8px 0 0;
      background: #f3f4f6;
      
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
      
      video {
        background: #f3f4f6;
        
        &.active {
          opacity: 1;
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
  backdrop-filter: blur(10px);
  position: relative;
}

.login-card {
  width: 65%;
  max-width: 440px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border-radius: 10px;
  padding: 38px;
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  z-index: 2;
  position: relative;
}

.login-header {
    margin: 0 0 18px 0;
}

.system-logo {
  width: 100px;
  height: 100px;
  /* 修改Logo渐变为浅色系（暖灰+浅蓝） */
  background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: -5px auto 10px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  box-shadow: 
    0 10px 30px rgba(107, 114, 128, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.5);
  
  &.animate {
    animation: logoSpin 0.6s ease-out;
  }
  
  &:hover {
    transform: scale(1.1) rotate(15deg);
    box-shadow: 
      0 15px 40px rgba(107, 114, 128, 0.3),
      0 0 0 3px rgba(255, 255, 255, 0.8);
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
    /* 修改标题默认渐变为浅色系 */
    background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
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
  /* 修改标题装饰线为浅色系 */
  background: linear-gradient(90deg, 
    transparent 0%, 
    rgba(107, 114, 128, 0.4) 25%,
    rgba(71, 85, 105, 0.6) 50%,
    rgba(107, 114, 128, 0.4) 75%,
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
      border: 2px solid rgba(226, 232, 240, 0.8);
      border-radius: 12px;
      font-size: 18px;
      transition: all 0.3s ease;
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(5px);
      
      &:focus {
        outline: none;
        /* 修改输入框聚焦边框色为浅色系 */
        border-color: #94a3b8;
        box-shadow: 
          0 0 0 3px rgba(148, 163, 184, 0.1),
          inset 0 2px 4px rgba(0, 0, 0, 0.02);
        transform: translateY(-2px);
      }
      
      &::placeholder {
        color: #94a3b8;
      }
    }
    
    .input-icon {
      position: absolute;
      left: 16px;
      top: 50%;
      transform: translateY(-50%);
      color: #94a3b8;
      font-size: 18px;
      transition: color 0.3s ease;
    }
    
    .password-toggle-icon {
      position: absolute;
      right: 16px;
      top: 50%;
      transform: translateY(-50%);
      color: #94a3b8;
      font-size: 18px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        color: #64748b;
        transform: translateY(-50%) scale(1.1);
      }
    }
    
    &:focus-within {
      .input-icon {
        color: #64748b;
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
        /* 修改复选框选中色为浅色系 */
        accent-color: #94a3b8;
        cursor: pointer;
      }
      
      span {
        font-size: 14px;
        color: #475569;
        user-select: none;
      }
    }
  }
  
  .login-btn {
    width: 100%;
    padding: 16px;
    /* 修改登录按钮渐变为浅色系 */
    background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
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
        0 10px 25px rgba(107, 114, 128, 0.2),
        0 0 0 1px rgba(255, 255, 255, 0.5);
    }
  }
  
  .login-footer {
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid rgba(226, 232, 240, 0.8);
    text-align: center;
    
    .copyright {
      font-size: 12px;
      color: #64748b;
      margin-bottom: 8px;
    }
    
    .version {
      font-size: 11px;
      color: #94a3b8;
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
      0 25px 50px rgba(0, 0, 0, 0.08),
      0 0 0 1px rgba(255, 255, 255, 0.8);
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
        color: #334155;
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
    /* 修改弹窗图标背景为浅色系 */
    background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12px;
    box-shadow: 
      0 8px 20px rgba(107, 114, 128, 0.2),
      inset 0 1px 0 rgba(255, 255, 255, 0.5);
    
    .icon {
      font-size: 28px;
      color: white;
    }
  }
  
  .dialog-subtitle {
    color: #64748b;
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
      color: #475569;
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
        inset 0 2px 4px rgba(0, 0, 0, 0.01),
        0 1px 0 rgba(255, 255, 255, 0.8);
      
      &:hover {
        border-color: #cbd5e1;
        box-shadow: 
          inset 0 2px 4px rgba(0, 0, 0, 0.01),
          0 2px 8px rgba(107, 114, 128, 0.05);
      }
      
      &.is-focus {
        border-color: #94a3b8;
        box-shadow: 
          0 0 0 3px rgba(148, 163, 184, 0.1),
          inset 0 2px 4px rgba(0, 0, 0, 0.01);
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
    color: #475569;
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
        background: #fca5a5;
      }
      
      &.medium {
        background: #fbbf24;
      }
      
      &.strong {
        background: #4ade80;
      }
      
      &.very-strong {
        background: #22c55e;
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
    color: #94a3b8;
    padding: 6px 10px;
    border-radius: 6px;
    background: #f8fafc;
    transition: all 0.3s ease;
    
    &.valid {
      color: #16a34a;
      background: rgba(22, 163, 74, 0.05);
      
      .hint-icon {
        color: #16a34a;
        font-weight: bold;
      }
    }
    
    .hint-icon {
      font-size: 10px;
      color: #94a3b8;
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
    color: #475569;
    font-weight: 500;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      border-color: #cbd5e1;
      background: #f8fafc;
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
    }
  }
  
  .confirm-btn {
    flex: 1;
    padding: 10px;
    border-radius: 8px;
    /* 修改确认按钮渐变为浅色系 */
    background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
    border: none;
    color: white;
    font-weight: 500;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      transform: translateY(-1px);
      box-shadow: 
        0 4px 12px rgba(107, 114, 128, 0.2),
        0 0 0 1px rgba(255, 255, 255, 0.5);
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
      0 25px 50px rgba(0, 0, 0, 0.08),
      0 0 0 1px rgba(255, 255, 255, 0.8);
    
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
  0% { background-position: 0 0, 0 0, 0 0; }
  100% { background-position: 40px 40px, 40px 40px, 0 0; }
}

@keyframes bgPulse {
  0% { opacity: 1; filter: brightness(1); }
  100% { opacity: 1; filter: brightness(1.02); }
}

@keyframes gridShift {
  0% { background-position: 0 0, 0 0, 0 0; }
  50% { background-position: 20px 20px, 20px 20px, 0 0; }
  100% { background-position: 40px 40px, 40px 40px, 0 0; }
}

@keyframes logoSpin {
  0% { transform: scale(1) rotate(0deg); }
  50% { transform: scale(1.2) rotate(180deg); }
  100% { transform: scale(1) rotate(360deg); }
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(148, 163, 184, 0.3), 0 6px 20px rgba(107, 114, 128, 0.1); }
  70% { box-shadow: 0 0 0 10px rgba(148, 163, 184, 0), 0 6px 20px rgba(107, 114, 128, 0.1); }
  100% { box-shadow: 0 0 0 0 rgba(148, 163, 184, 0), 0 6px 20px rgba(107, 114, 128, 0.1); }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>