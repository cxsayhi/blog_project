<template>
  <div class="following-container">
    <HeaderComponent />

    <div class="content-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1>我的关注</h1>
        <p class="subtitle">查看您关注的所有用户</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <p>正在加载关注列表...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="followingList.length === 0" class="empty-container">
        <el-empty description="您还没有关注任何用户">
          <el-button type="primary" @click="goToHome">去首页看看</el-button>
        </el-empty>
      </div>

      <!-- 关注用户列表 -->
      <div v-else class="following-list">
        <div class="user-grid">
          <el-card
            class="user-card"
            v-for="user in followingList"
            :key="user.id"
            @click="goToUserHome(user.id)"
            style="cursor: pointer;"
          >
            <div class="user-info">
              <el-avatar
                :src="user.avatarUrl || defaultAvatar"
                :size="80"
                class="user-avatar"
              />
              <div class="user-details">
                <h3 class="username">{{ user.username }}</h3>
                <p class="user-email">{{ user.email }}</p>
                <p class="user-bio">{{ user.bio || '这个用户很懒，什么都没有留下...' }}</p>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { showFollowing } from '@/api/follower'

// 类型定义
type UserInfo = {
  id: number
  username: string
  email: string
  bio?: string
  avatarUrl?: string
}

const router = useRouter()

// 响应式数据
const followingList = ref<UserInfo[]>([])
const loading = ref(false)

// 默认头像
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 方法
const fetchFollowingList = async () => {
  loading.value = true
  try {
    const response = await showFollowing()
    followingList.value = response || []
  } catch (error) {
    ElMessage.error('获取关注列表失败')
    console.error('获取关注列表失败:', error)
    followingList.value = []
  } finally {
    loading.value = false
  }
}

const goToUserHome = (userId: number) => {
  router.push({ name: 'UserHome', params: { id: userId } })
}

const goToHome = () => {
  router.push('/home')
}

// 初始化
onMounted(fetchFollowingList)
</script>

<style scoped>
.following-container {
  min-height: 100vh;
  background-color: #f8f9fa;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
}

/* 页面标题样式 */
.page-header {
  text-align: center;
  margin-bottom: 40px;
  padding: 30px 0;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-header h1 {
  font-size: 32px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 空状态样式 */
.empty-container {
  padding: 40px 20px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 用户列表样式 */
.following-list {
  background-color: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

/* 用户卡片样式 */
.user-card {
  border: 1px solid #e1e8ed;
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.user-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-color: #409eff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
}

.user-avatar {
  flex-shrink: 0;
  border: 3px solid #f0f0f0;
}

.user-details {
  flex: 1;
  min-width: 0;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-email {
  font-size: 14px;
  color: #666;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-bio {
  font-size: 12px;
  color: #888;
  line-height: 1.4;
  margin: 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-container {
    padding: 10px;
  }

  .user-grid {
    grid-template-columns: 1fr;
  }

  .user-info {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }

  .page-header h1 {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .user-info {
    padding: 15px;
  }

  .user-avatar {
    width: 60px;
    height: 60px;
  }
}
</style>