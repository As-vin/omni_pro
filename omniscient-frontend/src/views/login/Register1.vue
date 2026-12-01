<template>
  <div class="register-page">
    <!-- 区域1：系统名称（移除图标，纯文字） -->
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
          <!-- 原有功能块 + 新增自定义块 -->
          <div class="feature-item">
            <h3>项目管理</h3>
            <p>主要用于管理项目的开发进度及测试，实时同步团队任务状态，把控项目周期，支持多维度进度可视化。</p>
          </div>
          <div class="feature-item">
            <h3>数据库管理</h3>
            <p>主要用于当前数据库的使用情况及数据统计，支持表结构查看、性能监控与备份，支持多数据源管理。</p>
          </div>
          <div class="feature-item">
            <h3>文档管理</h3>
            <p>主要包含上传下载查看开发文档说明书，支持版本回溯与权限控制，支持在线编辑与格式转换。</p>
          </div>
          <div class="feature-item">
            <h3>工具管理</h3>
            <p>主要用于存储各种开发使用工具及代码，提供快速检索与一键调用功能，支持工具版本迭代管理。</p>
          </div>
          <div class="feature-item">
            <h3>系统管理</h3>
            <p>用来调整当前系统的配置信息，包含用户权限、系统参数、日志审计等功能，支持操作记录溯源。</p>
          </div>
          <!-- 新增自定义功能块 -->
          <div class="feature-item">
            <h3>接口管理</h3>
            <p>提供接口文档自动生成、在线调试、流量监控功能，支持多环境配置与版本管理，支持接口Mock测试。</p>
          </div>
          <div class="feature-item">
            <h3>任务调度</h3>
            <p>支持定时任务、异步任务的创建与管理，实时查看任务执行日志与结果反馈，支持失败任务重试机制。</p>
          </div>
          <div class="feature-item">
            <h3>权限管控</h3>
            <p>基于RBAC模型的细粒度权限控制，支持角色、菜单、按钮级别的权限分配，支持权限继承与临时授权。</p>
          </div>
          <div class="feature-item">
            <h3>数据可视化</h3>
            <p>整合多维度业务数据，提供自定义报表、图表生成功能，支持数据导出与定时推送，适配多终端展示。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 区域3：注册表单（输入框铺满+间距优化+默认空+输入后校验） -->
    <div class="register-form-card">
      <h2 class="form-title">用户注册</h2>
      <el-form 
        ref="registerFormRef" 
        :model="registerForm" 
        :rules="registerRules" 
        class="form-content"
        label-width="80px"
      >
        <!-- 账号名 -->
        <el-form-item label="账号名" prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="请输入账号名（2-20字符）"
            @blur="checkUsernameDuplicate"
            class="full-input"
          />
        </el-form-item>

        <!-- 密码 -->
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请输入密码（8位以上，含任意三种字符）"
            class="full-input"
          />
        </el-form-item>

        <!-- 重复密码 -->
        <el-form-item label="重复密码" prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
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
          >
            提交注册
          </el-button>
          <el-link type="primary" class="back-login" @click="goToLogin" >
            已有账号，返回登录
          </el-link>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from 'axios';

// 路由实例
const router = useRouter();

// 表单数据（默认空值）
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  idCard: '',
  phone: '',
  email: ''
});

// 表单引用
const registerFormRef = ref(null);

// 滚动相关DOM与定时器
const scrollContainer = ref(null);
const featuresList = ref(null);
let scrollTimer = null;
const scrollSpeed = 15; // 滚动速度（数值越大越慢，15为舒适速度）
const requiredBool = true;  // 表单必填校验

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
  username: [
    { required: requiredBool, message: '请输入账号名', trigger: 'blur' },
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
    { required: requiredBool, message: '请输入密码', trigger: 'blur' },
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
    { required: requiredBool, message: '请再次输入密码', trigger: 'blur' },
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

// 账号名重复校验（调用后端接口）
const checkUsernameDuplicate = async () => {
  const username = registerForm.value.username;
  if (!username) return;
  
  // try {
  //   const res = await axios.get('/api/check-username', { params: { username } });
  //   window.__usernameIsDuplicate = res.data.isDuplicate;
  //   // 手动触发账号名校验
  //   registerFormRef.value.validateField('username');
  // } catch (err) {
  //   ElMessage.error('账号名校验失败，请稍后重试');
  // }
};

// 注册提交逻辑
const handleRegister = async () => {
  try {
    if(requiredBool){
      // 先校验所有表单字段
      await registerFormRef.value.validate();
    }
    // 调用注册接口
    const res = await axios.post('/api/register', registerForm.value);
    if (res.data.success) {
      ElMessage.success('注册成功！即将跳转到登录页');
      setTimeout(() => {
        router.push('/login');
      }, 1500);
    } else {
      ElMessage.error(res.data.msg || '注册失败');
    }
  } catch (err) {
    ElMessage.error('请完善注册信息后再提交');
  }
};

// 5. 返回登录页
const goToLogin = () => {
  router.push('/login');
};

// 生命周期：挂载后启动滚动
onMounted(() => {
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

// 响应式适配（小屏幕优化）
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
}
</style>