<template>
  <div class="reset-password-container">
    <el-card class="reset-card">
      <div class="back-btn" @click="goToLogin">
        <el-icon size="18"><ArrowLeft /></el-icon>
        <span>返回登录</span>
      </div>

      <div v-if="currentStep === 1" class="step-content">
        <h2 class="title">身份验证</h2>
        <p class="subtitle">请回答您设置的安全问题以验证身份</p>
        
        <el-form 
          ref="verifyFormRef" 
          :model="verifyForm" 
          :rules="verifyRules" 
          class="verify-form"
        >
          <div class="question-item">
            <label class="question-label">* 问题1：如何向一只猫解释互联网？</label>
            <el-form-item prop="answer1">
              <el-input 
                v-model="verifyForm.answer1" 
                placeholder="请输入答案" 
                class="input-item"
              />
            </el-form-item>
          </div>
          
          <div class="question-item">
            <label class="question-label">* 问题2：你学会的第一个魔法咒语是什么？</label>
            <el-form-item prop="answer2">
              <el-input 
                v-model="verifyForm.answer2" 
                placeholder="请输入答案" 
                class="input-item"
              />
            </el-form-item>
          </div>
          
          <div class="question-item">
            <label class="question-label">* 问题3：请计算：一只香蕉的周长除以一只企鹅的步速。</label>
            <el-form-item prop="answer3">
              <el-input 
                v-model="verifyForm.answer3" 
                placeholder="请输入答案" 
                class="input-item"
              />
            </el-form-item>
          </div>
          
          <el-form-item class="btn-group">
            <el-button 
              type="primary" 
              @click="verifyAnswers"
              class="submit-btn"
            >
              验证身份
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-if="currentStep === 2" class="step-content">
        <h2 class="title">重置密码</h2>
        <p class="subtitle">请设置您的新密码</p>
        
        <el-form 
          ref="resetFormRef" 
          :model="resetForm" 
          :rules="resetRules" 
          class="reset-form"
        >
          <div class="question-item">
            <label class="question-label">* 新密码：</label>
            <el-form-item prop="newPassword">
              <el-input 
                v-model="resetForm.newPassword" 
                type="password" 
                placeholder="请输入新密码（8-20位，包含字母和数字）"
                class="input-item"
              />
            </el-form-item>
          </div>
          
          <div class="question-item">
            <label class="question-label">* 确认密码：</label>
            <el-form-item prop="confirmPassword">
              <el-input 
                v-model="resetForm.confirmPassword" 
                type="password" 
                placeholder="请再次输入新密码"
                class="input-item"
              />
            </el-form-item>
          </div>
          
          <el-form-item class="btn-group">
            <el-button 
              type="primary" 
              @click="resetPassword"
              class="submit-btn"
            >
              确认重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const currentStep = ref(1)

const verifyFormRef = ref(null)
const verifyForm = ref({
  answer1: '',
  answer2: '',
  answer3: ''
})

const verifyRules = ref({
  answer1: [{ required: true, message: '请输入问题1的答案', trigger: 'blur' }],
  answer2: [{ required: true, message: '请输入问题2的答案', trigger: 'blur' }],
  answer3: [{ required: true, message: '请输入问题3的答案', trigger: 'blur' }]
})

const resetFormRef = ref(null)
const resetForm = ref({
  newPassword: '',
  confirmPassword: ''
})

const resetRules = ref({
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).{8,20}$/, message: '密码需8-20位，包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== resetForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

const goToLogin = () => {
  router.push({ 
    path: '/login', 
    query: { logout: 'true' }
  })
}

const verifyAnswers = async () => {
  try {
    await verifyFormRef.value.validate()
    
    const isVerified = true 
    if (isVerified) {
      currentStep.value = 2
      ElMessage.success('身份验证成功，请设置新密码')
    } else {
      await ElMessageBox.alert(
        `
          <div class="custom-alert-wrap">
            <!-- 标题+图标（同行，图标在前） -->
            <div class="alert-header">
              <i class="el-icon-error alert-icon"></i>
              <h3 class="alert-title">验证失败</h3>
            </div>
            
            <!-- 描述文本 -->
            <p class="alert-desc">您的安全问题回答错误，无法自行重置密码。</p>
            
            <!-- 管理员信息（突出显示） -->
            <div class="admin-info-card">
              <div class="info-label">请联系管理员重置：</div>
              <div class="info-item">
                <span class="info-key">账号：</span>
                <span class="info-value">As.Ky</span>
              </div>
              <div class="info-item">
                <span class="info-key">电话：</span>
                <span class="info-value">16653089669</span>
              </div>
            </div>
          </div>
        `,
        '验证失败',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '我知道了',
          type: 'error',
          customClass: 'custom-alert',
          confirmButtonClass: 'alert-btn'
        }
      )
      verifyForm.value = { answer1: '', answer2: '', answer3: '' }
    }
  } catch (error) {
    console.error('验证失败：', error)
  }
}

const resetPassword = async () => {
  try {
    await resetFormRef.value.validate()
    ElMessage.success('密码重置成功，即将跳转到登录页')
    setTimeout(() => {
      router.push({ 
        path: '/login', 
        query: { logout: 'true' }
      })
    }, 1500)
  } catch (error) {
    console.error('重置密码失败：', error)
    ElMessage.error('密码重置失败，请重试')
  }
}
</script>

<style lang="scss" scoped>
.reset-password-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-color-bg-page);
  padding: 30px;

  .reset-card {
    width: 100%;
    max-width: 600px;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    padding: 40px 50px;
    position: relative;

    .back-btn {
      position: absolute;
      top: 20px;
      left: 20px;
      display: flex;
      align-items: center;
      color: var(--el-color-primary);
      cursor: pointer;
      font-size: 14px;
      transition: color 0.3s;

      &:hover {
        color: var(--el-color-primary-light-3);
      }

      span {
        margin-left: 5px;
      }
    }

    .step-content {
      margin-top: 20px;
      text-align: center;

      .title {
        font-size: 26px;
        font-weight: 600;
        color: var(--el-color-text-primary);
        margin-bottom: 10px;
      }

      .subtitle {
        font-size: 15px;
        color: var(--el-color-text-secondary);
        margin-bottom: 40px;
      }

      .verify-form, .reset-form {
        text-align: left;
      }

      .question-item {
        margin-bottom: 25px;
        
        .question-label {
          display: block;
          font-size: 16px;
          color: var(--el-color-text-primary);
          margin-bottom: 8px;
        }
      }

      .input-item {
        width: 100%;
        height: 45px;
        border-radius: 8px;
        font-size: 15px;
      }

      .btn-group {
        margin-top: 30px;
        text-align: center;

        .submit-btn {
          width: 100%;
          height: 48px;
          border-radius: 8px;
          font-size: 17px;
          font-weight: 500;
        }
      }
    }
  }
}

@media (max-width: 576px) {
  .reset-password-container {
    .reset-card {
      padding: 25px;

      .back-btn {
        position: static;
        margin-bottom: 20px;
        justify-content: center;
      }

      .step-content {
        margin-top: 0;
      }
    }
  }
}
</style>

<!-- 弹窗专属样式（非scoped） -->
<style lang="scss">
// 弹窗整体容器（紧凑无留白）
.custom-alert {
  width: 360px !important; // 固定合适宽度，避免过宽
  min-width: auto !important;
  padding: 0 !important;
  border-radius: 10px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1) !important;
  border: none !important;

  // 隐藏默认标题栏
  .el-message-box__header {
    display: none;
  }

  // 内容区无内边距，由自定义容器控制
  .el-message-box__content {
    padding: 0 !important;
    margin: 0 !important;
  }

  // 按钮区样式
  .el-message-box__btns {
    padding: 12px 20px !important;
    margin-top: 0 !important;
    border-top: 1px solid #f1ebe0 !important;
  }
  .el-message-box__container {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-direction: column;
}
}

// 自定义弹窗内容容器
.custom-alert-wrap {
  padding: 20px 22px;
  background-color: #f2f6fc; // 奶白色背景
}

// 标题+图标（同行，图标在前）
.alert-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;

  .alert-icon {
    font-size: 22px;
    color: #e67e22; // 暖橙色图标，醒目不刺眼
    margin-right: 8px;
  }

  .alert-title {
    font-size: 17px;
    font-weight: 600;
    color: #333;
    margin: 0;
  }
}

.el-message-box__message p {
    line-height: var(--el-messagebox-font-line-height);
}

.el-message-box__status {
    font-size: 35px;
}

.el-message-box__status.el-message-box-icon--error {
    margin: 7px auto -7px;
    --el-messagebox-color: var(--el-color-error);
    color: var(--el-messagebox-color);
}

// 描述文本
.alert-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin: 0 0 15px 0;
}

// 管理员信息卡片（突出显示）
.admin-info-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #f5e8d0; // 奶黄色边框，贴合主题
}

.info-label {
  font-size: 14px;
  font-weight: 500;
  color: #555;
  margin-bottom: 10px;
}

.info-item {
  font-size: 14px;
  line-height: 1.8;
  display: flex;
  align-items: center;

  .info-key {
    color: #1a202c;
    width: 50px;
    font-size: 15px;
    font-weight: 500;
  }

  .info-value {
    color: #2c3e50;
    font-size: 18px;
    font-weight: 600; // 加粗突出信息
    word-break: break-all;
  }
}

// 按钮样式
.alert-btn {
  background-color: #e67e22 !important;
  border-color: #e67e22 !important;
  border-radius: 6px !important;
  padding: 8px 22px !important;
  font-size: 14px !important;
  font-weight: 500 !important;

  &:hover {
    background-color: #d35400 !important;
    border-color: #d35400 !important;
  }
}
</style>