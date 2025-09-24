<template>
  <div class="admin-home-container">
    <div class="admin-header">
      <div class="header-left">
        <img src="../assets/logo.png" alt="logo" class="logo">
        <h1>管理员控制台</h1>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="logout">退出登录</el-button>
      </div>
    </div>

    <div class="admin-content">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="admin-card">
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </div>
            <div class="card-content">
              <p>管理系统用户</p>
              <el-button type="primary" size="small">进入管理</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="admin-card">
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>博客管理</span>
            </div>
            <div class="card-content">
              <p>管理所有博客文章</p>
              <el-button type="primary" size="small" @click="router.push('/admin/blogs')">进入管理</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="admin-card">
            <div class="card-header">
              <el-icon><ChatDotRound /></el-icon>
              <span>评论管理</span>
            </div>
            <div class="card-content">
              <p>管理用户评论</p>
              <el-button type="primary" size="small">进入管理</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="admin-card">
            <div class="card-header">
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </div>
            <div class="card-content">
              <p>系统配置管理</p>
              <el-button type="primary" size="small">进入管理</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="welcome-section">
        <el-card>
          <h2>欢迎来到管理员控制台</h2>
          <p>您当前以管理员身份登录，可以管理系统的各个模块。</p>
          <p>请选择上方的功能模块开始管理。</p>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Document, ChatDotRound, Setting } from '@element-plus/icons-vue'

const router = useRouter()

const logout = () => {
  localStorage.removeItem('token')
  ElMessage.success('退出登录成功')
  router.push('/login')
}
</script>

<style scoped>
.admin-home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.header-left h1 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.admin-content {
  padding: 30px;
}

.admin-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s;
}

.admin-card:hover {
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.card-content p {
  color: #666;
  margin-bottom: 15px;
}

.welcome-section {
  margin-top: 30px;
}

.welcome-section h2 {
  color: #333;
  margin-bottom: 15px;
}

.welcome-section p {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}
</style>