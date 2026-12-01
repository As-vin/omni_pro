<template>
  <div class="login-container">
    <!-- 左侧动态背景区域 (70%) -->
    <div class="login-background">
      <canvas 
        id="particle-canvas"
        @mousemove="handleMouseMove"
        @mouseleave="handleMouseLeave"
      ></canvas>
      <img src="/login/HPG_CX.png" alt="系统图标" class="background-image">
    </div>
    
    <!-- 右侧登录区域 (30%) -->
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
              {{ showPassword ? '☺' : '☹' }}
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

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
const mousePos = ref({ x: -100, y: -100 }) // 初始在画布外
const isMouseInCanvas = ref(false)

// 计算属性
const systemNameChars = computed(() => '全方位自研智慧系统'.split(''))
const currentYear = computed(() => new Date().getFullYear())
const companyName = '这里有只猫🐱'
const systemVersion = 'V1.0.3'

// 方法
const handleLogin = () => {
  if (!username.value || !password.value) {
    ElMessage.error('请输入账号和密码')
    return
  }
  
  if (username.value === 'admin' && password.value === 'admin123') {
    loading.value = true
    
    setTimeout(() => {
      loading.value = false
      localStorage.setItem('token', 'mock-token')
      localStorage.setItem('user', JSON.stringify({
        name: '系统管理员',
        role: 'admin'
      }))
      router.push('/dashboard')
    }, 800)
  } else {
    ElMessage.error('账号或密码错误')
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
  // 将鼠标位置移到画布外，避免继续吸引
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

// 粒子效果初始化
const initParticleEffect = () => {
  const canvas = document.getElementById('particle-canvas')
  const ctx = canvas.getContext('2d')
  
  // 设置canvas尺寸
  const resizeCanvas = () => {
    canvas.width = canvas.offsetWidth
    canvas.height = canvas.offsetHeight
  }
  
  resizeCanvas()
  window.addEventListener('resize', resizeCanvas)
  
  // 粒子配置
  const particles = []
  const particleCount = 100
  
  // 线条配置
  const lines = []
  const lineCount = 15 // 可调整线条数量
  const minLineLength = 20 // 最小线条长度
  const maxLineLength = 48 // 最大线条长度
  
  // 磁力连接参数
  const CONNECTION_DISTANCE = 80 // 连接距离
  const MOUSE_ATTRACTION_DISTANCE = 120 // 鼠标吸引距离
  const MOUSE_ATTRACTION_STRENGTH = 0.5 // 鼠标吸引强度

  // 在 initParticleEffect 函数的开头添加颜色配置
  const COLOR_CONFIG = {
    lineConnections: 'rgba(100, 200, 255, 0.4)',    // 线条间连接线的颜色
    linePoints: 'rgba(100, 200, 255, 0.6)',         // 线条间连接点的颜色
    mouseConnections: 'rgba(100, 255, 200, 0.8)',   // 鼠标连接线的颜色
    mousePoints: 'rgba(100, 255, 200, 0.8)',        // 鼠标连接点的颜色
    mouseCursor: 'rgba(100, 255, 200, 0.6)'         // 鼠标光标的颜色
  }
  
  // 存储线条连接状态
  const connections = new Map() // 键: 线条索引, 值: 连接的线条索引和端点信息
  
  // 创建粒子
  for (let i = 0; i < particleCount; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      radius: Math.random() * 3 + 1,
      speedX: (Math.random() - 0.5) * 0.5,
      speedY: (Math.random() - 0.5) * 0.5,
      color: `rgba(255, 255, 255, ${Math.random() * 0.5 + 0.2})`
    })
  }
  
  // 创建线条
  for (let i = 0; i < lineCount; i++) {
    const length = Math.random() * (maxLineLength - minLineLength) + minLineLength
    const angle = Math.random() * Math.PI * 2
    const x1 = Math.random() * canvas.width
    const y1 = Math.random() * canvas.height
    const x2 = x1 + Math.cos(angle) * length
    const y2 = y1 + Math.sin(angle) * length
    
    lines.push({
      x1, y1, x2, y2,
      speedX1: (Math.random() - 0.5) * 0.3,
      speedY1: (Math.random() - 0.5) * 0.3,
      speedX2: (Math.random() - 0.5) * 0.3,
      speedY2: (Math.random() - 0.5) * 0.3,
      color: `rgba(255, 255, 255, ${Math.random() * 0.3 + 0.1})`,
      width: Math.random() * 1.5 + 0.5,
      connectedTo: null, // 记录连接的线条索引和端点
      mouseAttracted: false // 是否被鼠标吸引
    })
  }
  
  // 计算两点距离
  const distance = (x1, y1, x2, y2) => {
    const dx = x2 - x1
    const dy = y2 - y1
    return Math.sqrt(dx * dx + dy * dy)
  }
  
  // 检查并处理线条连接
  const updateLineConnections = () => {
    // 先断开所有连接
    lines.forEach(line => {
      line.connectedTo = null
      line.mouseAttracted = false
    })
    
    // 处理鼠标吸引
    if (isMouseInCanvas.value) {
      lines.forEach(line => {
        // 计算线条端点与鼠标的距离
        const dist1 = distance(line.x1, line.y1, mousePos.value.x, mousePos.value.y)
        const dist2 = distance(line.x2, line.y2, mousePos.value.x, mousePos.value.y)
        
        if (dist1 < MOUSE_ATTRACTION_DISTANCE || dist2 < MOUSE_ATTRACTION_DISTANCE) {
          line.mouseAttracted = true
          // 被鼠标吸引的线条不与其他线条连接
          return
        }
      })
    }
    
    // 处理线条间的磁力连接
    for (let i = 0; i < lines.length; i++) {
      if (lines[i].mouseAttracted) continue
      
      let closestLine = null
      let closestDistance = CONNECTION_DISTANCE
      let closestPoint = null
      let closestLinePoint = null
      
      for (let j = 0; j < lines.length; j++) {
        if (i === j || lines[j].mouseAttracted) continue
        
        // 检查线条i的端点与线条j的端点的距离
        const distances = [
          {
            dist: distance(lines[i].x1, lines[i].y1, lines[j].x1, lines[j].y1),
            point1: 'p1',
            point2: 'p1',
            targetIndex: j
          },
          {
            dist: distance(lines[i].x1, lines[i].y1, lines[j].x2, lines[j].y2),
            point1: 'p1',
            point2: 'p2',
            targetIndex: j
          },
          {
            dist: distance(lines[i].x2, lines[i].y2, lines[j].x1, lines[j].y1),
            point1: 'p2',
            point2: 'p1',
            targetIndex: j
          },
          {
            dist: distance(lines[i].x2, lines[i].y2, lines[j].x2, lines[j].y2),
            point1: 'p2',
            point2: 'p2',
            targetIndex: j
          }
        ]
        
        // 找出最小距离
        for (const d of distances) {
          if (d.dist < closestDistance) {
            closestDistance = d.dist
            closestLine = j
            closestPoint = d.point1
            closestLinePoint = d.point2
          }
        }
      }
      
      if (closestLine !== null && lines[closestLine].connectedTo === null) {
        lines[i].connectedTo = {
          lineIndex: closestLine,
          thisPoint: closestPoint,
          targetPoint: closestLinePoint
        }
        lines[closestLine].connectedTo = {
          lineIndex: i,
          thisPoint: closestLinePoint,
          targetPoint: closestPoint
        }
      }
    }
  }
  
  // 绘制连接线
  const drawConnections = () => {
    // 绘制线条间的连接
    lines.forEach((line, i) => {
      if (line.connectedTo && line.connectedTo.lineIndex > i) { // 避免重复绘制
        const targetLine = lines[line.connectedTo.lineIndex]
        
        const x1 = line.connectedTo.thisPoint === 'p1' ? line.x1 : line.x2
        const y1 = line.connectedTo.thisPoint === 'p1' ? line.y1 : line.y2
        const x2 = targetLine[line.connectedTo.targetPoint === 'p1' ? 'x1' : 'x2']
        const y2 = targetLine[line.connectedTo.targetPoint === 'p1' ? 'y1' : 'y2']
        
        // 绘制连接线
        ctx.beginPath()
        ctx.moveTo(x1, y1)
        ctx.lineTo(x2, y2)
        ctx.strokeStyle = COLOR_CONFIG.lineConnections
        ctx.lineWidth = 1
        ctx.stroke()
        
        // 绘制连接点
        ctx.beginPath()
        ctx.arc(x1, y1, 3, 0, Math.PI * 2)
        ctx.fillStyle = COLOR_CONFIG.mouseCursor
        ctx.fill()
        
        ctx.beginPath()
        ctx.arc(x2, y2, 3, 0, Math.PI * 2)
        ctx.fillStyle = COLOR_CONFIG.mouseCursor
        ctx.fill()
      }
    })
    
    // 绘制鼠标吸引的连接
    if (isMouseInCanvas.value) {
      lines.forEach(line => {
        if (line.mouseAttracted) {
          const dist1 = distance(line.x1, line.y1, mousePos.value.x, mousePos.value.y)
          const dist2 = distance(line.x2, line.y2, mousePos.value.x, mousePos.value.y)
          const closestDist = Math.min(dist1, dist2)
          
          if (closestDist < MOUSE_ATTRACTION_DISTANCE) {
            const closestX = dist1 < dist2 ? line.x1 : line.x2
            const closestY = dist1 < dist2 ? line.y1 : line.y2
            
            // 绘制鼠标吸引的连接线
            ctx.beginPath()
            ctx.moveTo(closestX, closestY)
            ctx.lineTo(mousePos.value.x, mousePos.value.y)
            ctx.strokeStyle = `rgba(${COLOR_CONFIG.mouseConnections}, ${0.8 * (1 - closestDist / MOUSE_ATTRACTION_DISTANCE)})`
            ctx.lineWidth = 1.5
            ctx.stroke()
            
            // 绘制连接点
            ctx.beginPath()
            ctx.arc(closestX, closestY, 4, 0, Math.PI * 2)
            ctx.fillStyle = COLOR_CONFIG.mousePoints
            ctx.fill()
          }
        }
      })
      
      // 绘制鼠标位置 - 下面四行用来控制鼠标的位置及颜色
      // ctx.beginPath()
      // ctx.arc(mousePos.value.x, mousePos.value.y, 5, 0, Math.PI * 2)
      // ctx.fillStyle = COLOR_CONFIG.mouseCursor
      // ctx.fill()
    }
  }
  
  // 动画循环
  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    
    // 绘制粒子
    particles.forEach(particle => {
      ctx.beginPath()
      ctx.arc(particle.x, particle.y, particle.radius, 0, Math.PI * 2)
      ctx.fillStyle = particle.color
      ctx.fill()
      
      // 更新粒子位置
      particle.x += particle.speedX
      particle.y += particle.speedY
      
      // 边界检测
      if (particle.x < 0 || particle.x > canvas.width) particle.speedX *= -1
      if (particle.y < 0 || particle.y > canvas.height) particle.speedY *= -1
    })
    
    // 绘制原始线条
    lines.forEach(line => {
      ctx.beginPath()
      ctx.moveTo(line.x1, line.y1)
      ctx.lineTo(line.x2, line.y2)
      ctx.strokeStyle = line.color
      ctx.lineWidth = line.width
      ctx.stroke()
      
      // 处理鼠标吸引
      if (isMouseInCanvas.value && line.mouseAttracted) {
        const dist1 = distance(line.x1, line.y1, mousePos.value.x, mousePos.value.y)
        const dist2 = distance(line.x2, line.y2, mousePos.value.x, mousePos.value.y)
        
        // 被鼠标吸引的线条会向鼠标位置轻微移动
        if (dist1 < MOUSE_ATTRACTION_DISTANCE) {
          const dx = mousePos.value.x - line.x1
          const dy = mousePos.value.y - line.y1
          const factor = (1 - dist1 / MOUSE_ATTRACTION_DISTANCE) * MOUSE_ATTRACTION_STRENGTH
          line.x1 += dx * factor * 0.05
          line.y1 += dy * factor * 0.05
        }
        
        if (dist2 < MOUSE_ATTRACTION_DISTANCE) {
          const dx = mousePos.value.x - line.x2
          const dy = mousePos.value.y - line.y2
          const factor = (1 - dist2 / MOUSE_ATTRACTION_DISTANCE) * MOUSE_ATTRACTION_STRENGTH
          line.x2 += dx * factor * 0.05
          line.y2 += dy * factor * 0.05
        }
      }
      
      // 更新线条端点位置
      line.x1 += line.speedX1
      line.y1 += line.speedY1
      line.x2 += line.speedX2
      line.y2 += line.speedY2
      
      // 边界检测
      if (line.x1 < 0 || line.x1 > canvas.width) line.speedX1 *= -1
      if (line.y1 < 0 || line.y1 > canvas.height) line.speedY1 *= -1
      if (line.x2 < 0 || line.x2 > canvas.width) line.speedX2 *= -1
      if (line.y2 < 0 || line.y2 > canvas.height) line.speedY2 *= -1
    })
    
    // 更新线条连接
    updateLineConnections()
    
    // 绘制连接
    drawConnections()
    
    // 连接相近的粒子
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const distance = Math.sqrt(dx * dx + dy * dy)
        
        if (distance < 100) {
          ctx.beginPath()
          ctx.strokeStyle = `rgba(255, 255, 255, ${0.2 * (1 - distance/100)})`
          ctx.lineWidth = 0.5
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.stroke()
        }
      }
    }
    
    requestAnimationFrame(animate)
  }
  
  animate()
}

onMounted(() => {
  // 从本地存储加载logo配置
  const savedLogo = localStorage.getItem('systemLogo')
  if (savedLogo) {
    systemLogo.value = savedLogo
  }

  // 从URL参数或localStorage获取回显的账号名
  const urlParams = new URLSearchParams(window.location.search)
  const usernameFromUrl = urlParams.get('username')
  const usernameFromStorage = localStorage.getItem('lastRegisteredUsername')
  
  if (usernameFromUrl) {
    username.value = usernameFromUrl
  } else if (usernameFromStorage) {
    username.value = usernameFromStorage
    // 使用后清除，避免下次登录时仍然回显
    localStorage.removeItem('lastRegisteredUsername')
  }
  
  // 初始化粒子效果
  initParticleEffect()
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
  width: 65vw; /* 左侧占比65% */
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
  width: 35vw; /* 右侧占比35% */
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