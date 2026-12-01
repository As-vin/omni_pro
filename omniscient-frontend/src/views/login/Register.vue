<template>
  <div class="register-page">
    <!-- 区域1：系统名称 -->
    <div class="system-intro">
      <div class="system-title">
        <h1>全方位自研智慧系统</h1>
      </div>
      
      <!-- 区域2：功能说明块（左对齐+渐变色+新增内容+循环滚动+鼠标悬浮停止） -->
      <div 
        class="features-scroll" 
        @mouseenter="stopScroll" 
        @mouseleave="startScroll"
        ref="scrollContainer"
      >
        <div class="features-list" ref="featuresList">
          <div 
            v-for="(feature, index) in features" 
            :key="index"
            class="feature-item"
            :class="`feature-${index % 5}`"
          >
            <h3>{{ feature.title }}</h3>
            <p>{{ feature.description }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 区域3：注册表单（输入框铺满+间距优化+默认空+输入后校验） -->
    <div class="register-form-card">
      <h2 class="form-title">用户注册</h2>
      <el-form 
        autocomplete="off"
        ref="registerFormRef" 
        :model="registerForm" 
        :rules="registerRules" 
        class="form-content"
        label-width="80px"
      >
        <!-- 账号名 -->
        <el-form-item label="账号名" prop="loginName">
          <el-input 
            v-model="registerForm.loginName" 
            placeholder="请输入账号名（2-20字符）"
            class="full-input"
          />
        </el-form-item>

        <!-- 密码 -->
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            autocomplete="new-password"
            placeholder="请输入密码（8位以上，含任意三种字符）"
            class="full-input"
          />
        </el-form-item>

        <!-- 重复密码 -->
        <el-form-item label="重复密码" prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            autocomplete="new-password"
            placeholder="请再次输入密码"
            class="full-input"
          />
        </el-form-item>

        <!-- 真实姓名 -->
        <el-form-item label="真实姓名" prop="realName">
          <el-input 
            v-model="registerForm.realName" 
            placeholder="请输入真实姓名（2-10位中文）"
            class="full-input"
          />
        </el-form-item>

        <!-- 身份证号 -->
        <el-form-item label="身份证号" prop="idCard">
          <el-input 
            v-model="registerForm.idCard" 
            placeholder="请输入身份证号"
            class="full-input"
          />
        </el-form-item>

        <!-- 手机号码 -->
        <el-form-item label="手机号码" prop="phone">
          <el-input 
            v-model="registerForm.phone" 
            placeholder="请输入手机号码"
            class="full-input"
          />
        </el-form-item>

        <!-- 邮箱地址（非必填） -->
        <el-form-item label="邮箱地址" prop="email">
          <el-input 
            v-model="registerForm.email" 
            placeholder="请输入邮箱地址（选填）"
            class="full-input"
          />
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item class="btn-group">
          <el-button 
            type="primary" 
            @click="handleRegister"
            class="register-btn"
            :loading="registerLoading"
          >
            提交注册
          </el-button>
          <el-link type="primary" class="back-login" @click="goToLogin" >
            已有账号，返回登录
          </el-link>
        </el-form-item>
      </el-form>
    </div>

    <!-- 安全认证问题弹窗 -->
    <el-dialog
      v-model="securityDialogVisible"
      width="480px"
      :before-close="handleCloseSecurityDialog"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="true"
      :modal="true"
      :lock-scroll="true"
      class="security-dialog-visible"
      align-center
    >
      <div class="security-verify-dialog">
        <!-- 弹窗标题区 -->
        <div class="dialog-header">
          <h3 class="security-title">安全认证问题</h3>
          <p class="security-description">请设置您的安全问题，用于密码找回验证</p>
        </div>
        
        <!-- 安全认证问题表单 -->
        <el-form
          ref="securityFormRef"
          :model="securityForm"
          :rules="securityRules"
          class="security-form"
          label-width="0"
        >
          <!-- 问题1 -->
          <div class="security-question-item">
            <div class="question-label-row">
              <span class="required-star">*</span>
              <span class="question-label-text">问题1：</span>
            </div>
            
            <!-- 问题选择框 -->
            <div class="question-select-wrapper">
              <el-form-item prop="question1" class="question-form-item">
                <el-select
                  v-model="securityForm.question1"
                  placeholder="请选择您要设置的安全问题1"
                  class="question-select"
                  @change="handleQuestionChange(1)"
                >
                  <el-option
                    v-for="(question, index) in availableQuestions"
                    :key="`q1-${index}`"
                    :label="question"
                    :value="question"
                    :disabled="isQuestionSelected(question, 1)"
                  />
                </el-select>
              </el-form-item>
            </div>
            
            <!-- 错误提示区域 -->
            <div class="error-hint-area"></div>
            
            <!-- 答案输入框 -->
            <div class="answer-input-wrapper">
              <el-form-item prop="answer1" class="answer-form-item">
                <el-input
                  v-model="securityForm.answer1"
                  placeholder="请输入您的答案"
                  class="answer-input"
                />
              </el-form-item>
            </div>
          </div>

          <!-- 问题2 -->
          <div class="security-question-item">
            <div class="question-label-row">
              <span class="required-star">*</span>
              <span class="question-label-text">问题2：</span>
            </div>
            
            <div class="question-select-wrapper">
              <el-form-item prop="question2" class="question-form-item">
                <el-select
                  v-model="securityForm.question2"
                  placeholder="请选择您要设置的安全问题2"
                  class="question-select"
                  @change="handleQuestionChange(2)"
                >
                  <el-option
                    v-for="(question, index) in availableQuestions"
                    :key="`q2-${index}`"
                    :label="question"
                    :value="question"
                    :disabled="isQuestionSelected(question, 2)"
                  />
                </el-select>
              </el-form-item>
            </div>
            
            <div class="error-hint-area"></div>
            
            <div class="answer-input-wrapper">
              <el-form-item prop="answer2" class="answer-form-item">
                <el-input
                  v-model="securityForm.answer2"
                  placeholder="请输入您的答案"
                  class="answer-input"
                />
              </el-form-item>
            </div>
          </div>

          <!-- 问题3 -->
          <div class="security-question-item">
            <div class="question-label-row">
              <span class="required-star">*</span>
              <span class="question-label-text">问题3：</span>
            </div>
            
            <div class="question-select-wrapper">
              <el-form-item prop="question3" class="question-form-item">
                <el-select
                  v-model="securityForm.question3"
                  placeholder="请选择您要设置的安全问题3"
                  class="question-select"
                  @change="handleQuestionChange(3)"
                >
                  <el-option
                    v-for="(question, index) in availableQuestions"
                    :key="`q3-${index}`"
                    :label="question"
                    :value="question"
                    :disabled="isQuestionSelected(question, 3)"
                  />
                </el-select>
              </el-form-item>
            </div>
            
            <div class="error-hint-area"></div>
            
            <div class="answer-input-wrapper">
              <el-form-item prop="answer3" class="answer-form-item">
                <el-input
                  v-model="securityForm.answer3"
                  placeholder="请输入您的答案"
                  class="answer-input"
                />
              </el-form-item>
            </div>
          </div>
        </el-form>
        
        <!-- 提交按钮 -->
        <div class="submit-button-wrapper">
          <el-button
            type="primary"
            class="submit-button"
            @click="handleSecuritySubmit"
            :loading="securityLoading"
          >
            确认
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { registerValidate, userRegister } from '@/router/user'

// 路由实例
const router = useRouter();

// 表单数据（默认空值）
const registerForm = ref({
  loginName: '',
  password: '',
  confirmPassword: '',
  realName: '',
  idCard: '',
  phone: '',
  email: ''
});

// 安全认证表单数据
const securityForm = ref({
  question1: '',
  answer1: '',
  question2: '',
  answer2: '',
  question3: '',
  answer3: ''
});

// 加载状态
const registerLoading = ref(false);
const securityLoading = ref(false);

// 表单引用
const registerFormRef = ref(null);
const securityFormRef = ref(null);

// 滚动相关DOM与定时器
const scrollContainer = ref(null);
const featuresList = ref(null);
let scrollTimer = null;
const scrollSpeed = 15; // 滚动速度（数值越大越慢，15为舒适速度）
const requiredBool = true;  // 表单必填校验

// 安全问题库 - 可快速维护的问题列表
const securityQuestions = ref([
  '一加一在什么情况下等于三？',
  '光屁股坐石头上，打一句成语？',
  '什么东西明明是圆的，人们却叫它方的？',
  '树上骑个猴，地上一个猴，一共几个猴？',
  '洋人喝的酒叫洋酒，洋人的玩具叫什么？',
  '什么东西明明是你的，别人却用得比你多？',
  '一个人从飞机上掉下来，为什么没有摔死？',
  '冬瓜、黄瓜、西瓜、南瓜都能吃，什么瓜不能吃？',
  '有一只狼来到了北极，不小心掉到冰海里，被捞起来时变成了什么？',
  '小明的爸爸有三个儿子，大儿子叫大明，二儿子叫二明，三儿子叫什么？'
]);

// 将功能数据抽离
const features = ref([
  {
    title: '项目管理',
    description: '主要用于管理项目的开发进度及测试，实时同步团队任务状态，把控项目周期，支持多维度进度可视化。',
    icon: 'project-management',
    tags: ['进度跟踪', '团队协作', '可视化']
  },
  { title: '数据库管理', description: '主要用于当前数据库的使用情况及数据统计，支持表结构查看、性能监控与备份，支持多数据源管理。'},
  { title: '文档管理', description: '主要包含上传下载查看开发文档说明书，支持版本回溯与权限控制，支持在线编辑与格式转换。'},
  { title: '工具管理', description: '主要用于存储各种开发使用工具及代码，提供快速检索与一键调用功能，支持工具版本迭代管理。'},
  { title: '系统管理', description: '用来调整当前系统的配置信息，包含用户权限、系统参数、日志审计等功能，支持操作记录溯源。'},
  { title: '接口管理', description: '提供接口文档自动生成、在线调试、流量监控功能，支持多环境配置与版本管理，支持接口Mock测试。'},
  { title: '任务调度', description: '支持定时任务、异步任务的创建与管理，实时查看任务执行日志与结果反馈，支持失败任务重试机制。'},
  { title: '权限管控', description: '基于RBAC模型的细粒度权限控制，支持角色、菜单、按钮级别的权限分配，支持权限继承与临时授权。'},
  { title: '数据可视化', description: '整合多维度业务数据，提供自定义报表、图表生成功能，支持数据导出与定时推送，适配多终端展示。'}
]);

// 可用的安全问题列表（计算属性，确保不重复选择）
const availableQuestions = computed(() => {
  return securityQuestions.value;
});

// 判断问题是否已被选择
const isQuestionSelected = (question, currentIndex) => {
  if (!question) return false;
  
  const { question1, question2, question3 } = securityForm.value;
  const questions = [question1, question2, question3];
  
  // 移除当前索引的问题
  const otherQuestions = questions.filter((_, index) => index !== currentIndex - 1);
  return otherQuestions.includes(question);
};

// 处理问题选择变化
const handleQuestionChange = (index) => {
  console.log(`问题${index}选择了:`, securityForm.value[`question${index}`]);
};

// 弹窗显示控制
const securityDialogVisible = ref(false);

// 启动滚动（循环滚动：到底部后回到顶部重新开始）
const startScroll = () => {
  if (scrollTimer) clearInterval(scrollTimer);
  const container = scrollContainer.value;
  const list = featuresList.value;
  if (!container || !list) return;
  list.innerHTML += list.innerHTML;

  scrollTimer = setInterval(() => {
    
    if (!container || !list) return;
    if(container.scrollTop >= list.scrollHeight / 2){
      container.scrollTop = 0;
    }else{
       container.scrollTop += 1; // 逐像素滚动，更顺滑
    }
  }, scrollSpeed);
};

// 停止滚动
const stopScroll = () => {
  if (scrollTimer) clearInterval(scrollTimer);
};

// 表单校验规则（输入后触发blur校验）
const registerRules = ref({
  loginName: [
    { required: true, message: '请输入账号名', trigger: 'blur' },
    { min: 2, max: 20, message: '账号名长度为2-20个字符', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      const user_code = /^[\u4e00-\u9fa5]{2,10}$/.test(value);
      if(user_code){
        callback(new Error('用户名不允许输入中文'));
      }
      // 账号重复校验（依赖后端接口）
      if (value && window.__usernameIsDuplicate) {
        callback(new Error('该账号名已被注册'));
      } else {
        callback();
      }
    }, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度不少于8位', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      // 密码复杂度：大写、小写、数字、符号（任意三种）
      const hasUpper = /[A-Z]/.test(value);
      const hasLower = /[a-z]/.test(value);
      const hasNumber = /\d/.test(value);
      const hasSymbol = /[_@!]/.test(value);
      const typeCount = [hasUpper, hasLower, hasNumber, hasSymbol].filter(Boolean).length;
      
      if (typeCount < 3) {
        callback(new Error('密码需包含大写、小写、数字、符号（任意三种）'));
      } else {
        callback();
      }
    }, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== registerForm.value.password) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    }, trigger: 'blur' }
  ],
  realName: [
    { required: requiredBool, message: '请输入真实姓名', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5]{2,10}$/, message: '请输入2-10位中文姓名', trigger: 'blur' }
  ],
  idCard: [
    { required: requiredBool, message: '请输入身份证号', trigger: 'blur' },
    { pattern:/^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  phone: [
    { required: requiredBool, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/ , message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { pattern:/^\w[-\w.+]*@([A-Za-z0-9][-A-Za-z0-9]+\.)+[A-Za-z]/, message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
});

// 安全认证表单校验规则
const securityRules = ref({
  question1: [
    { required: true, message: '请选择您要设置的安全问题1', trigger: 'change' },
    { validator: (rule, value, callback) => {
      if (value && (value === securityForm.value.question2 || value === securityForm.value.question3)) {
        callback(new Error('安全问题不能重复'));
      } else {
        callback();
      }
    }, trigger: 'change' }
  ],
  answer1: [
    { required: true, message: '请输入问题1的答案', trigger: 'blur' },
    { min: 1, max: 50, message: '答案长度为1-50个字符', trigger: 'blur' }
  ],
  question2: [
    { required: true, message: '请选择您要设置的安全问题2', trigger: 'change' },
    { validator: (rule, value, callback) => {
      if (value && (value === securityForm.value.question1 || value === securityForm.value.question3)) {
        callback(new Error('安全问题不能重复'));
      } else {
        callback();
      }
    }, trigger: 'change' }
  ],
  answer2: [
    { required: true, message: '请输入问题2的答案', trigger: 'blur' },
    { min: 1, max: 50, message: '答案长度为1-50个字符', trigger: 'blur' }
  ],
  question3: [
    { required: true, message: '请选择您要设置的安全问题3', trigger: 'change' },
    { validator: (rule, value, callback) => {
      if (value && (value === securityForm.value.question1 || value === securityForm.value.question2)) {
        callback(new Error('安全问题不能重复'));
      } else {
        callback();
      }
    }, trigger: 'change' }
  ],
  answer3: [
    { required: true, message: '请输入问题3的答案', trigger: 'blur' },
    { min: 1, max: 50, message: '答案长度为1-50个字符', trigger: 'blur' }
  ]
});

// 注册提交逻辑
const handleRegister = async () => {
  try {
    registerLoading.value = true;
    if(requiredBool){
      // 校验所有表单字段
      await registerFormRef.value.validate();
    }
    
    // 2. 调用后端接口验证表单数据
    const validateRes = await registerValidate({
      loginName: registerForm.value.loginName,
      idCard: registerForm.value.idCard
    })
    if(!validateRes.success){
      ElMessage.error(validateRes.message)
      return
    }
    ElMessage.success('请设置安全问题用于密码找回');
    // 3. 验证通过，打开安全问题弹窗
    securityDialogVisible.value = true;
  } catch (err) {
    // 提示5秒后自动消失
    const errorFields = (err && err.errorFields) ? err.errorFields.map(item => item.field) : [];
    setTimeout(() => {
      registerFormRef.value.clearValidate(errorFields);
    }, 5000);

    // 如果是表单校验失败，这里会进入
    if (typeof err === 'object' && Object.keys(err).length > 0) {
      ElMessage.warning('请完善注册信息后再提交');
    } else {
      ElMessage.error('用户注册功能正在维护中');
    }
  } finally {
    registerLoading.value = false;
  }
};

// 安全认证提交
const handleSecuritySubmit = async () => {
  try {
    // 校验安全认证表单
    await securityFormRef.value.validate();
    
    securityLoading.value = true;
    // 组合注册信息和安全问题
    const submitData = {
      ...registerForm.value,
      securityQuestions: [
        { question: securityForm.value.question1, answer: securityForm.value.answer1 },
        { question: securityForm.value.question2, answer: securityForm.value.answer2 },
        { question: securityForm.value.question3, answer: securityForm.value.answer3 }
      ]
    };
    const res = await userRegister(submitData)
    if (res.success) {
      // 显示成功提示
      ElMessage.success(`注册成功，请使用 ${registerForm.value.loginName || '账号名'} 登录`);
    
      // 将账号名保存到localStorage，以便登录页读取
      localStorage.setItem('lastRegisteredUsername', registerForm.value.loginName);
      localStorage.setItem('lastRegisteredPassword', registerForm.value.password);

    } else {
      ElMessage.error(res.data.msg || '注册失败');
    }
    
    // await new Promise(resolve => setTimeout(resolve, 800));  // 0.8秒的等待时间
    
    
    // 关闭弹窗，跳转到登录页
    setTimeout(() => {
      securityDialogVisible.value = false;
      router.push({
        path: '/login',
        query: { loginName: registerForm.value.loginName , logout: 'true' }
      });
    }, 1500);
    
  } catch (err) {
    // 表单验证失败会进入catch
    if (!err.response) {
      // 这是表单验证错误，不显示错误提示
      console.log('表单验证未通过');
    } else {
      ElMessage.error('提交失败，请稍后重试');
    }
  } finally {
    securityLoading.value = false;
  }
};

// 返回登录页
const goToLogin = () => {
  router.push({ 
    path: '/login', 
    query: { logout: 'true' }
  })
};

// 关闭安全认证弹窗
const handleCloseSecurityDialog = (done) => {
  ElMessageBox.confirm(
    '您确定要取消设置安全问题吗？这将影响您的密码找回功能',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      done();
      // 将账号名保存到localStorage，以便登录页读取
      localStorage.setItem('lastRegisteredUsername', registerForm.value.loginName);
      router.push({ 
        path: '/login', 
        query: { logout: 'true' }
      })
    })
    .catch(() => {
      // 用户取消关闭
    });
};

// 生命周期：挂载后启动滚动
onMounted(() => {
  // 左侧循环滚动开启
  startScroll();

});

// 生命周期：卸载前清除定时器
onUnmounted(() => {
  stopScroll();
});
</script>

<style lang="scss" scoped>
// 全局页面布局
.register-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  background-color: #f8f9fa;
  overflow: hidden;

  // 区域1+区域2：左侧70%（系统介绍）
  .system-intro {
    width: 60%;
    height: 100%;
    padding: 2vw;
    box-sizing: border-box;
    background-color: #ffffff;
    border-right: 1px solid #e9ecef;
    display: flex;
    flex-direction: column;

    // 区域1：系统名称（无图标，纯文字）
    .system-title {
      height: 10%;
      display: flex;
      align-items: stretch;
      padding-left: 2vw;

      h1 {
        font-size: 2.2vw; // 响应式字体大小
        font-weight: 600;
        margin: 0;
        // 标题渐变色
        background: linear-gradient(90deg, #6e8efb, #a777e3, #6e8efb);
        -webkit-background-clip: text;
        background-clip: text;
        color: transparent;
      }
    }

    // 区域2：功能说明滚动区
    .features-scroll {
      height: 90%;
      overflow: hidden;
      position: relative;
      padding: 0 2vw;

      .features-list {
        position: absolute;
        width: 100%;

        .feature-item {
          width: 100%;
          padding: 2vw;
          margin-bottom: 1.5vw;
          background-color: #ffffff; //f1f6df
          border-radius: 8px;
          box-sizing: border-box;
          // 卡片hover效果
          transition: all 0.3s ease;

          &:hover {
            box-shadow: 0 4px 12px rgba(110, 142, 251, 0.2);
            transform: translateY(-2px);
          }

          // 功能标题（左对齐+渐变色+调整字体）
          h3 {
            font-size: 1.5vw;
            font-weight: 600;
            margin: 0 0 1vw 0;
            text-align: left; // 强制左对齐
            // 标题渐变色
            background: linear-gradient(90deg, #6e8efb, #a777e3);
            -webkit-background-clip: text;
            background-clip: text;
            color: transparent;
          }

          // 功能描述（左对齐+调整字体）
          p {
            font-size: 1vw;
            line-height: 1.6;
            color: #495057;
            margin: 0;
            text-align: left; // 强制左对齐
          }
        }
      }
    }
  }

  // 区域3：右侧30%（注册表单）
  .register-form-card {
    width: 40%;
    height: 100%;
    padding: 2vw;
    box-sizing: border-box;
    background-color: #ffffff;
    display: flex;
    flex-direction: column;
    justify-content: center;

    .form-title {
      // 渐变背景（可自定义颜色）
      background: linear-gradient(135deg, #06b6d4 0%, #d946ef 100%);
      // 文字裁剪（只显示背景渐变）
      -webkit-background-clip: text;
      background-clip: text;
      // 文字本身设为透明
      color: transparent;
      // 可选：增加字体大小/加粗
      font-size: 40px;
      font-weight: 700;
      margin: 0 0 2vw 0;
      padding-left: 0.5vw;
    }

    .form-content {
      width: 100%;
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;

      // 输入框铺满容器
      .full-input {
        width: 100%;
        height: 2.8vw;
        font-size: 1vw;
        padding: 0 1vw;
        box-sizing: border-box;
      }

      // 表单项间距优化
      .el-form-item {
        margin-bottom: 1.2vw;
        width: 100%;

        .el-form-item__label {
          font-size: 1vw;
          color: #495057;
        }
      }

      // 按钮组样式
      .btn-group {
        margin-top: 1vw;
        text-align: center;

        .register-btn {
          width: 100%;
          height: 3vw;
          font-size: 1.1vw;
          background: linear-gradient(90deg, #6e8efb, #a777e3);
          border: none;
          border-radius: 4px;
          margin-bottom: 1vw;
        }

        .back-login {
          font-size: 1vw;
          color: #6e8efb;
        }
      }
    }
  }
}
.password-expired-dialog {
  :deep(.el-dialog) {
    --el-dialog-margin-top: 5vh !important; 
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
    // 移除所有可能影响定位的样式
    margin-top: 0 !important;
    margin-bottom: 0 !important;
    margin-left: auto !important;
    margin-right: auto !important;
    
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

.security-verify-dialog {
  padding: 0px 32px;
  display: flex;
  flex-direction: column;
  
  .dialog-header {
    margin-bottom: 24px;
    text-align: center;
    
    .security-title {
      font-size: 22px;
      font-weight: 700;
      margin: 0 0 8px 0;
      color: #303133;
      line-height: 1.2;
    }
    
    .security-description {
      font-size: 14px;
      font-weight: 500;
      color: #606266;
      margin: 0;
      line-height: 1.4;
    }
  }
  
  .security-form {
    flex: 1;
    display: flex;
    flex-direction: column;
    margin-bottom: 24px;
    
    .security-question-item {
      margin-bottom: 30px;
      
      .question-label-row {
        display: flex;
        align-items: center;
        gap: 4px;
        margin-bottom: 5px;
        
        .required-star {
          color: #f56c6c;
          font-size: 14px;
          font-weight: 600;
          line-height: 1;
        }
        
        .question-label-text {
          font-size: 14px;
          font-weight: 600;
          color: #303133;
          line-height: 1;
        }
      }
      
      .question-select-wrapper,
      .answer-input-wrapper {
        width: 100%;
        
        :deep(.el-form-item) {
          margin-bottom: 0;
          width: 100%;
          
          .el-form-item__content {
            line-height: 1;
            width: 100%;
          }
        }
        
        :deep(.el-select),
        :deep(.el-input) {
          width: 100%;
          height: 40px;
          
          .el-input__wrapper {
            width: 100%;
            height: 40px;
            border-radius: 6px;
            border: 1px solid #dcdfe6;
            padding: 0 12px;
            
            &:hover {
              border-color: #c0c4cc;
            }
            
            &.is-focus {
              border-color: #6e8efb;
              box-shadow: 0 0 0 1px rgba(110, 142, 251, 0.2);
            }
          }
          
          .el-input__inner {
            width: 100%;
            height: 100%;
            font-size: 13px;
            line-height: 40px;
            
            &::placeholder {
              color: #c0c4cc;
              font-size: 13px;
            }
          }
        }
      }
      
      .error-hint-area {
        height: 18px;
        margin: 4px 0;
        
        :deep(.el-form-item__error) {
          font-size: 12px;
          padding-top: 2px;
          color: #f56c6c;
          line-height: 1.2;
        }
      }
      
      .question-select-wrapper {
        margin-bottom: 4px;
        
        :deep(.el-select .el-input__wrapper) {
          .el-input__inner::placeholder {
            color: #c0c4cc;
          }
        }
      }
      
      .answer-input-wrapper {
        :deep(.el-input .el-input__wrapper) {
          .el-input__inner::placeholder {
            color: #c0c4cc;
          }
        }
      }
    }
  }
  
  .submit-button-wrapper {
    margin-top: 8px;
    display: flex;
    justify-content: center;
    
    .submit-button {
      width: 200px;
      height: 44px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(90deg, #6e8efb, #a777e3);
      border: none;
      border-radius: 8px;
      transition: all 0.3s ease;
      
      &:hover {
        opacity: 0.9;
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(110, 142, 251, 0.3);
      }
      
      &:active {
        opacity: 0.8;
        transform: translateY(0);
      }
      
      &:disabled {
        opacity: 0.6;
        cursor: not-allowed;
        transform: none;
        box-shadow: none;
      }
    }
  }
}

// 响应式适配
@media (max-width: 1200px) {
  .register-page {
    .system-intro {
      .system-title h1 {
        font-size: 24px;
      }

      .features-scroll .feature-item h3 {
        font-size: 18px;
      }

      .features-scroll .feature-item p {
        font-size: 14px;
      }
    }

    .register-form-card {
      .form-title {
        font-size: 20px;
      }

      .form-content {
        .full-input {
          height: 40px;
          font-size: 14px;
        }

        .el-form-item__label {
          font-size: 14px;
        }

        .btn-group .register-btn {
          height: 40px;
          font-size: 14px;
        }

        .btn-group .back-login {
          font-size: 14px;
        }
      }
    }
  }
  
  .security-verify-dialog {
    padding: 24px 28px;
    
    .dialog-header {
      margin-bottom: 20px;
      
      .security-title {
        font-size: 20px;
      }
      
      .security-description {
        font-size: 13px;
      }
    }
    
    .security-form {
      .security-question-item {
        .question-label-row {
          .required-star {
            font-size: 13px;
          }
          
          .question-label-text {
            font-size: 13px;
          }
        }
        
        .question-select-wrapper,
        .answer-input-wrapper {
          :deep(.el-select),
          :deep(.el-input) {
            height: 38px;
            
            .el-input__wrapper {
              height: 38px;
            }
            
            .el-input__inner {
              font-size: 12px;
              line-height: 38px;
            }
          }
        }
        
        .error-hint-area {
          height: 16px;
        }
      }
    }
    
    .submit-button-wrapper {
      .submit-button {
        height: 40px;
        font-size: 15px;
      }
    }
  }
}
</style>