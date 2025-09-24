<template>
  <div class="login-container">
    <!-- 动态背景 -->
    <div class="background-animation">
      <div class="floating-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
      </div>
    </div>

    <!-- 右上角管理员注册按钮 -->
    <div class="admin-register-btn">
      <el-button
        type="text"
        @click="showAdminRegisterDialog = true"
        class="admin-btn"
      >
        <el-icon><UserFilled /></el-icon>
        管理员注册
      </el-button>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="logo-container">
            <div class="logo-wrapper">
              <img src="../assets/logo.png" alt="logo" class="logo">
            </div>
          </div>
          <h1 class="brand-title">欢迎回来</h1>
          <p class="brand-subtitle">登录您的账户，继续您的创作之旅</p>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon class="feature-icon"><Edit /></el-icon>
              <span>创作精彩内容</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><ChatDotRound /></el-icon>
              <span>互动交流</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><TrendCharts /></el-icon>
              <span>数据分析</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录区域 -->
      <div class="login-section">
        <div class="login-card">
          <div class="card-header">
            <h2 class="login-title">登录账户</h2>
            <p class="login-subtitle">请输入您的登录信息</p>
          </div>

          <el-form
            ref="loginForm"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.prevent="onSubmit"
          >
            <el-form-item prop="email" class="form-item">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Message /></el-icon>
                <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱地址"
                  size="large"
                  class="custom-input"
                  @keyup.enter="onSubmit"
                />
              </div>
            </el-form-item>

            <el-form-item prop="password" class="form-item">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Lock /></el-icon>
                <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  class="custom-input"
                  show-password
                  @keyup.enter="onSubmit"
                />
              </div>
            </el-form-item>

            <div class="form-actions">
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                @click="onSubmit"
                :loading="loginLoading"
              >
                <span v-if="!loginLoading">登录</span>
                <span v-else>登录中...</span>
              </el-button>

              <el-button
                size="large"
                class="reset-btn"
                @click="onReset"
              >
                重置
              </el-button>
            </div>

            <div class="form-footer">
              <router-link class="register-link" to="/register">
                还没有账号？立即注册
              </router-link>
            </div>
          </el-form>
        </div>
      </div>
    </div>

      <!-- 管理员注册对话框 -->
      <el-dialog
        v-model="showAdminRegisterDialog"
        title="注册管理员账号"
        width="500px"
        :before-close="handleCloseAdminDialog"
      >
        <el-form
          ref="adminForm"
          :model="adminFormData"
          :rules="adminRules"
          label-width="100px"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="adminFormData.username"
              placeholder="请输入管理员用户名"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="adminFormData.email"
              placeholder="请输入管理员邮箱"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              type="password"
              v-model="adminFormData.password"
              placeholder="请输入密码"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="rePassword">
            <el-input
              type="password"
              v-model="adminFormData.rePassword"
              placeholder="请再次输入密码"
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <span class="dialog-footer">
            <el-button @click="handleCloseAdminDialog">取消</el-button>
            <el-button type="primary" @click="handleAdminRegister">注册</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup lang="ts">
import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, FormItemRule } from 'element-plus'
  import {
    UserFilled,
    Edit,
    ChatDotRound,
    TrendCharts,
    Message,
    Lock
  } from '@element-plus/icons-vue'
  import { login } from '../api/user'  // 修改为相对路径
  import { adminRegister } from '../api/admin'  // 导入管理员注册API
  import { getUserRole } from '../utils/jwt'  // 导入JWT工具函数
  
  // 路由实例
  const router = useRouter()
  
  // 表单数据
  const form = ref({
    email: '',
    password: '',
  })
  const loginForm = ref(null)
  const loginLoading = ref(false)

  // 管理员注册相关数据
  const showAdminRegisterDialog = ref(false)
  const adminForm = ref(null)
  const adminFormData = ref({
    username: '',
    email: '',
    password: '',
    rePassword: ''
  })
  
  // 自定义校验：确认密码必须与密码一致
  const validatePasswordMatch = (_rule: FormItemRule, value: string, callback: (error?: Error) => void) => {
    if (value !== adminFormData.value.password) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  }

  // 校验规则
  const rules = {
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '邮箱格式不正确', trigger: ['blur','change'] }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
    ]
  }

  // 管理员注册校验规则
  const adminRules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' }
    ],
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '邮箱格式不正确', trigger: ['blur','change'] }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
    ],
    rePassword: [
      { required: true, message: '请再次输入密码', trigger: 'blur' },
      { validator: validatePasswordMatch, trigger: 'blur' }
    ]
  }
  
  // 提交表单
  const onSubmit = () => {
    loginForm.value.validate((valid: boolean) => {
      if (!valid) return

      loginLoading.value = true
      // 调用后端登录接口
      login(form.value.email, form.value.password)
        .then((_token) => {
          ElMessage.success('登录成功！')

          // 使用setTimeout确保localStorage已经更新
          setTimeout(() => {
            // 从localStorage获取令牌并解析角色
            const storedToken = localStorage.getItem('token')
            const userRole = getUserRole(storedToken)
            console.log('登录成功 - 存储的令牌:', storedToken ? '存在' : '不存在')
            console.log('登录成功 - 用户角色:', userRole)

            // 根据角色跳转到不同页面
            if (userRole === 2) {
              // 管理员跳转到管理员首页
              console.log('跳转到管理员页面')
              router.push('/admin')
            } else {
              // 普通用户跳转到首页
              console.log('跳转到普通用户首页')
              router.push('/home')
            }
            loginLoading.value = false
          }, 100) // 延迟100ms确保localStorage更新完成
        })
        .catch(err => {
          // This will handle both network errors and any "custom" errors from backend (like "用户不存在")
          ElMessage.error(err.message)
          loginLoading.value = false
        })

    })
  }
  
  // 重置表单
  const onReset = () => {
    loginForm.value.resetFields()
  }

  // 管理员注册相关方法
  const handleCloseAdminDialog = () => {
    showAdminRegisterDialog.value = false
    adminForm.value?.resetFields()
    adminFormData.value = {
      username: '',
      email: '',
      password: '',
      rePassword: ''
    }
  }

  const handleAdminRegister = () => {
    adminForm.value?.validate((valid: boolean) => {
      if (!valid) return

      // 调用管理员注册API
      adminRegister(
        adminFormData.value.username,
        adminFormData.value.email,
        adminFormData.value.password,
        adminFormData.value.rePassword
      )
      .then(() => {
        ElMessage.success('管理员账号注册成功！')
        handleCloseAdminDialog()
      })
      .catch(err => {
        ElMessage.error(err.message || '注册失败，请重试')
      })
    })
  }
</script>
  
<style scoped>
.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

/* 动态背景 */
.background-animation {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 1;
}

.floating-shapes {
  position: relative;
  width: 100%;
  height: 100%;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 120px;
  height: 120px;
  top: 60%;
  left: 80%;
  animation-delay: 2s;
}

.shape-3 {
  width: 60px;
  height: 60px;
  top: 80%;
  left: 20%;
  animation-delay: 4s;
}

.shape-4 {
  width: 100px;
  height: 100px;
  top: 10%;
  right: 20%;
  animation-delay: 1s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.7;
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
    opacity: 1;
  }
}

/* 管理员注册按钮 */
.admin-register-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 1000;
}

.admin-btn {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 16px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.admin-btn:hover {
  color: white;
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

/* 主要内容区域 */
.main-content {
  position: relative;
  z-index: 10;
  display: flex;
  min-height: 100vh;
}

/* 左侧品牌区域 */
.brand-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: white;
}

.brand-content {
  max-width: 500px;
  text-align: center;
}

.logo-container {
  margin-bottom: 40px;
}

.logo-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.2);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(219, 234, 254, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 20px rgba(219, 234, 254, 0);
  }
}

.logo {
  width: 80px;
  height: 80px;
  object-fit: contain;
  filter: brightness(0) invert(1);
}

.brand-title {
  font-size: 48px;
  font-weight: 700;
  margin: 0 0 16px 0;
  background: linear-gradient(45deg, #fff, #dbeafe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-subtitle {
  font-size: 18px;
  margin: 0 0 40px 0;
  opacity: 0.9;
  line-height: 1.6;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  align-items: center;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  opacity: 0.9;
}

.feature-icon {
  font-size: 20px;
  color: #dbeafe;
}

/* 右侧登录区域 */
.login-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: slideInRight 0.6s ease-out;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.card-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
}

.login-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 表单样式 */
.login-form {
  width: 100%;
}

.form-item {
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 15px;
  z-index: 10;
  color: #999;
  font-size: 16px;
}

.custom-input {
  width: 100%;
}

.custom-input :deep(.el-input__wrapper) {
  padding-left: 45px;
  border-radius: 12px;
  border: 2px solid #e4e7ed;
  background-color: #fafbfc;
  transition: all 0.3s ease;
  box-shadow: none;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: #c0c4cc;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6;
  background-color: white;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.custom-input :deep(.el-input__inner) {
  font-size: 14px;
  color: #333;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: #999;
}

/* 按钮样式 */
.form-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.login-btn {
  flex: 2;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  border: none;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(59, 130, 246, 0.3);
}

.reset-btn {
  flex: 1;
  height: 48px;
  border-radius: 12px;
  border: 2px solid #e4e7ed;
  background: white;
  color: #666;
  font-size: 14px;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  border-color: #c0c4cc;
  color: #333;
}

.form-footer {
  text-align: center;
}

.register-link {
  color: #3b82f6;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.register-link:hover {
  color: #1d4ed8;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-content {
    flex-direction: column;
  }

  .brand-section {
    padding: 30px 20px;
    min-height: auto;
  }

  .brand-title {
    font-size: 36px;
  }

  .login-section {
    padding: 20px;
    background: rgba(255, 255, 255, 0.1);
  }

  .login-card {
    max-width: 500px;
    padding: 30px;
  }
}

@media (max-width: 768px) {
  .admin-register-btn {
    top: 15px;
    right: 15px;
  }

  .admin-btn {
    font-size: 12px;
    padding: 6px 12px;
  }

  .brand-section {
    padding: 20px 15px;
  }

  .brand-title {
    font-size: 28px;
  }

  .brand-subtitle {
    font-size: 16px;
  }

  .feature-list {
    gap: 15px;
  }

  .feature-item {
    font-size: 14px;
  }

  .login-section {
    padding: 15px;
  }

  .login-card {
    padding: 25px;
    border-radius: 16px;
  }

  .login-title {
    font-size: 24px;
  }

  .form-actions {
    flex-direction: column;
    gap: 10px;
  }

  .login-btn,
  .reset-btn {
    width: 100%;
  }

  .shape {
    display: none;
  }
}

@media (max-width: 480px) {
  .brand-section {
    padding: 15px 10px;
  }

  .logo-wrapper {
    width: 80px;
    height: 80px;
  }

  .logo {
    width: 50px;
    height: 50px;
  }

  .brand-title {
    font-size: 24px;
  }

  .brand-subtitle {
    font-size: 14px;
  }

  .login-card {
    padding: 20px;
    margin: 10px;
  }

  .login-title {
    font-size: 20px;
  }

  .custom-input :deep(.el-input__wrapper) {
    padding-left: 40px;
  }

  .input-icon {
    left: 12px;
  }
}

/* 加载状态动画 */
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.login-btn.is-loading {
  pointer-events: none;
}

/* 表单验证错误样式 */
.form-item :deep(.el-form-item__error) {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 5px;
}

/* 密码显示/隐藏按钮样式 */
.custom-input :deep(.el-input__suffix) {
  right: 15px;
}

.custom-input :deep(.el-input__suffix-inner) {
  color: #999;
}

.custom-input :deep(.el-input__suffix-inner:hover) {
  color: #3b82f6;
}
</style>