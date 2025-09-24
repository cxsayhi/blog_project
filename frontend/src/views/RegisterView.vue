<template>
  <div class="register-container">
    <el-card class="register-card">
      <h2>注册</h2>

      <el-form
          ref="registerForm"
          :model="form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="form.username"
              placeholder="请输入用户名"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              type="password"
              v-model="form.password"
              placeholder="请输入密码"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="rePassword">
          <el-input
              type="password"
              v-model="form.rePassword"
              placeholder="请再次输入密码"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="onSubmit">注册</el-button>
          <el-button @click="onReset">重置</el-button>
          <router-link class="redirect-link" to="/login">已有账号？去登录</router-link>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, FormInstance, FormItemRule } from 'element-plus'
import { register } from '../api/user'  // 修改为相对路径

// 路由实例
const router = useRouter()

// 表单数据
const form = ref({
  username: '',
  email: '',
  password: '',
  rePassword: ''
})
const registerForm = ref(null)

// 自定义校验：确认密码必须与密码一致
const validatePasswordMatch = (rule: FormItemRule, value: string, callback: (error?: Error) => void) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 校验规则
const rules = {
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
  registerForm.value.validate(valid => {
    if (!valid) return

    // 调用后端注册接口
    register(
        form.value.username,
        form.value.email,
        form.value.password,
        form.value.rePassword
    )
        .then(() => {
          ElMessage.success('注册成功！')
          router.push('/login')  // 注册后跳转到登录页
        })
        .catch(err => {
          const msg = err.message || '注册失败，请重试'
          ElMessage.error(msg)
        })
  })
}

// 重置表单
const onReset = () => {
  registerForm.value.resetFields()
}
</script>

<style scoped>

.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: url('../assets/login_background.png') center/cover no-repeat;
}
.register-card {
  width: 400px;
  padding: 24px;
}
.register-card h2 {
  text-align: center;
  margin-bottom: 16px;
}
.redirect-link {
    display: block;
    text-align: right;
    margin-top: 16px;
    margin-left: 16px;
    color: #606266;
  }
</style>
