<template>
  <div class="user-home-container">
    <HeaderComponent />

    <div class="content-container">
      <!-- 用户信息卡片 -->
      <div class="user-info-card">
        <div class="user-avatar-section">
          <el-avatar
            :src="user.avatarUrl || defaultAvatar"
            :size="120"
            class="user-avatar"
            @error="handleAvatarError"
          />
        </div>

        <div class="user-details">
          <h1 class="username">{{ user.username }}</h1>
          <p class="user-email">{{ user.email }}</p>
          <p class="user-bio">用户简介：{{ user.bio || '这个用户很懒，什么都没有留下...' }}</p>

          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-number">{{ userBlogs.length }}</span>
              <span class="stat-label">博客文章</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ totalLikes }}</span>
              <span class="stat-label">获得点赞</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ totalViews }}</span>
              <span class="stat-label">文章浏览</span>
            </div>
          </div>

          <!-- 关注按钮 -->
          <div class="follow-section" v-if="!isSelf">
            <el-button
              :type="isFollowing ? 'default' : 'primary'"
              :loading="followLoading"
              @click="handleFollow"
              class="follow-button"
            >
              {{ isFollowing ? '已关注' : '关注' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- 用户博客列表 -->
      <div class="user-blogs-container">
        <div class="blogs-header">
          <h2>{{ user.username }} 的博客</h2>
        </div>

        <div v-if="loading" class="loading-container">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在加载用户博客...</p>
        </div>

        <div v-else-if="userBlogs.length === 0" class="empty-container">
          <el-empty description="该用户还没有发布任何博客" />
        </div>

        <div v-else class="blog-cards-container">
          <el-card
            class="blog-card"
            v-for="blog in userBlogs"
            :key="blog.id"
            @click="viewBlogDetail(blog)"
            style="cursor: pointer;"
          >
            <div class="blog-content">
              <h3>{{ blog.title }}</h3>
              <div class="blog-header">
                <div class="blog-date">{{ formatDate(blog.createdAt) }}</div>
              </div>
              <p>{{ blog.content }}</p>
            </div>
            <div class="blog-footer">
              <span>点赞数：{{ blog.likeCount }}</span>
              <span>浏览数：{{ blog.viewCount }}</span>
            </div>
          </el-card>
        </div>

        <!-- 分页组件 -->
        <div class="pagination-container" v-if="totalBlogs > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="totalBlogs"
            layout="total, prev, pager, next, jumper"
            @current-change="handlePageChange"
            background
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { getUserById, getSelf } from '@/api/user'
import { getUserBlogs } from '@/api/blog'
import { toggleFollow, checkFollowStatus } from '@/api/follower'

// 类型定义
type UserInfo = {
  id: number
  username: string
  email: string
  bio?: string
  avatarUrl?: string
}

type BlogItem = {
  id: number
  title: string
  content: string
  username: string
  createdAt: string
  likeCount: number
  viewCount: number
}

const router = useRouter()
const route = useRoute()

// 响应式数据
const user = ref<UserInfo>({
  id: 0,
  username: '',
  email: '',
  bio: '',
  avatarUrl: ''
})

const userBlogs = ref<BlogItem[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalBlogs = ref(0)

// 关注相关状态
const isFollowing = ref(false)
const followLoading = ref(false)
const currentUser = ref<UserInfo | null>(null)

// 默认头像 - 使用更现代的默认头像
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default&backgroundColor=b6e3f4,c0aede,d1d4f9,ffd5dc,ffdfbf'
// 备用默认头像（本地fallback）
const fallbackAvatar = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTIwIiBoZWlnaHQ9IjEyMCIgdmlld0JveD0iMCAwIDEyMCAxMjAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIxMjAiIGhlaWdodD0iMTIwIiByeD0iNjAiIGZpbGw9IiNGNUY1RjUiLz4KPHN2ZyB4PSIzMCIgeT0iMzAiIHdpZHRoPSI2MCIgaGVpZ2h0PSI2MCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSIjOTk5Ij4KPHA+dGggZD0iTTEyIDJDMTMuMSAyIDE0IDIuOSAxNCA0QzE0IDUuMSAxMy4xIDYgMTIgNkMxMC45IDYgMTAgNS4xIDEwIDRDMTAgMi45IDEwLjkgMiAxMiAyWk0yMSAxOVYyMEgzVjE5QzMgMTYuMzMgOCAxNSAxMiAxNUMxNiAxNSAyMSAxNi4zMyAyMSAxOVpNMTIgN0MxNS4xNiA3IDE4IDkuODQgMTggMTNWMTRIMTVWMTNDMTUgMTEuMzQgMTMuNjYgMTAgMTIgMTBDMTAuMzQgMTAgOSAxMS4zNCA5IDEzVjE0SDZWMTNDNiA5Ljg0IDguODQgNyAxMiA3WiIvPgo8L3N2Zz4KPC9zdmc+'

// 计算属性
const totalLikes = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.likeCount, 0))
const totalViews = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.viewCount, 0))

// 方法
const fetchUserInfo = async (userId: number) => {
  try {
    const userInfo = await getUserById(userId)
    user.value = userInfo
    // 统一处理空头像的情况
    if (!user.value.avatarUrl || user.value.avatarUrl === null || user.value.avatarUrl === '') {
      user.value.avatarUrl = defaultAvatar
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
    console.error('获取用户信息失败:', error)
  }
}

const fetchUserBlogs = async (userId: number, page: number = 1) => {
  loading.value = true
  try {
    const response = await getUserBlogs(userId, page, pageSize.value)
    userBlogs.value = response || [] // 直接將 response (也就是博客陣列) 賦值
// 因為後端沒有返回總數，暫時可以用當前頁的長度作為總數，但這會導致分頁功能不準確
    totalBlogs.value = response.length
  } catch (error) {
    ElMessage.error('获取用户博客失败')
    console.error('获取用户博客失败:', error)
    userBlogs.value = []
    totalBlogs.value = 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  const userId = route.params.id as string
  if (userId) {
    fetchUserBlogs(parseInt(userId), page)
  }
  // 滚动到顶部
  document.querySelector('.content-container')?.scrollTo({ top: 0, behavior: 'smooth' })
}

const viewBlogDetail = (blog: BlogItem) => {
  router.push({ name: 'BlogDetail', params: { id: blog.id } })
}

const formatDate = (isoString: string): string => {
  const d = new Date(isoString)
  return d.toLocaleString('zh-CN', { hour12: false })
}

// 获取当前用户信息
const fetchCurrentUser = async () => {
  try {
    const userInfo = await getSelf()
    currentUser.value = userInfo
  } catch (error) {
    console.error('获取当前用户信息失败:', error)
  }
}

// 检查关注状态
const checkFollow = async (userId: number) => {
  try {
    const status = await checkFollowStatus(userId)
    isFollowing.value = status
  } catch (error) {
    console.error('检查关注状态失败:', error)
  }
}

// 头像加载失败处理
const handleAvatarError = () => {
  console.warn('头像加载失败，使用备用头像')
  if (user.value.avatarUrl !== fallbackAvatar) {
    user.value.avatarUrl = fallbackAvatar
  }
}

// 切换关注状态
const handleFollow = async () => {
  if (!user.value.id || followLoading.value) return

  // 不能关注自己
  if (currentUser.value && currentUser.value.id === user.value.id) {
    ElMessage.warning('不能关注自己')
    return
  }

  followLoading.value = true
  try {
    await toggleFollow(user.value.id)
    isFollowing.value = !isFollowing.value
    ElMessage.success(isFollowing.value ? '关注成功' : '取消关注成功')
  } catch (error) {
    ElMessage.error(error.message || '操作失败，请重试')
    console.error('关注操作失败:', error)
  } finally {
    followLoading.value = false
  }
}

// 判断是否为自己
const isSelf = computed(() => {
  return currentUser.value && currentUser.value.id === user.value.id
})

// 初始化
const initUserHome = async () => {
  const userId = route.params.id as string
  if (userId) {
    const userIdNum = parseInt(userId)
    currentPage.value = 1

    // 获取当前用户信息
    await fetchCurrentUser()

    // 获取目标用户信息和博客
    await fetchUserInfo(userIdNum)
    await fetchUserBlogs(userIdNum, 1)

    // 检查关注状态（如果不是自己）
    if (!isSelf.value) {
      await checkFollow(userIdNum)
    }
  }
}

// 监听路由变化
watch(() => route.params.id, async (newUserId) => {
  if (newUserId) {
    const userIdNum = parseInt(newUserId as string)
    currentPage.value = 1

    // 获取当前用户信息
    await fetchCurrentUser()

    // 获取目标用户信息和博客
    await fetchUserInfo(userIdNum)
    await fetchUserBlogs(userIdNum, 1)

    // 检查关注状态（如果不是自己）
    if (!isSelf.value) {
      await checkFollow(userIdNum)
    }
  }
})

onMounted(initUserHome)
</script>

<style scoped>
.user-home-container {
  min-height: 100vh;
  background-color: #f8f9fa;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top:90px;
}

/* 用户信息卡片样式 */
.user-info-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 30px;
}

.user-avatar-section {
  flex-shrink: 0;
}

.user-avatar {
  border: 4px solid #f0f0f0;
}

.user-details {
  flex: 1;
}

.username {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.user-email {
  font-size: 16px;
  color: #666;
  margin: 0 0 12px 0;
}

.user-bio {
  font-size: 14px;
  color: #888;
  line-height: 1.5;
  margin: 0 0 20px 0;
}

.user-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

/* 关注按钮样式 */
.follow-section {
  margin-top: 20px;
}

.follow-button {
  min-width: 100px;
}

/* 博客列表样式 */
.user-blogs-container {
  border-radius: 12px;
  padding: 30px;
}

.blogs-header {
  margin-bottom: 20px;
}

.blogs-header h2 {
  font-size: 24px;
  margin: 0;
  color: #333;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
}

.empty-container {
  padding: 40px 20px;
}

/* 博客卡片样式 */
.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.blog-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0px;
  background-color: #fff;
  transition: all 0.3s ease;
}

.blog-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.blog-content h3 {
  font-size: 18px;
  margin: 0 0 10px 0;
  color: #333;
  font-weight: 600;
}

.blog-header {
  margin-bottom: 10px;
}

.blog-date {
  font-size: 12px;
  color: #999;
}

.blog-content p {
  line-height: 1.6;
  color: #666;
  margin: 0 0 15px 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  overflow: hidden;
  text-overflow: ellipsis;
}

.blog-footer {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #999;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-container {
    padding: 10px;
  }

  .user-info-card {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }

  .blogs-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .user-stats {
    justify-content: center;
  }
}
</style>