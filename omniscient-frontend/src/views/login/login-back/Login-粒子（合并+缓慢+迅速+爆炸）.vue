<template>
  <div class="login-container">
    <!-- 左侧粒子背景区域 -->
    <div class="login-background">
      <canvas 
        id="particle-canvas"
        @mousemove="handleMouseMove"
        @mouseleave="handleMouseLeave"
      ></canvas>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, reactive } from 'vue'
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
const mousePos = ref({ x: -100, y: -100 })
const isMouseInCanvas = ref(false)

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
  
  // 调整分数为0-4级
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
         strengthLevel.value >= 2 // 至少中等强度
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
  
  // 密码复杂度：大写、小写、数字、符号（任意三种）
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

// 模拟检查密码是否过期
const checkPasswordExpired = () => {
  const lastPasswordChange = localStorage.getItem(`lastPasswordChange_${username.value}`)
  
  if (lastPasswordChange) {
    const lastChangeDate = new Date(lastPasswordChange)
    const now = new Date()
    const daysSinceLastChange = Math.floor((now - lastChangeDate) / (1000 * 60 * 60 * 24))
    
    // 假设密码30天后过期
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
  // 清空表单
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

const handleMouseMove = (event) => {
  const canvas = document.getElementById('particle-canvas')
  if (!canvas) return
  
  const rect = canvas.getBoundingClientRect()
  mousePos.value = {
    x: event.clientX - rect.left,
    y: event.clientY - rect.top
  }
  isMouseInCanvas.value = true
}

const handleMouseLeave = () => {
  isMouseInCanvas.value = false
  mousePos.value = { x: -100, y: -100 }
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

// 粒子系统核心实现
const initParticleEffect = () => {
  const canvas = document.getElementById('particle-canvas')
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  
  // 设置canvas尺寸
  const resizeCanvas = () => {
    const rect = canvas.getBoundingClientRect()
    canvas.width = rect.width
    canvas.height = rect.height
  }
  resizeCanvas()
  window.addEventListener('resize', resizeCanvas)
  
  // ========== 颜色配置（可快速修改） ==========
  const COLOR_CONFIG = {
    red: 'rgba(220, 20, 60, {o})',       // 玫红色
    green: 'rgba(0, 255, 127, {o})',     // 亮绿色
    blue: 'rgba(135, 206, 235, {o})',    // 天蓝色
    yellow: 'rgba(255, 255, 0, {o})',    // 明黄色
    orange: 'rgba(255, 165, 0, {o})',    // 明亮橙色
    white: 'rgba(255, 255, 255, {o})'    // 白色
  }
  
  // ========== 粒子基础配置 ==========
  const BASE_SIZE = 4; // 白色粒子基础大小（其他无特殊要求的默认此大小）
  const TOTAL_PARTICLES = 100; // 总粒子数
  // 粒子数量比例：红:绿:蓝:黄:橙:白 = 1:2:1:1:2:3 (总和10)
  const PARTICLE_RATIO = {
    red: 0.05,
    green: 0.2,
    blue: 0.1,
    yellow: 0.05,
    orange: 0.3,
    white: 0.3
  }
  
  // ========== 粒子类型配置 ==========
  const PARTICLE_TYPES = {
    red: { // 玫红色：膨胀3倍爆炸
      baseSize: BASE_SIZE,
      speed: 0.5,
      color: COLOR_CONFIG.red,
      expandSpeed: 0.3,
      explodeScale: 3, // 膨胀3倍
      explodeThreshold: 0.95
    },
    green: { // 亮绿色：碰撞吸引，合成3次后变暗消失
      baseSize: BASE_SIZE,
      speed: 0.3,
      color: COLOR_CONFIG.green,
      mergeDistance: 20,
      attractForce: 0.02, // 吸引力度
      maxMergeCount: 3, // 最大合成次数
      fadeSpeed: 0.01 // 变暗消失速度
    },
    blue: { // 天蓝色：2倍速度，圆形+渐变拖尾
      baseSize: BASE_SIZE,
      speed: 1.6, // 2倍基础速度（BASE_SPEED=0.8）
      color: COLOR_CONFIG.blue,
      tailLength: 20,
      tailFade: 0.1,
      speedAdjust: 1.0 // 速度调节系数（1=默认2倍，可调整）
    },
    yellow: { // 明黄色：3倍大小，慢速
      baseSize: BASE_SIZE * 3, // 3倍白色粒子大小
      speed: 0.2, // 慢速
      color: COLOR_CONFIG.orange
    },
    orange: { // 明亮橙色：发射光圈
      baseSize: BASE_SIZE,
      speed: 0.4,
      color: COLOR_CONFIG.yellow,
      ringRadius: 30,
      ringWidth: 2,
      ringSpeed: 1,
      ringFade: 0.02
    },
    white: { // 白色：慢速闪烁+鼠标跟随
      baseSize: BASE_SIZE,
      speed: 0.8,
      color: COLOR_CONFIG.white,
      flashSpeed: 0.02, // 闪烁速度变慢（原0.05）
      mouseAttractRadius: 100,
      mouseAttractSpeed: 0.1
    }
  }
  
  // 粒子池
  let particles = []
  // 特效对象池
  let effects = []
  
  // 根据比例创建粒子
  const createParticleByRatio = () => {
    const rand = Math.random()
    let cumulative = 0
    
    for (const [type, ratio] of Object.entries(PARTICLE_RATIO)) {
      cumulative += ratio
      if (rand <= cumulative) {
        return createParticle(type)
      }
    }
    return createParticle('white') // 默认白色
  }
  
  // 生成粒子
  const createParticle = (type) => {
    const config = PARTICLE_TYPES[type]
    const x = Math.random() * canvas.width
    const y = Math.random() * canvas.height
    const angle = Math.random() * Math.PI * 2
    // 蓝色粒子速度=基础速度*2*调节系数
    const speed = type === 'blue' 
      ? config.speed * config.speedAdjust 
      : config.speed * (0.8 + Math.random() * 0.4)
    
    const particle = {
      type: type,
      x: x,
      y: y,
      vx: Math.cos(angle) * speed,
      vy: Math.sin(angle) * speed,
      size: config.baseSize,
      targetSize: config.baseSize,
      opacity: 1,
      config: config,
      // 类型专属属性
      expandProgress: 0, // 红色膨胀进度
      flashOpacity: 1, // 白色闪烁
      tail: [], // 蓝色拖尾
      ringProgress: 0, // 橙色光圈
      ringOpacity: 1,
      isExploded: false,
      isEmittingRing: false,
      mergeCount: 0, // 绿色合成次数
      isMerging: false, // 绿色是否正在合成
      mergeTarget: null,
      isFading: false // 绿色是否正在消失
    }
    
    return particle
  }
  
  // 初始化粒子（按比例）
  const initParticles = () => {
    particles = []
    for (let i = 0; i < TOTAL_PARTICLES; i++) {
      particles.push(createParticleByRatio())
    }
  }
  
  // 绿色粒子碰撞吸引+合成
  const checkGreenCollision = () => {
    const greenParticles = particles.filter(p => 
      p.type === 'green' && !p.isMerging && !p.isFading && p.mergeCount < PARTICLE_TYPES.green.maxMergeCount
    )
    
    for (let i = 0; i < greenParticles.length; i++) {
      const p1 = greenParticles[i]
      let closestTarget = null
      let minDistance = Infinity
      
      // 寻找最近的可合成绿色粒子
      for (let j = 0; j < greenParticles.length; j++) {
        if (i === j) continue
        const p2 = greenParticles[j]
        
        const dx = p2.x - p1.x
        const dy = p2.y - p1.y
        const distance = Math.sqrt(dx * dx + dy * dy)
        
        // 碰撞检测+吸引
        if (distance < p1.config.mergeDistance) {
          // 相互吸引
          const ax = (dx / distance) * p1.config.attractForce
          const ay = (dy / distance) * p1.config.attractForce
          p1.vx += ax
          p1.vy += ay
          p2.vx -= ax
          p2.vy -= ay
          
          if (distance < 10) { // 距离足够近时合成
            // 合成新粒子
            const mergedSize = p1.size + p2.size
            const mergedX = (p1.x * p1.size + p2.x * p2.size) / mergedSize
            const mergedY = (p1.y * p1.size + p2.y * p2.size) / mergedSize
            
            // 创建新粒子
            const mergedParticle = createParticle('green')
            mergedParticle.x = mergedX
            mergedParticle.y = mergedY
            mergedParticle.size = mergedSize
            mergedParticle.vx = (p1.vx * p1.size + p2.vx * p2.size) / mergedSize
            mergedParticle.vy = (p1.vy * p1.size + p2.vy * p2.size) / mergedSize
            mergedParticle.mergeCount = Math.max(p1.mergeCount, p2.mergeCount) + 1
            
            // 超过3次合成则标记为消失
            if (mergedParticle.mergeCount >= PARTICLE_TYPES.green.maxMergeCount) {
              mergedParticle.isFading = true
            }
            
            // 移除原粒子，添加新粒子
            particles = particles.filter(p => p !== p1 && p !== p2)
            particles.push(mergedParticle)
            
            return
          }
        }
      }
    }
  }
  
  // 绘制粒子
  const drawParticle = (particle) => {
    ctx.save()
    
    switch (particle.type) {
      case 'red':
        // 玫红色粒子：膨胀3倍爆炸
        const currentSize = particle.size * (1 + particle.expandProgress * (particle.config.explodeScale - 1))
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, currentSize, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', particle.opacity.toString())
        ctx.fill()
        
        // 爆炸效果
        if (particle.isExploded) {
          for (let i = 0; i < 8; i++) {
            const angle = (i / 8) * Math.PI * 2
            const distance = particle.expandProgress * 10
            ctx.beginPath()
            ctx.arc(
              particle.x + Math.cos(angle) * distance,
              particle.y + Math.sin(angle) * distance,
              2,
              0,
              Math.PI * 2
            )
            ctx.fillStyle = particle.config.color.replace('{o}', (particle.opacity * 0.5).toString())
            ctx.fill()
          }
        }
        break
        
      case 'green':
        // 亮绿色粒子：合成后变暗
        let greenOpacity = particle.opacity
        if (particle.isFading) {
          greenOpacity *= 0.5 // 变暗
        }
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', greenOpacity.toString())
        ctx.fill()
        break
        
      case 'blue':
        // 天蓝色粒子：圆形+渐变变细拖尾
        // 绘制粒子主体
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', particle.opacity.toString())
        ctx.fill()
        
        // 绘制渐变拖尾（逐渐变细变小的长条）
        const angle = Math.atan2(particle.vy, particle.vx)
        ctx.beginPath()
        ctx.moveTo(particle.x, particle.y)
        
        // 拖尾路径：从粒子中心向后延伸，宽度逐渐减小
        const tailPoints = []
        for (let i = 1; i <= 10; i++) {
          const segmentLength = (particle.config.tailLength / 10) * i
          const segmentX = particle.x - Math.cos(angle) * segmentLength
          const segmentY = particle.y - Math.sin(angle) * segmentLength
          const segmentWidth = particle.size * (1 - i * particle.config.tailFade)
          tailPoints.push({ x: segmentX, y: segmentY, width: segmentWidth })
        }
        
        // 绘制拖尾线条（逐渐变细）
        for (let i = 0; i < tailPoints.length - 1; i++) {
          const p1 = tailPoints[i]
          const p2 = tailPoints[i + 1]
          const tailOpacity = particle.opacity * (1 - i * 0.1)
          
          ctx.beginPath()
          ctx.moveTo(p1.x, p1.y)
          ctx.lineTo(p2.x, p2.y)
          ctx.lineWidth = p1.width
          ctx.strokeStyle = particle.config.color.replace('{o}', tailOpacity.toString())
          ctx.lineCap = 'round'
          ctx.stroke()
        }
        break
        
      case 'yellow':
        // 明黄色粒子：3倍大小
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', particle.opacity.toString())
        ctx.fill()
        break
        
      case 'orange':
        // 明亮橙色粒子：主体
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', particle.opacity.toString())
        ctx.fill()
        
        // 发射光圈
        if (particle.isEmittingRing) {
          ctx.beginPath()
          ctx.arc(
            particle.x,
            particle.y,
            particle.ringProgress * particle.config.ringRadius,
            0,
            Math.PI * 2
          )
          ctx.lineWidth = particle.config.ringWidth
          ctx.strokeStyle = particle.config.color.replace('{o}', particle.ringOpacity.toString())
          ctx.stroke()
        }
        break
        
      case 'white':
        // 白色粒子：慢速闪烁
        ctx.beginPath()
        ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
        ctx.fillStyle = particle.config.color.replace('{o}', particle.flashOpacity.toString())
        ctx.fill()
        break
    }
    
    ctx.restore()
  }
  
  // 更新粒子
  const updateParticle = (particle, deltaTime) => {
    // 基础移动
    particle.x += particle.vx * deltaTime
    particle.y += particle.vy * deltaTime
    
    // 边界循环
    if (particle.x < 0) particle.x = canvas.width
    if (particle.x > canvas.width) particle.x = 0
    if (particle.y < 0) particle.y = canvas.height
    if (particle.y > canvas.height) particle.y = 0
    
    // 类型专属更新
    switch (particle.type) {
      case 'red':
        // 玫红色：膨胀3倍后爆炸
        particle.expandProgress += 0.015
        if (particle.expandProgress >= particle.config.explodeThreshold) {
          particle.isExploded = true
          particle.opacity -= 0.03
          if (particle.opacity <= 0) {
            // 移除并重生
            const index = particles.indexOf(particle)
            if (index > -1) {
              particles.splice(index, 1)
              particles.push(createParticle('red'))
            }
          }
        }
        break
        
      case 'green':
        // 亮绿色：合成3次后变暗消失
        if (particle.isFading) {
          particle.opacity -= particle.config.fadeSpeed
          if (particle.opacity <= 0) {
            // 移除并重生
            const index = particles.indexOf(particle)
            if (index > -1) {
              particles.splice(index, 1)
              particles.push(createParticle('green'))
            }
          }
        }
        break
        
      case 'blue':
        // 天蓝色：2倍速度（可调节）
        // 速度限制
        const maxSpeed = particle.config.speed * particle.config.speedAdjust * 1.2
        const currentSpeed = Math.sqrt(particle.vx * particle.vx + particle.vy * particle.vy)
        if (currentSpeed > maxSpeed) {
          particle.vx = (particle.vx / currentSpeed) * maxSpeed
          particle.vy = (particle.vy / currentSpeed) * maxSpeed
        }
        break
        
      case 'yellow':
        // 明黄色：慢速移动，无特殊更新
        break
        
      case 'orange':
        // 明亮橙色：发射光圈
        if (!particle.isEmittingRing && Math.random() < 0.005) {
          particle.isEmittingRing = true
        }
        
        if (particle.isEmittingRing) {
          particle.ringProgress += particle.config.ringSpeed * 0.01
          particle.ringOpacity -= particle.config.ringFade
          particle.opacity -= 0.01
          
          if (particle.opacity <= 0) {
            // 移除并重生
            const index = particles.indexOf(particle)
            if (index > -1) {
              particles.splice(index, 1)
              particles.push(createParticle('orange'))
            }
          }
        }
        break
        
      case 'white':
        // 白色：慢速闪烁
        particle.flashOpacity = Math.sin(Date.now() * particle.config.flashSpeed) * 0.5 + 0.5
        
        // 鼠标跟随
        if (isMouseInCanvas.value) {
          const dx = mousePos.value.x - particle.x
          const dy = mousePos.value.y - particle.y
          const distance = Math.sqrt(dx * dx + dy * dy)
          
          if (distance < particle.config.mouseAttractRadius) {
            particle.vx += (dx / distance) * particle.config.mouseAttractSpeed
            particle.vy += (dy / distance) * particle.config.mouseAttractSpeed
            
            // 速度限制
            const speed = Math.sqrt(particle.vx * particle.vx + particle.vy * particle.vy)
            if (speed > particle.config.speed * 2) {
              particle.vx = (particle.vx / speed) * particle.config.speed * 2
              particle.vy = (particle.vy / speed) * particle.config.speed * 2
            }
          }
        }
        break
    }
  }
  
  // 动画循环
  let lastTime = Date.now()
  const animate = () => {
    const now = Date.now()
    const deltaTime = (now - lastTime) / 16 // 标准化时间增量
    lastTime = now
    
    // 清空画布
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    
    // 更新并绘制所有粒子
    particles.forEach(particle => {
      updateParticle(particle, deltaTime)
      drawParticle(particle)
    })
    
    // 检测绿色粒子碰撞（降低频率提升性能）
    if (Math.random() < 0.15) {
      checkGreenCollision()
    }
    
    // 补充缺失的粒子（按比例）
    if (particles.length < TOTAL_PARTICLES) {
      const missing = TOTAL_PARTICLES - particles.length
      for (let i = 0; i < missing; i++) {
        particles.push(createParticleByRatio())
      }
    }
    
    requestAnimationFrame(animate)
  }
  
  // 初始化并启动动画
  initParticles()
  animate()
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
  
  // 初始化粒子特效
  setTimeout(() => {
    initParticleEffect()
  }, 100)
})

onUnmounted(() => {
  stopTitleAnimation()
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
}

.login-background {
  width: 65vw;
  height: 100vh;
  display: flex;
  align-items: flex-start;
  justify-content: flex-start;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;

  .background-image {
    width: 10%;
    height: auto;
    max-height: 80%;
    object-fit: contain;
    z-index: 2;
    position: relative;
  }

  #particle-canvas {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 1;
    cursor: pointer;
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
</style>