<template>
  <div class="login-container" :style="{ background: dynamicBackground }">
    <!-- 核心翻转卡片容器 -->
    <div class="flip-card-wrapper">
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
                  @load="onMediaLoad(index)"
                  @click.stop="handleFlipClick"
                  :ref="el => wallpaperImageRefs[index] = el" 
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
                  @loadeddata="onMediaLoad(index)"
                  @click.stop="handleFlipClick"
                >
                  <source :src="`/wallpaper/${media}`" :type="getVideoType(media)">
                  您的浏览器不支持视频播放
                </video>
              </template>
            </div>
            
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
                <img  src="/login/HPG_CX.png"  class="system-icon" style="width: 68px;">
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
                  v-model="loginName"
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
import { userLogin, resetPassword } from '@/router/user'
import { SYSTEM_NAME, SYSTEM_VERSION, COMPANY_NAME, COPYRIGHT_YEAR} from '@/utils/constants'

const router = useRouter()
const route = useRoute()

// ===================== 核心状态管理 =====================
// 卡片翻转状态 - 初始化时根据URL参数判断是否从退出登录跳转
const isFlipped = ref(route.query.logout === 'true')
// 卡片DOM引用 - 用于精确控制翻转动画
const flipCardRef = ref(null)
// 鼠标是否在卡片内 - 用于控制提示框显示逻辑
const isMouseInCard = ref(false)
// 是否已显示过提示框 - 避免重复显示
const hasShownTip = ref(false)
// 提示框计时器 - 用于自动隐藏提示
const tipTimer = ref(null)

// ===================== 动态背景相关 =====================
// 首次加载标记KEY（用于区分首次打开和返回页）
const FIRST_LOAD_FLAG_KEY = 'loginPageFirstLoad'
// 判断是否为首次加载（无标记则为首次）
const isFirstLoad = ref(!localStorage.getItem(FIRST_LOAD_FLAG_KEY))
// ===================== 背景色持久化管理 =====================
// 背景色本地存储KEY
const BACKGROUND_STORAGE_KEY = 'loginPageBackground'
// 当前背景色（优先从本地存储读取）
const persistedBackground = ref(localStorage.getItem(BACKGROUND_STORAGE_KEY) || DEFAULT_BACKGROUND)

// 动态背景样式
// const dynamicBackground = ref('linear-gradient(181deg, rgb(0 0 0) 0%, rgb(54 105 232) 100%)')
// 重写动态背景计算属性 - 优先使用持久化的背景色
const dynamicBackground = computed({
  get() {
    return persistedBackground.value
  },
  set(newValue) {
    persistedBackground.value = newValue
    // 同步更新到本地存储
    localStorage.setItem(BACKGROUND_STORAGE_KEY, newValue)
  }
})

// 默认背景渐变
// const DEFAULT_BACKGROUND = 'linear-gradient(181deg, rgb(0 0 0) 0%, rgb(54 105 232) 100%)'
const DEFAULT_BACKGROUND = 'linear-gradient(181deg, rgb(240, 208, 160) 0%, rgb(0, 64, 96) 100%)'
// Canvas元素引用
const colorExtractCanvas = ref(document.createElement('canvas'))
const colorExtractCtx = ref(colorExtractCanvas.value.getContext('2d', { willReadFrequently: true }))
// 壁纸图片引用数组
const wallpaperImageRefs = ref([])
const colorCache = ref(new Map()) // 缓存：媒体路径 → 颜色数组

// ===================== 提示框控制 =====================
// 正面提示框可见状态
const isFrontTipVisible = ref(false)
// 背面提示框可见状态
const isBackTipVisible = ref(false)

// ===================== 基础表单数据 =====================
const loginName = ref('')          // 用户名
const password = ref('')       // 密码
const rememberMe = ref(true)           // 记住密码
const loading = ref(false)             // 登录加载状态
const showPassword = ref(false)        // 密码可见性切换

// ===================== Logo与标题动画 =====================
const logoAnimating = ref(false)          // Logo是否正在动画
const titleHue = ref(0)                   // 标题颜色色相值
const titleAnimation = ref(null)          // 标题动画计时器
const isTitleHovered = ref(false)         // 鼠标是否悬浮在标题上

// ===================== 动态壁纸核心配置 =====================
const WALLPAPER_CONFIG = {
  AUTO_SWITCH_INTERVAL: 5000,    // 自动切换间隔(ms)
  AUTO_SWITCH_ENABLED: false,    // 默认是否开启自动切换
  DEFAULT_WALLPAPER_INDEX: 0,    // 默认壁纸索引
  IMAGE_EXTENSIONS: ['.jpg', '.jpeg', '.png', '.gif', '.webp'], // 支持的图片格式
  VIDEO_EXTENSIONS: ['.mp4', '.webm', '.ogg'], // 支持的视频格式
  SCREEN_RATIO: 16 / 9           // 壁纸显示比例
}

// ===================== 壁纸管理 =====================
const autoPlayEnabled = ref(WALLPAPER_CONFIG.AUTO_SWITCH_ENABLED) // 自动播放开关
// 壁纸文件列表 -不要超过三个，浏览器容易卡死
const mediaFiles = ref([
  // 'wallpaper2.mp4',
  'wallpaper7.mp4',
  'wallpaper4.mp4',
  'wallpaper6.mp4'
])

// 过滤有效媒体文件 - 只保留配置中支持的格式
const filteredMedia = computed(() => {
  return mediaFiles.value.filter(file => {
    const lowerFile = file.toLowerCase()
    const isImage = WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    const isVideo = WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerFile.endsWith(ext))
    return isImage || isVideo
  })
})

// 壁纸状态管理
const currentMediaIndex = ref(0)    // 当前显示的壁纸索引
const autoPlayTimer = ref(null)     // 自动切换计时器
const videoElements = ref([])       // 视频元素引用数组
const loadedMediaCount = ref(0)     // 已加载的媒体数量
const wallpaperLoaded = ref({}) // 记录每个壁纸是否已加载完成


// ===================== 密码过期修改 =====================
const showPasswordExpiredDialog = ref(false) // 密码过期弹窗显示状态
const changingPassword = ref(false)         // 密码修改中状态
const passwordFormRef = ref()               // 密码表单引用

// 密码修改表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// ===================== 计算属性 =====================
// 弹窗标题 - 根据修改状态动态变化
const dialogTitle = computed(() => changingPassword.value ? '正在修改密码...' : '密码已过期')
// 系统名称字符数组 - 用于标题逐字动画
const systemNameChars = computed(() => SYSTEM_NAME.split(''))
// 当前年份 - 用于版权信息
const currentYear = computed(() => COPYRIGHT_YEAR)
const companyName = COMPANY_NAME  // 公司名称
const systemVersion = SYSTEM_VERSION    // 系统版本

// ===================== 密码强度校验 =====================
const hasUpperCase = computed(() => /[A-Z]/.test(passwordForm.newPassword)) // 包含大写字母
const hasLowerCase = computed(() => /[a-z]/.test(passwordForm.newPassword)) // 包含小写字母
const hasNumber = computed(() => /\d/.test(passwordForm.newPassword))       // 包含数字
const hasSymbol = computed(() => /[_@!]/.test(passwordForm.newPassword))    // 包含特殊符号
const hasMinLength = computed(() => passwordForm.newPassword.length >= 8)   // 长度≥8位

// 密码强度等级 - 0-4级：极弱、弱、中、强、极强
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

// 密码强度文本描述
const strengthText = computed(() => {
  const levels = ['极弱', '弱', '中', '强', '极强']
  return levels[strengthLevel.value]
})

// 表单是否有效 - 密码强度≥2级且所有字段已填写
const isFormValid = computed(() => {
  return passwordForm.oldPassword && 
         passwordForm.newPassword && 
         passwordForm.confirmPassword &&
         strengthLevel.value >= 2
})

// ===================== 表单验证规则 =====================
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

// ===================== 颜色提取核心方法 =====================
/**
 * 从图片提取主色调和辅助色
 * @param {HTMLImageElement} image 图片元素
 * @returns {Array} [主色, 辅助色] 十六进制颜色数组
 */
const extractMainColors = (image, mediaPath) => {
   // 先查缓存
  if (colorCache.value.has(mediaPath)) {
    return colorCache.value.get(mediaPath)
  }

  try {
    // 设置canvas尺寸（缩小采样，提高性能）
    const sampleSize = 50
    const aspectRatio = image.width / image.height
    let width, height
    
    if (aspectRatio > 1) {
      width = sampleSize
      height = Math.floor(sampleSize / aspectRatio)
    } else {
      height = sampleSize
      width = Math.floor(sampleSize * aspectRatio)
    }
    
    colorExtractCanvas.value.width = width
    colorExtractCanvas.value.height = height
    
    // 绘制图片到canvas
    colorExtractCtx.value.drawImage(image, 0, 0, width, height)
    
    // 获取像素数据
    const imageData = colorExtractCtx.value.getImageData(0, 0, width, height)
    const pixels = imageData.data
    const colorMap = {}
    const totalPixels = pixels.length / 4
    
    // 遍历像素，统计颜色出现频率（降采样减少计算量）
    for (let i = 0; i < pixels.length; i += 8) { // 每8个像素采样一次
      const r = pixels[i]
      const g = pixels[i + 1]
      const b = pixels[i + 2]
      const a = pixels[i + 3]
      
      // 跳过透明像素
      if (a < 128) continue
      
      // 颜色量化（减少颜色数量，避免噪点）
      const quantizedR = Math.floor(r / 16) * 16
      const quantizedG = Math.floor(g / 16) * 16
      const quantizedB = Math.floor(b / 16) * 16
      
      const colorKey = `${quantizedR},${quantizedG},${quantizedB}`
      colorMap[colorKey] = (colorMap[colorKey] || 0) + 1
    }
    
    // 按出现频率排序颜色
    const sortedColors = Object.entries(colorMap)
      .sort((a, b) => b[1] - a[1])
      .map(item => {
        const [r, g, b] = item[0].split(',').map(Number)
        return {
          rgb: [r, g, b],
          hex: rgbToHex(r, g, b),
          count: item[1],
          ratio: item[1] / totalPixels
        }
      })
    
    // 提取主色和辅助色（确保颜色有足够差异）
    if (sortedColors.length === 0) return null
    
    const mainColor = sortedColors[0]
    let secondaryColor = sortedColors[1] || mainColor
    
    // 如果主色和辅助色太接近，找差异大的
    if (sortedColors.length > 1 && getColorDistance(mainColor.rgb, secondaryColor.rgb) < 50) {
      for (let i = 2; i < sortedColors.length; i++) {
        if (getColorDistance(mainColor.rgb, sortedColors[i].rgb) > 50) {
          secondaryColor = sortedColors[i]
          break
        }
      }
    }
    
    return [mainColor.hex, secondaryColor.hex]
  } catch (error) {
    console.error('颜色提取失败:', error)
    return null
  }
}

/**
 * RGB转十六进制颜色
 * @param {number} r 红
 * @param {number} g 绿
 * @param {number} b 蓝
 * @returns {string} 十六进制颜色
 */
const rgbToHex = (r, g, b) => {
  return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`
}

/**
 * 计算两个RGB颜色的欧氏距离
 * @param {Array} color1 [r,g,b]
 * @param {Array} color2 [r,g,b]
 * @returns {number} 距离值
 */
const getColorDistance = (color1, color2) => {
  const rDiff = color1[0] - color2[0]
  const gDiff = color1[1] - color2[1]
  const bDiff = color1[2] - color2[2]
  return Math.sqrt(rDiff * rDiff + gDiff * gDiff + bDiff * bDiff)
}

/**
 * 从视频第一帧提取颜色
 * @param {HTMLVideoElement} video 视频元素
 * @returns {Promise<Array>} [主色, 辅助色] 十六进制颜色数组
 */
const extractColorsFromVideo = async (video, mediaPath) => {
  if (colorCache.value.has(mediaPath)) {
    return colorCache.value.get(mediaPath)
  }

  try {
    // 强制等待视频加载完成（最多等待3秒）
    let waitCount = 0
    while (video.readyState < 2 && waitCount < 30) {
      await new Promise(resolve => setTimeout(resolve, 100))
      waitCount++
    }
    
    // 如果还是加载失败，返回默认颜色 
    if (video.readyState < 2) {
      console.warn('视频加载超时，使用默认颜色')
      return ['#4299e1', '#9f7aea'] // 备用颜色
    }
    
    // 绘制第一帧到canvas
    colorExtractCanvas.value.width = video.videoWidth || 300
    colorExtractCanvas.value.height = video.videoHeight || 200
    colorExtractCtx.value.drawImage(video, 0, 0)
    
    // 创建临时图片元素
    const img = new Image()
    img.crossOrigin = 'anonymous'
    
    return new Promise((resolve) => {
      img.onload = () => {
        const colors = extractMainColors(img)
        // 如果提取失败，返回备用颜色
        resolve(colors || ['#4299e1', '#9f7aea'])
      }
      // 图片加载失败的兜底
      img.onerror = () => {
        resolve(['#4299e1', '#9f7aea'])
      }
      img.src = colorExtractCanvas.value.toDataURL()
    })
  } catch (error) {
    console.error('视频颜色提取失败:', error)
    // 异常兜底：返回备用颜色
    return ['#4299e1', '#9f7aea']
  }
}

/**
 * 更新背景渐变（确保首次加载必更）
 * @param {number} index 壁纸索引
 * @param {boolean} forceUpdate 是否强制更新（默认false）
 */
const updateBackgroundGradient = async (index, forceUpdate = false) => {
  try {
    const media = filteredMedia.value[index]
    if (!media) {
      dynamicBackground.value = DEFAULT_BACKGROUND
      return
    }
    
    const mediaPath = `/wallpaper/${media}`
    const mediaType = getMediaType(media)
    let colors = null
    
    if (mediaType === 'image') {
      const imgElement = wallpaperImageRefs.value[index]
      if (imgElement && imgElement.complete) {
        colors = extractMainColors(imgElement, mediaPath)
      }
    } else if (mediaType === 'video') {
      const videoElement = videoElements.value[index]
      if (videoElement) {
        colors = await extractColorsFromVideo(videoElement, mediaPath)
      }
    }
    
    // 增加colors兜底
    if (colors && colors.length === 2) {
      const color1Rgb = hexToRgb(colors[0])
      const color2Rgb = hexToRgb(colors[1])
      const brightness1 = getColorBrightness(color1Rgb)
      const brightness2 = getColorBrightness(color2Rgb)
      
      let topColor, bottomColor
      if (brightness1 > brightness2) {
        topColor = colors[1]
        bottomColor = colors[0]
      } else {
        topColor = colors[0]
        bottomColor = colors[1]
      }
      
      const topRgb = hexToRgbString(topColor)
      const bottomRgb = hexToRgbString(bottomColor)
      dynamicBackground.value = `linear-gradient(181deg, ${bottomRgb} 0%, ${topRgb} 100%)`
    } else {
      // 用当前视频/图片的备用渐变
      if (mediaType === 'video') {
        // 视频兜底渐变（和系统主色匹配）
        dynamicBackground.value = 'linear-gradient(181deg, rgb(0 64 96) 0%, rgb(66 153 225) 100%)'
      } else {
        // 图片兜底渐变
        dynamicBackground.value = 'linear-gradient(181deg, rgb(159 122 234) 0%, rgb(66 153 225) 100%)'
      }
    }
    
    if (isFirstLoad.value) {
      localStorage.setItem(FIRST_LOAD_FLAG_KEY, 'false')
      isFirstLoad.value = false
    }
  } catch (error) {
    console.error('更新背景失败:', error)
    // 异常兜底也不用默认背景，用系统主色渐变
    dynamicBackground.value = 'linear-gradient(181deg, rgb(0 64 96) 0%, rgb(66 153 225) 100%)'
  }
}

/**
 * 十六进制转RGB
 * @param {string} hex 十六进制颜色
 * @returns {Array} [r,g,b]
 */
const hexToRgb = (hex) => {
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  return [r, g, b]
}

/**
 * 十六进制转RGB字符串
 * @param {string} hex 十六进制颜色
 * @returns {string} rgb(r,g,b)
 */
const hexToRgbString = (hex) => {
  const [r, g, b] = hexToRgb(hex)
  return `rgb(${r} ${g} ${b})`
}

/**
 * 获取颜色亮度（0-255）
 * @param {Array} rgb [r,g,b]
 * @returns {number} 亮度值
 */
const getColorBrightness = (rgb) => {
  return (rgb[0] * 299 + rgb[1] * 587 + rgb[2] * 114) / 1000
}

// ===================== 媒体文件处理 =====================
/**
 * 获取视频MIME类型
 * @param {string} filename 文件名
 * @returns {string} MIME类型
 */
const getVideoType = (filename) => {
  if (filename.endsWith('.mp4')) return 'video/mp4'
  if (filename.endsWith('.webm')) return 'video/webm'
  if (filename.endsWith('.ogg')) return 'video/ogg'
  return 'video/mp4'
}

/**
 * 判断媒体文件类型
 * @param {string} filename 文件名
 * @returns {string} image/video/unknown
 */
const getMediaType = (filename) => {
  const lowerName = filename.toLowerCase()
  if (WALLPAPER_CONFIG.IMAGE_EXTENSIONS.some(ext => lowerName.endsWith(ext))) return 'image'
  if (WALLPAPER_CONFIG.VIDEO_EXTENSIONS.some(ext => lowerName.endsWith(ext))) return 'video'
  return 'unknown'
}

/**
 * 存储视频元素引用
 * @param {HTMLVideoElement} el 视频元素
 * @param {number} index 索引
 */
const setVideoRef = (el, index) => {
  if (el) {
    videoElements.value[index] = el // 直接赋值到对应索引
  } else {
    videoElements.value[index] = null // 元素销毁时置空
  }
}

/**
 * 媒体加载完成回调
 */
const onMediaLoad = (index) => {
  wallpaperLoaded.value[index] = true  // 标记对应索引壁纸已加载
  loadedMediaCount.value++
  
  // 仅当前索引的壁纸加载完成后，立即显示
  if (index === currentMediaIndex.value) {
    playCurrentVideo()
    updateBackgroundGradient(index, true)
  }
}

/**
 * 播放当前选中的视频
 */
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

/**
 * 停止所有视频播放
 */
const stopAllVideos = () => {
  videoElements.value.forEach(video => {
    if (video) {
      video.pause()
      video.currentTime = 0
    }
  })
}

// ===================== 壁纸切换控制 =====================
/**
 * 切换到指定索引的壁纸
 * @param {number} index 壁纸索引
 */
const switchToMedia = async (index) => {
  if (index < 0 || index >= filteredMedia.value.length) return
  
  // 停止当前播放的视频
  const currentFile = filteredMedia.value[currentMediaIndex.value]
  if (currentFile && getMediaType(currentFile) === 'video') {
    const videoEl = videoElements.value[currentMediaIndex.value]
    if (videoEl) {
      videoEl.pause()
      videoEl.currentTime = 0
    }
  }
  
  // 先更新索引，等待DOM渲染完成后再设置active
  currentMediaIndex.value = index
  await nextTick()
  
  // 切换active类
  filteredMedia.value.forEach((_, idx) => {
    const isImage = getMediaType(filteredMedia.value[idx]) === 'image'
    const el = isImage 
      ? wallpaperImageRefs.value[idx] 
      : videoElements.value[idx]
    
    if (el) {
      if (idx === index) {
        el.classList.add('active')
      } else {
        el.classList.remove('active')
      }
    }
  })
  
  // ========== 无论壁纸是否加载，强制更新背景 ==========
  // 1. 立即播放当前视频
  if (wallpaperLoaded.value[index]) {
    playCurrentVideo()
  }
  // 2. 强制更新背景（无论是否加载完成都执行）
  await updateBackgroundGradient(index, true)
  // ===========================================================
  
  localStorage.setItem('lastWallpaperIndex', index.toString())
}

/**
 * 切换到下一张壁纸
 */
const nextMedia = () => {
  if (filteredMedia.value.length === 0) return
  const nextIndex = (currentMediaIndex.value + 1) % filteredMedia.value.length
  switchToMedia(nextIndex)
}

/**
 * 切换自动播放状态
 */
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

/**
 * 启动自动播放
 */
const startAutoPlay = () => {
  stopAutoPlay()
  if (!autoPlayEnabled.value || filteredMedia.value.length <= 1) return
  
  autoPlayTimer.value = setInterval(() => {
    nextMedia()
  }, WALLPAPER_CONFIG.AUTO_SWITCH_INTERVAL)
}

/**
 * 停止自动播放
 */
const stopAutoPlay = () => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
    autoPlayTimer.value = null
  }
}

// ===================== 卡片翻转核心逻辑 =====================
const prevAutoPlayState = ref(autoPlayEnabled.value) // 记忆翻转前的自动播放状态
const isFlipAnimating = ref(false) // 标记翻转动画是否正在执行
/**
 * 切换卡片翻转状态 - 核心动画控制方法
 */
const toggleFlip = () => {
  if (isFlipAnimating.value) return // 避免重复触发
  isFlipAnimating.value = true
  
  isFlipped.value = !isFlipped.value
  
  // 翻转到登录页（背面）：延迟清理视频缓存，避开动画过程
  if (isFlipped.value) {
    prevAutoPlayState.value = autoPlayEnabled.value
    autoPlayEnabled.value = false
    stopAutoPlay() // 先停止轮播
    // 延迟300ms（翻转动画时长800ms，中间执行）清理缓存，避开视觉闪烁
    setTimeout(() => {
      clearVideoCache()
    }, 300)
  } else {
    // 翻转回壁纸页（正面）：先恢复视频源，再恢复自动播放
    restoreVideoSources() // 先恢复视频源
    autoPlayEnabled.value = prevAutoPlayState.value
    if (autoPlayEnabled.value) {
      // 延迟启动轮播，确保视频加载完成
      setTimeout(() => startAutoPlay(), 200)
    }
  }
  
  // 提示框逻辑
  if (isMouseInCard.value) {
    showTipForCurrentFace()
  }
  
  // 翻转动画结束后重置标记（800ms对应CSS翻转动画时长）
  setTimeout(() => {
    isFlipAnimating.value = false
  }, 800)
}

/**
 * 清理视频缓存
 */
const clearVideoCache = () => {
  stopAllVideos() // 停止所有视频播放
  videoElements.value.forEach(video => {
    if (video) {
      video.currentTime = 0
      // 可选：降低视频预加载优先级，减少内存占用（不影响显示）
      video.preload = 'none'
    }
  })
}

/**
 * 恢复视频源（翻转回壁纸页时恢复预加载）
 */
const restoreVideoSources = () => {
  videoElements.value.forEach((video, index) => {
    if (video) {
      video.preload = 'metadata' // 恢复预加载
      // 若视频已暂停，重新播放当前索引视频
      if (index === currentMediaIndex.value) {
        playCurrentVideo()
      }
    }
  })
}

/**
 * 处理翻转点击事件 - 统一入口
 */
const handleFlipClick = () => {
  toggleFlip()
}

/**
 * 处理卡片内非交互区域点击
 * @param {MouseEvent} e 点击事件
 */
const handleCardClick = (e) => {
  // 检查点击的目标是否是卡片本身或无交互的子元素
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

/**
 * 显示当前面的提示框
 */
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
  
  // 1秒后自动隐藏
  tipTimer.value = setTimeout(() => {
    isFrontTipVisible.value = false
    isBackTipVisible.value = false
  }, 1000)
}

/**
 * 处理鼠标进入卡片事件
 */
const handleCardMouseEnter = () => {
  isMouseInCard.value = true
  
  // 只有未显示过提示框时才显示
  if (!hasShownTip.value) {
    showTipForCurrentFace()
  }
}

/**
 * 处理鼠标离开卡片事件
 */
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

// ===================== Logo与标题动画控制 =====================
/**
 * 切换Logo并触发动画
 */
const toggleLogo = () => {
  logoAnimating.value = true
  setTimeout(() => {
    logoAnimating.value = false
  }, 300)
}

/**
 * 启动标题动画
 */
const startTitleAnimation = () => {
  isTitleHovered.value = true
  if (!titleAnimation.value) {
    titleAnimation.value = setInterval(() => {
      titleHue.value = (titleHue.value + 1) % 360
    }, 50)
  }
}

/**
 * 停止标题动画
 */
const stopTitleAnimation = () => {
  isTitleHovered.value = false
  if (titleAnimation.value) {
    clearInterval(titleAnimation.value)
    titleAnimation.value = null
  }
}

/**
 * 切换密码可见性
 */
const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value
}

/**
 * 获取标题字符的样式类
 * @param {number} index 字符索引
 * @returns {Array} 样式类数组
 */
const getCharClass = (index) => {
  const classes = ['title-char']
  if (index >= 3 && index <= 4) classes.push('highlight-char')
  if (isTitleHovered.value) classes.push('hover-animate')
  return classes
}

/**
 * 获取标题字符的动态样式
 * @param {number} index 字符索引
 * @returns {Object} 样式对象
 */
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

// ===================== 登录与密码修改 =====================
/**
 * 处理登录逻辑
 */
const handleLogin = async () => {
  if (!loginName.value || !password.value) return ElMessage.error('请输入账号和密码')
  loading.value = true
  
  try {
    const res = await userLogin({
      loginName: loginName.value,
      password: password.value
    })

    if(!res.success){
      ElMessage.error(res.message)
      loading.value = false
      return
    }

    // 密码过期则显示修改弹窗
    const isPasswordExpired = res.data.passwordExpired || false
    if (isPasswordExpired) {
      showPasswordExpiredDialog.value = true
      loading.value = false
      return
    }

    localStorage.setItem('token', res.data.token)
    // localStorage.setItem('user', JSON.stringify({ 
    //   userId: res.data.userInfo.userId, 
    //   loginName: res.data.userInfo.loginName,
    //   realName: res.data.userInfo.realName, 
    //   nickName: res.data.userInfo.nickName,
    //   email: res.data.userInfo.email
    // }))
    localStorage.setItem('user', JSON.stringify({
      userInfo: {
        userId: String(res.data.userInfo.userId), // 转成字符串，防止大数字精度丢失
        loginName: res.data.userInfo.loginName,
        realName: res.data.userInfo.realName,
        nickName: res.data.userInfo.nickName,
        email: res.data.userInfo.email
      }
    }))
    

    // 记住我逻辑
    if (rememberMe.value) {
      localStorage.setItem('savedLoginName', loginName.value)
    } else {
      localStorage.removeItem('savedLoginName')
    }
    
    // 跳转到仪表盘
    router.push('/dashboard')
    } catch (error) {
      loading.value = false
      ElMessage.error('登录失败，请稍后重试')
      console.error('登录错误:', error)
    }
}

/**
 * 获取密码强度条样式类
 * @param {number} index 强度条索引
 * @returns {string} 样式类名
 */
const getStrengthClass = (index) => {
  if (index <= strengthLevel.value) {
    const colors = ['weak', 'weak', 'medium', 'strong', 'very-strong']
    return colors[strengthLevel.value]
  }
  return ''
}

/**
 * 处理密码修改确认
 */
const handleConfirmPasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    // 表单验证
    await passwordFormRef.value.validate()
    
    // 验证旧密码
    if (passwordForm.oldPassword !== password.value) return ElMessage.error('旧密码不正确')
    // 新密码不能与旧密码相同
    if (passwordForm.newPassword === password.value) return ElMessage.error('新密码不能与旧密码相同')
    
    changingPassword.value = true
    setTimeout(() => {
      // 更新密码并存储修改时间
      password.value = passwordForm.newPassword
      localStorage.setItem(`lastPasswordChange_${loginName.value}`, new Date().toISOString())
      
      // 重置表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      
      showPasswordExpiredDialog.value = false
      changingPassword.value = false
      ElMessage.success('密码修改成功！')
      password.value = ''
      localStorage.setItem(`tempPassword_${loginName.value}`, passwordForm.newPassword)
    }, 1000)
    
  } catch (error) {
    console.error('密码修改验证失败:', error)
  }
}

/**
 * 处理密码修改取消
 */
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

/**
 * 弹窗关闭后重置表单
 */
const handleDialogClosed = () => {
  if (passwordFormRef.value) passwordFormRef.value.resetFields()
}

// ===================== 路由跳转 =====================
const goToRegister = () => router.push('/register')         // 前往注册页
const goToForgetPwd = () => router.push('/resetPassword')   // 前往忘记密码页

/**
 * 检查退出登录状态
 */
const checkLogoutState = () => {
  const isFromLogout = route.query.logout === 'true'
  if (isFromLogout) {
    // 清除URL参数
    router.replace({ query: {} })
  }
}

// ===================== 生命周期钩子 =====================
onMounted(() => {
  
  const savedLoginName = localStorage.getItem('savedLoginName')
  if (savedLoginName) {
    loginName.value = savedLoginName
    rememberMe.value = true // 登录名称在缓存中存在，自动勾选“记住我”
  }
  // 1. 清空所有可能影响的本地存储标记
  localStorage.removeItem(FIRST_LOAD_FLAG_KEY)
  localStorage.removeItem(BACKGROUND_STORAGE_KEY)
  isFirstLoad.value = true
  
  // 检查退出登录、初始化引用数组...
  checkLogoutState()
  wallpaperImageRefs.value = new Array(filteredMedia.value.length).fill(null)
  videoElements.value = new Array(filteredMedia.value.length).fill(null)

  // 处理URL参数和本地存储的用户名
  const urlParams = new URLSearchParams(window.location.search)
  const usernameFromUrl = urlParams.get('loginName')
  const usernameFromStorage = localStorage.getItem('lastRegisteredUsername')
  const passwordFromStorage = localStorage.getItem('lastRegisteredPassword')
  
  if (usernameFromUrl) {
    loginName.value = usernameFromUrl
  } else if (usernameFromStorage) {
    loginName.value = usernameFromStorage
    localStorage.removeItem('lastRegisteredUsername')
    password.value = passwordFromStorage
    localStorage.removeItem('lastRegisteredPassword')

  }
  
  const tempPassword = localStorage.getItem(`tempPassword_${loginName.value}`)
  if (tempPassword) {
    password.value = tempPassword
    localStorage.removeItem(`tempPassword_${loginName.value}`)
  }

  const savedAutoPlay = localStorage.getItem('autoPlayEnabled')
  if (savedAutoPlay !== null) autoPlayEnabled.value = savedAutoPlay === 'true'
  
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
  
  const mediaCount = filteredMedia.value.length
  let validIndex = initialIndex
  if (mediaCount === 0) {
    validIndex = 0
  } else if (initialIndex < 0) {
    validIndex = 0
  } else if (initialIndex >= mediaCount) {
    validIndex = mediaCount - 1
  }
  
  // 延长初始化延迟+新增二次提取逻辑
  setTimeout(async () => {
    filteredMedia.value.forEach((_, idx) => {
      const isImage = getMediaType(filteredMedia.value[idx]) === 'image'
      const el = isImage 
        ? wallpaperImageRefs.value[idx] 
        : videoElements.value[idx]
      
      if (el) {
        el.classList.remove('active')
      }
    })
    
    // 首次切换壁纸
    await switchToMedia(validIndex)
    // 强制更新背景（首次）
    await updateBackgroundGradient(validIndex, true)
    
    // 延迟1秒（确保视频加载完成），重新提取颜色
    setTimeout(async () => {
      await updateBackgroundGradient(validIndex, true)
      if (autoPlayEnabled.value && filteredMedia.value.length > 1) startAutoPlay()
    }, 1000)
    
  }, 500) // 延长到500ms，确保DOM+视频元素完全渲染
})

onUnmounted(() => {
  // 组件卸载时清理所有计时器和动画
  stopTitleAnimation()
  stopAutoPlay()
  stopAllVideos()
  
  if (tipTimer.value) clearTimeout(tipTimer.value)
  if (autoPlayTimer.value) clearInterval(autoPlayTimer.value)
  if (titleAnimation.value) clearInterval(titleAnimation.value)
  
  // 清理canvas引用
  colorExtractCanvas.value = null
  colorExtractCtx.value = null
  // colorCache.value.clear() // 清空颜色缓存
})

// ===================== 监听事件 =====================

// 监听自动播放状态变化 - 自动启动/停止轮播
watch(autoPlayEnabled, (newVal) => {
  newVal ? startAutoPlay() : stopAutoPlay()
})

// 监听路由参数变化 - 处理退出登录场景
watch(() => route.query, (newQuery) => {
  if (newQuery.logout === 'true') {
    checkLogoutState()
  }
})
</script>

<style lang="scss" scoped>
// ===================== 基础布局样式 =====================
.login-container {
  width: 100vw;
  height: 100vh;
  margin: 0;
  padding: 0;
  overflow: hidden;
  // 关键：添加背景过渡动画
  transition: background 1s ease-in-out;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  position: relative;
  cursor: default;
}

// ===================== 翻转卡片容器 =====================
.flip-card-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  // 3D透视效果 - 影响翻转的视觉深度
  perspective: 2000px;
  position: relative;
  z-index: 1;
}

// ===================== 核心翻转卡片样式 =====================
.flip-card {
  width: 85vw;
  max-width: 1000px;
  height: 77vh;
  max-height: 700px;
  position: relative;
  // 启用3D变换 - 必须设置才能实现翻转效果
  transform-style: preserve-3d;
  // 优化翻转动画曲线 - 使动画更流畅自然
  // cubic-bezier曲线调整：前半段加速更平缓，后半段减速更自然
  transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  // 柔和阴影 - 增强立体感
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.1);
  border-radius: 20px;
  // 翻转原点设置为中心 - 保证对称翻转
  transform-origin: center center;
  
  // 翻转状态 - Y轴旋转180度
  &.flipped {
    transform: rotateY(180deg);
  }
  
  // ===================== 卡片正反面通用样式 =====================
  .card-face {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    // 隐藏背面 - 翻转时只显示当前面
    backface-visibility: hidden;
    border-radius: 20px;
    overflow: hidden;
    // 半透明白色背景 + 模糊效果 - 高级玻璃拟态
    background: rgba(255, 255, 255, 0.98);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    cursor: pointer;
  }
  
  // ===================== 卡片正面（壁纸展示面） =====================
  .front-face {
    z-index: 2;
    transform: rotateY(0deg);
    
    .dynamic-bg {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(248, 250, 252, 0.6);
      z-index: 1;
    }
    
    .wallpaper-content {
      position: relative;
      width: 100%;
      height: 100%;
      z-index: 2;
      cursor: pointer;
      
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
          // 壁纸切换淡入淡出动画
          transition: opacity 1s ease-in-out;
          
          &.active {
            opacity: 1;
          }
        }
      }
      
      // 系统图标样式
      .system-icon {
        position: absolute;
        top: 25px;
        left: 25px;
        width: 70px;
        height: 70px;
        border-radius: 50%;
        background: rgba(160 174 192 / 25%);
        padding: 10px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
        z-index: 10;
        cursor: pointer;
        // 悬停缩放动画
        transition: all 0.3s ease;
        
        &:hover {
          transform: scale(1.05);
          box-shadow: 0 12px 25px rgba(0, 0, 0, 0.08);
        }
      }
      
      // 翻转提示样式
      .flip-tip {
        position: absolute;
        bottom: 25px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        background: rgba(255, 255, 255, 0.95);
        padding: 10px 20px;
        border-radius: 30px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
        opacity: 0;
        visibility: hidden;
        // 提示框显示/隐藏动画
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
  
  // ===================== 卡片背面（登录面） =====================
  .back-face {
    z-index: 1;
    // 默认旋转180度 - 初始状态隐藏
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
      cursor: pointer;
      
      .login-header {
        text-align: center;
        margin-bottom: 40px;
        
        // Logo样式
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
          box-shadow: 0 10px 25px rgba(66, 153, 225, 0.1);
          transition: all 0.3s ease;
          
          &.animate {
            animation: logo-spin 0.6s ease-out;
          }
          
          &:hover {
            transform: scale(1.08);
            box-shadow: 0 15px 30px rgba(66, 153, 225, 0.15);
          }
          
          .logo-icon {
            color: white;
            font-size: 32px;
            font-weight: bold;
          }
        }
        
        // 系统标题容器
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
      
      // 登录表单样式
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
            // 输入框焦点动画
            transition: all 0.3s ease;
            box-sizing: border-box;
            background: rgba(255, 255, 255, 0.9);
            
            &:focus {
              outline: none;
              border-color: #4299e1;
              box-shadow: 0 0 0 3px rgba(66, 153, 225, 0.08);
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
        
        // 登录按钮样式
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
          
          // 按钮呼吸动画
          &.pulse {
            animation: pulse 2s infinite;
          }
          
          &:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(66, 153, 225, 0.15);
          }
          
          // 加载中旋转动画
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
      
      // 翻转提示样式
      .flip-tip {
        position: absolute;
        bottom: 25px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        background: rgba(255, 255, 255, 0.95);
        padding: 10px 20px;
        border-radius: 30px;
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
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

// ===================== 密码过期弹窗样式 =====================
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