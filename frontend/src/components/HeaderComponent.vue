<script setup>
import { useRouter } from 'vue-router'
import { ref, onMounted, reactive } from 'vue'
import { logout, updatePwd } from '@/api/user'
import { getSuggestion } from '@/api/suggest'
import { ElMessage, ElMessageBox } from 'element-plus'
// ===== 變更點 1: 引入 Search 圖示 =====
import { ArrowDown, Search } from '@element-plus/icons-vue'

const router = useRouter()
const keyword = ref('')
const suggestions = ref([])
const currentSuggestion = ref('')
const isUserTyping = ref(false)

// 修改密码相关数据
const showPasswordDialog = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordLoading = ref(false)

// 获取推荐词
const fetchSuggestions = async () => {
  try {
    const data = await getSuggestion()
    suggestions.value = data || []
    selectRandomSuggestion()
  } catch (error) {
    console.error('获取推荐词失败:', error)
    suggestions.value = []
  }
}

// 选择推荐词算法：优先选择较长的词汇，引入随机性
const selectRandomSuggestion = () => {
  if (suggestions.value.length === 0) return

  // 过滤掉过短的词汇（少于2个字符）
  const validSuggestions = suggestions.value.filter(s => s && s.length >= 2)
  if (validSuggestions.length === 0) return

  // 按长度排序，较长的词汇权重更高
  const sortedSuggestions = [...validSuggestions].sort((a, b) => b.length - a.length)

  // 取前70%的较长词汇作为候选，但至少保证有3个候选（如果总数够的话）
  const candidateCount = Math.max(
    Math.min(3, sortedSuggestions.length),
    Math.floor(sortedSuggestions.length * 0.7)
  )
  const candidates = sortedSuggestions.slice(0, candidateCount)

  // 从候选词汇中随机选择，避免选择相同的词
  let selectedSuggestion
  do {
    const randomIndex = Math.floor(Math.random() * candidates.length)
    selectedSuggestion = candidates[randomIndex]
  } while (selectedSuggestion === currentSuggestion.value && candidates.length > 1)

  currentSuggestion.value = selectedSuggestion

  // 如果用户没有在输入，则显示推荐词
  if (!isUserTyping.value) {
    keyword.value = currentSuggestion.value
  }
}

const goSearch = () => {
  const searchKeyword = keyword.value.trim() || currentSuggestion.value
  if (!searchKeyword) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  router.push({
    path: '/search',
    query: {
      keyword: searchKeyword
    }
  })
}

// ... goToProfile, handleCommand, handleLogout 等函式保持不變 ...
const goToProfile = () => {
  router.push('/profile')
}

const goToNotification = () => {
  ElMessage.info('消息通知功能开发中...')
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      goToProfile()
      break
    case 'changePassword':
      showPasswordDialog.value = true
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = async () => {
  try {
    await logout()
    ElMessage.success('退出成功')
  } catch (error) {
    ElMessage.error('退出失败')
    console.error('退出失败:', error)
  }
}

// 处理用户输入
const handleInput = () => {
  isUserTyping.value = true
}

// 处理搜索框聚焦
const handleFocus = () => {
  // 如果搜索框中是推荐词，则选中全部文本，方便用户直接输入替换
  if (keyword.value === currentSuggestion.value) {
    // 使用 nextTick 确保 DOM 更新后再选中文本
    setTimeout(() => {
      const input = document.querySelector('.search-input input')
      if (input) {
        input.select()
      }
    }, 0)
  }
  isUserTyping.value = true
}

// 处理搜索框失焦
const handleBlur = () => {
  // 延迟处理，避免点击搜索按钮时立即触发
  setTimeout(() => {
    // 如果用户没有输入任何内容，则恢复推荐词
    if (!keyword.value.trim() && currentSuggestion.value) {
      keyword.value = currentSuggestion.value
      isUserTyping.value = false
    }
  }, 150)
}

// 定期更换推荐词（可选功能）
const startSuggestionRotation = () => {
  setInterval(() => {
    if (!isUserTyping.value && suggestions.value.length > 1) {
      selectRandomSuggestion()
    }
  }, 10000) // 每10秒更换一次推荐词
}

// 修改密码相关方法
const handlePasswordSubmit = async () => {
  // 表单验证
  if (!passwordForm.oldPassword.trim()) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (!passwordForm.newPassword.trim()) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (!passwordForm.confirmPassword.trim()) {
    ElMessage.warning('请确认新密码')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于6位')
    return
  }
  if (passwordForm.oldPassword === passwordForm.newPassword) {
    ElMessage.warning('新密码不能与原密码相同')
    return
  }

  passwordLoading.value = true
  try {
    await updatePwd(
      passwordForm.oldPassword,
      passwordForm.newPassword,
      passwordForm.confirmPassword
    )
    ElMessage.success('密码修改成功，请重新登录')

    // 清空表单
    resetPasswordForm()
    showPasswordDialog.value = false

    // 延迟跳转到登录页面
    setTimeout(() => {
      localStorage.removeItem('token')
      router.push('/login')
    }, 1500)

  } catch (error) {
    ElMessage.error(error.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

const handlePasswordCancel = () => {
  resetPasswordForm()
  showPasswordDialog.value = false
}

// 组件初始化
onMounted(async () => {
  await fetchSuggestions()
  startSuggestionRotation()
})
</script>

<template>
    <el-header class="header">
      <div class="header-left">
        <img src="@/assets/logo.png" alt="logo" class="logo" />
      </div>
      <div class="header-center">
        <router-link to="/home" class="header-link">首页</router-link>
      </div>
      <div class="header-center" id="popularBlog">
        <router-link to="/popularBlog" class="header-link">热门博客</router-link>
      </div>
      
      <div class="header-center">
        <el-input
          :placeholder="currentSuggestion ? `试试搜索: ${currentSuggestion}` : '搜索'"
          v-model="keyword"
          :class="[
            'search-input',
            {
              'suggestion-mode': !isUserTyping && keyword === currentSuggestion,
              'user-typing': isUserTyping
            }
          ]"
          @keyup.enter="goSearch"
          @input="handleInput"
          @focus="handleFocus"
          @blur="handleBlur"
          style="width: 300px;"
        >
          <template #suffix>
            <el-icon class="el-input__icon" @click="goSearch">
              <Search />
            </el-icon>
          </template>
        </el-input>
      </div>
      
      <div class="notification-center">
        <el-button type="primary" text @click="goToNotification">消息通知</el-button>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand" trigger="hover">
          <el-button type="primary">
            个人中心
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="changePassword">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="400px"
      :close-on-click-modal="false"
      @close="handlePasswordCancel"
    >
      <el-form :model="passwordForm" label-width="80px" class="password-form">
        <el-form-item label="原密码" required>
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入原密码"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item label="新密码" required>
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码（至少6位）"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item label="确认密码" required>
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
            clearable
            @keyup.enter="handlePasswordSubmit"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handlePasswordCancel">取消</el-button>
          <el-button
            type="primary"
            @click="handlePasswordSubmit"
            :loading="passwordLoading"
          >
            确认修改
          </el-button>
        </span>
      </template>
    </el-dialog>
</template>
  
<style scoped>
.header {
  position: fixed;         /* 固定在顶部 */
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  background-color: #fff;
  border-bottom: 1px solid #e1e1e1;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); /* 可选美化 */
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  height: 60px;
  width: auto;
  margin-right: 20px;
}

.header-center {
  display: flex;
  align-items: center;
}

.header-link {
  font-size: 15px;
  font-weight: bold;
  color: black;
  text-decoration: none;
  cursor: pointer;
  margin-right: 16px;
}

.header-link:hover {
  text-decoration: underline;
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
}

.notification-center {
  display: flex;
  align-items: center;
  margin: 0 20px;
}

.search-input .el-input__icon {
  cursor: pointer;
  transition: color 0.3s;
}

.search-input .el-input__icon:hover {
  color: var(--el-color-primary);
}

/* 推荐词样式 */
.search-input :deep(.el-input__wrapper) {
  transition: all 0.3s ease;
}

.search-input :deep(.el-input__inner) {
  transition: all 0.3s ease;
}

/* 当显示推荐词时的样式 */
.search-input.suggestion-mode :deep(.el-input__inner) {
  color: #999;
  font-style: italic;
}

/* 用户输入时的样式 */
.search-input.user-typing :deep(.el-input__inner) {
  color: #333;
  font-style: normal;
}

/* 搜索框聚焦时的动画效果 */
.search-input :deep(.el-input__wrapper:focus-within) {
  transform: scale(1.02);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

/* 修改密码对话框样式 */
.password-form {
  padding: 10px 0;
}

.password-form .el-form-item {
  margin-bottom: 20px;
}

.password-form .el-input {
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dialog-footer .el-button {
  min-width: 80px;
}

/* 密码输入框样式 */
.password-form :deep(.el-input__wrapper) {
  transition: border-color 0.3s ease;
}

.password-form :deep(.el-input__wrapper:focus-within) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 表单验证错误样式 */
.password-form :deep(.el-form-item__error) {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 5px;
}

/* 对话框标题样式 */
:deep(.el-dialog__header) {
  padding: 20px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

/* 对话框内容样式 */
:deep(.el-dialog__body) {
  padding: 20px;
}

/* 对话框底部样式 */
:deep(.el-dialog__footer) {
  padding: 10px 20px 20px 20px;
  border-top: 1px solid #f0f0f0;
}
</style>
