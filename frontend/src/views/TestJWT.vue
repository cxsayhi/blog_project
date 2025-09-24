<template>
  <div class="test-jwt-container">
    <h2>JWT测试页面</h2>
    
    <div class="test-section">
      <h3>当前令牌信息</h3>
      <div class="info-item">
        <strong>令牌存在:</strong> {{ tokenExists ? '是' : '否' }}
      </div>
      <div class="info-item">
        <strong>令牌内容:</strong> 
        <pre>{{ tokenContent }}</pre>
      </div>
      <div class="info-item">
        <strong>解析的Payload:</strong>
        <pre>{{ parsedPayload }}</pre>
      </div>
      <div class="info-item">
        <strong>用户角色:</strong> {{ userRole }}
      </div>
      <div class="info-item">
        <strong>用户ID:</strong> {{ userId }}
      </div>
      <div class="info-item">
        <strong>用户名:</strong> {{ username }}
      </div>
      <div class="info-item">
        <strong>令牌是否过期:</strong> {{ isExpired ? '是' : '否' }}
      </div>
    </div>
    
    <div class="test-section">
      <h3>操作</h3>
      <el-button @click="refreshInfo">刷新信息</el-button>
      <el-button @click="clearToken">清除令牌</el-button>
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { parseJWT, getUserRole, getUserId, getUsername, isTokenExpired } from '../utils/jwt'

const router = useRouter()

const tokenExists = ref(false)
const tokenContent = ref('')
const parsedPayload = ref('')
const userRole = ref(null)
const userId = ref(null)
const username = ref('')
const isExpired = ref(false)

const refreshInfo = () => {
  const token = localStorage.getItem('token')
  tokenExists.value = !!token
  tokenContent.value = token || '无令牌'
  
  if (token) {
    const payload = parseJWT(token)
    parsedPayload.value = JSON.stringify(payload, null, 2)
    userRole.value = getUserRole(token)
    userId.value = getUserId(token)
    username.value = getUsername(token)
    isExpired.value = isTokenExpired(token)
  } else {
    parsedPayload.value = '无令牌'
    userRole.value = null
    userId.value = null
    username.value = ''
    isExpired.value = false
  }
}

const clearToken = () => {
  localStorage.removeItem('token')
  refreshInfo()
}

const goBack = () => {
  router.go(-1)
}

onMounted(() => {
  refreshInfo()
})
</script>

<style scoped>
.test-jwt-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.test-section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
}

.info-item {
  margin-bottom: 15px;
}

.info-item strong {
  display: inline-block;
  width: 120px;
  color: #333;
}

pre {
  background-color: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  white-space: pre-wrap;
  word-wrap: break-word;
}
</style>
