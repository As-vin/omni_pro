<template>
  <div class="login-container">
      <img src="/login/HPG_CX.png" alt="系统图标" class="background-image">
    <!-- 左侧动态背景区域 -->
    <div class="login-background">
      <!-- 几何图形背景 -->
      <div class="geometric-background">
        <div class="geometric-shape shape-1"></div>
        <div class="geometric-shape shape-2"></div>
        <div class="geometric-shape shape-3"></div>
        <div class="geometric-shape shape-4"></div>
        <div class="geometric-shape shape-5"></div>
        <div class="geometric-shape shape-6"></div>
        
        <!-- 流动线条 -->
        <div class="flow-line line-1"></div>
        <div class="flow-line line-2"></div>
        <div class="flow-line line-3"></div>
        
        <!-- 光晕效果 -->
        <div class="light-spot spot-1"></div>
        <div class="light-spot spot-2"></div>
        <div class="light-spot spot-3"></div>
      </div>
      <!-- 系统图标 -->
      <div class="system-icon-container">
        <div class="system-icon" @click="toggleIcon">
          <svg class="icon-svg" viewBox="0 0 100 100" :class="{ 'animate': iconAnimating }">
            <!-- 外层圆环 -->
            <circle 
              cx="50" 
              cy="50" 
              r="40" 
              fill="none" 
              stroke="rgba(255,255,255,0.3)" 
              stroke-width="2"
              stroke-dasharray="5,2"
            />
            <!-- 内层图标 -->
            <path 
              v-if="iconType === 0"
              d="M30,50 L50,30 L70,50 L50,70 Z"
              fill="rgba(255,255,255,0.8)"
            />
            <path 
              v-else-if="iconType === 1"
              d="M35,35 L65,35 L65,65 L35,65 Z M40,40 L40,60 L60,60 L60,40 Z"
              fill="rgba(255,255,255,0.8)"
            />
            <path 
              v-else
              d="M50,30 A20,20 0 1,1 50,70 A20,20 0 1,1 50,30 M50,40 A10,10 0 1,0 50,60 A10,10 0 1,0 50,40"
              fill="rgba(255,255,255,0.8)"
            />
            <!-- 动态点 -->
            <circle 
              v-for="n in 6" 
              :key="n"
              :cx="50 + 30 * Math.cos(2 * Math.PI * n / 6)"
              :cy="50 + 30 * Math.sin(2 * Math.PI * n / 6)"
              r="2"
              fill="rgba(255,255,255,0.6)"
            >
              <animate
                attributeName="r"
                values="2;4;2"
                dur="2s"
                :begin="n * 0.3 + 's'"
                repeatCount="indefinite"
              />
            </circle>
          </svg>
        </div>
      </div>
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
const iconType = ref(0)
const iconAnimating = ref(false)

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

const toggleIcon = () => {
  iconAnimating.value = true
  setTimeout(() => {
    iconType.value = (iconType.value + 1) % 3
    iconAnimating.value = false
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

  .background-image {
    width: 10%;
    height: auto;
    max-height: 20%;
    object-fit: contain;
    z-index: 2;
    position: relative;
  }
}

.login-background {
  width: 65vw;
  height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;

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
    // 原有动画保留并增强
    animation: 
      bgMove 20s linear infinite,
      bgPulse 8s ease-in-out infinite alternate,
      gridShift 15s linear infinite;
    
    // 新增：光晕呼吸效果（叠加在背景上）
    &::before {
      content: '';
      position: absolute;
      top: 50%;
      left: 50%;
      width: 60%;
      height: 60%;
      transform: translate(-50%, -50%);
      border-radius: 50%;
      background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
      animation: haloPulse 12s ease-in-out infinite alternate;
      pointer-events: none;
    }

    // 新增：漂浮几何元素容器
    .floating-shapes {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      pointer-events: none;
      
      .shape {
        position: absolute;
        background: rgba(255, 255, 255, 0.1);
        backdrop-filter: blur(5px);
        border: 1px solid rgba(255, 255, 255, 0.2);
        border-radius: 4px;
        opacity: 0.7;
        animation-timing-function: ease-in-out;
        animation-iteration-count: infinite;
        
        // 圆形
        &.circle {
          border-radius: 50%;
          width: 80px;
          height: 80px;
          top: 20%;
          left: 20%;
          animation: floatCircle 18s infinite alternate;
        }
        
        // 正方形
        &.square {
          width: 60px;
          height: 60px;
          top: 60%;
          right: 20%;
          animation: floatSquare 22s infinite alternate;
        }
        
        // 三角形（通过clip-path实现）
        &.triangle {
          width: 0;
          height: 0;
          background: transparent;
          border-left: 40px solid transparent;
          border-right: 40px solid transparent;
          border-bottom: 70px solid rgba(255, 255, 255, 0.1);
          top: 40%;
          right: 40%;
          animation: floatTriangle 20s infinite alternate;
          border-bottom-color: rgba(255, 255, 255, 0.1);
          border-bottom-width: 70px;
        }
        
        // 小尺寸形状
        &.small {
          transform: scale(0.6);
          opacity: 0.5;
          
          &.circle {
            top: 70%;
            left: 40%;
            animation: floatSmallCircle 16s infinite alternate;
          }
          
          &.square {
            top: 30%;
            right: 50%;
            animation: floatSmallSquare 19s infinite alternate;
          }
        }
      }
    }

    // 新增：网格粒子点（增强网格质感）
    .grid-dots {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
      background-size: 40px 40px;
      animation: dotPulse 10s ease-in-out infinite alternate;
      pointer-events: none;
    }
  }
  
  .geometric-background {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 1;
  }
  
  .geometric-shape {
    position: absolute;
    border-radius: 50%;
    background: linear-gradient(45deg, rgba(74, 108, 183, 0.1), rgba(123, 67, 151, 0.1));
    animation-duration: 20s;
    animation-timing-function: ease-in-out;
    animation-iteration-count: infinite;
    animation-direction: alternate;
    
    &.shape-1 {
      width: 200px;
      height: 200px;
      top: 10%;
      left: 10%;
      animation-name: float1;
      background: linear-gradient(45deg, rgba(74, 108, 183, 0.15), rgba(123, 67, 151, 0.15));
    }
    
    &.shape-2 {
      width: 150px;
      height: 150px;
      top: 60%;
      right: 15%;
      animation-name: float2;
      background: linear-gradient(135deg, rgba(74, 108, 183, 0.12), rgba(123, 67, 151, 0.12));
    }
    
    &.shape-3 {
      width: 120px;
      height: 120px;
      bottom: 20%;
      left: 20%;
      animation-name: float3;
      background: linear-gradient(225deg, rgba(74, 108, 183, 0.1), rgba(123, 67, 151, 0.1));
    }
    
    &.shape-4 {
      width: 180px;
      height: 180px;
      top: 20%;
      right: 20%;
      animation-name: float4;
      background: linear-gradient(315deg, rgba(74, 108, 183, 0.08), rgba(123, 67, 151, 0.08));
    }
    
    &.shape-5 {
      width: 100px;
      height: 100px;
      bottom: 10%;
      right: 30%;
      animation-name: float5;
      background: linear-gradient(45deg, rgba(74, 108, 183, 0.06), rgba(123, 67, 151, 0.06));
    }
    
    &.shape-6 {
      width: 250px;
      height: 250px;
      top: 40%;
      left: 5%;
      animation-name: float6;
      background: linear-gradient(135deg, rgba(74, 108, 183, 0.05), rgba(123, 67, 151, 0.05));
    }
  }
  
  .flow-line {
    position: absolute;
    background: linear-gradient(90deg, transparent, rgba(74, 108, 183, 0.3), transparent);
    animation-duration: 3s;
    animation-timing-function: linear;
    animation-iteration-count: infinite;
    
    &.line-1 {
      width: 300px;
      height: 1px;
      top: 30%;
      left: -300px;
      animation-name: flowRight;
      animation-delay: 0s;
    }
    
    &.line-2 {
      width: 400px;
      height: 2px;
      top: 50%;
      left: -400px;
      animation-name: flowRight;
      animation-delay: 1s;
    }
    
    &.line-3 {
      width: 250px;
      height: 1px;
      top: 70%;
      left: -250px;
      animation-name: flowRight;
      animation-delay: 0.5s;
    }
  }
  
  .light-spot {
    position: absolute;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    animation-duration: 4s;
    animation-timing-function: ease-in-out;
    animation-iteration-count: infinite;
    
    &.spot-1 {
      width: 300px;
      height: 300px;
      top: 20%;
      left: 20%;
      animation-name: glow1;
    }
    
    &.spot-2 {
      width: 200px;
      height: 200px;
      top: 60%;
      right: 25%;
      animation-name: glow2;
      animation-delay: 1s;
    }
    
    &.spot-3 {
      width: 150px;
      height: 150px;
      bottom: 15%;
      left: 40%;
      animation-name: glow3;
      animation-delay: 2s;
    }
  }
  
  .system-icon-container {
    position: relative;
    z-index: 2;
    cursor: pointer;
    transition: transform 0.3s ease;
    
    &:hover {
      transform: scale(1.1);
    }
  }
  
  .system-icon {
    width: 200px;
    height: 200px;
    
    .icon-svg {
      width: 100%;
      height: 100%;
      filter: drop-shadow(0 4px 20px rgba(74, 108, 183, 0.3));
      
      &.animate {
        animation: iconSpin 0.6s ease-out;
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
  z-index: 2;
  box-shadow: -5px 0 20px rgba(0, 0, 0, 0.3);
}

.login-card {
  width: 65%;
  max-width: 440px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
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

// 动画定义
@keyframes float1 {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(30px, 20px) rotate(180deg); }
}

@keyframes float2 {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(-20px, 30px) rotate(90deg); }
}

@keyframes float3 {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(40px, -20px) rotate(270deg); }
}

@keyframes float4 {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(-30px, -20px) rotate(45deg); }
}

@keyframes float5 {
  0% { transform: translate(0, 0) scale(1); }
  100% { transform: translate(20px, 10px) scale(1.2); }
}

@keyframes float6 {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(20px, 40px) rotate(120deg); }
}

@keyframes flowRight {
  0% { transform: translateX(0); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateX(calc(100vw + 300px)); opacity: 0; }
}

@keyframes glow1 {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.1); }
}

@keyframes glow2 {
  0%, 100% { opacity: 0.2; transform: scale(1); }
  50% { opacity: 0.4; transform: scale(1.05); }
}

@keyframes glow3 {
  0%, 100% { opacity: 0.1; transform: scale(1); }
  50% { opacity: 0.3; transform: scale(1.08); }
}

@keyframes iconSpin {
  0% { transform: scale(1) rotate(0deg); }
  50% { transform: scale(1.2) rotate(180deg); }
  100% { transform: scale(1) rotate(360deg); }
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
  to { transform: rotate(360deg); }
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
</style>