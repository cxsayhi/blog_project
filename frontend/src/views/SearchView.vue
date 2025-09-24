<template>
  <div class="search-container">
    <HeaderComponent />

    <div class="content-container">
      <div class="search-header">
        <h2>搜索结果</h2>
        <div class="search-info">
          <span class="search-keyword">关键词：{{ keyword }}</span>
          <span class="search-count" v-if="activeTab === 'blog'">
            找到 {{ totalBlogs }} 篇文章
          </span>
          <span class="search-count" v-else>
            找到 {{ totalUsers }} 个用户
          </span>
        </div>
      </div>

      <!-- 切换选项卡 -->
      <div class="tab-container">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="tab-container">
          <!-- 文章选项卡 -->
          <el-tab-pane label="文章" name="blog" class="passage">
            <div class="articles-container">
              <div v-if="loading" class="loading-container">
                <el-icon class="is-loading"><Loading /></el-icon>
                <p>正在搜索文章...</p>
              </div>

              <div v-else-if="paginatedBlogs.length === 0" class="empty-container">
                <el-empty description="没有找到相关文章" />
              </div>

              <div v-else class="blog-cards-container">
                <el-card
                  class="blog-card"
                  v-for="blog in paginatedBlogs"
                  :key="blog.id"
                  @click="viewBlogDetail(blog)"
                  style="cursor: pointer;"
                >
                  <div class="blog-content">
                    <h3>{{ blog.title }}</h3>
                    <div class="blog-header">
                      <div class="author-name">{{ blog.username }}</div>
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

              <!-- 文章分页 -->
              <div class="pagination-container" v-if="totalBlogs > pageSize">
                <el-pagination
                  v-model:current-page="currentBlogPage"
                  :page-size="pageSize"
                  :total="totalBlogs"
                  layout="total, prev, pager, next, jumper"
                  @current-change="handleBlogPageChange"
                  background
                />
              </div>
            </div>
          </el-tab-pane>

          <!-- 用户选项卡 -->
          <el-tab-pane label="用户" name="user">
            <div class="users-container">
              <div v-if="loading" class="loading-container">
                <el-icon class="is-loading"><Loading /></el-icon>
                <p>正在搜索用户...</p>
              </div>

              <div v-else-if="paginatedUsers.length === 0" class="empty-container">
                <el-empty description="没有找到相关用户" />
              </div>

              <div v-else class="user-cards-container">
                <el-card
                  class="user-card"
                  v-for="user in paginatedUsers"
                  :key="user.id"
                  @click="viewUserProfile(user)"
                  style="cursor: pointer;"
                >
                  <div class="user-content">
                    <el-avatar
                      :src="user.avatarUrl || defaultAvatar"
                      size="large"
                      class="user-avatar"
                    />
                    <div class="user-info">
                      <h3>{{ user.username }}</h3>
                      <p class="user-email">{{ user.email }}</p>
                      <p class="user-bio">{{ user.bio || '这个用户很懒，什么都没有留下...' }}</p>
                    </div>
                  </div>
                </el-card>
              </div>

              <!-- 用户分页 -->
              <div class="pagination-container" v-if="totalUsers > pageSize">
                <el-pagination
                  v-model:current-page="currentUserPage"
                  :page-size="pageSize"
                  :total="totalUsers"
                  layout="total, prev, pager, next, jumper"
                  @current-change="handleUserPageChange"
                  background
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>
  
<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { searchBlog } from '@/api/blog'
import { searchUser } from '@/api/user'
import HeaderComponent from '@/components/HeaderComponent.vue'

// 类型定义
type BlogItem = {
  id: number
  title: string
  content: string
  username: string
  createdAt: string
  likeCount: number
  viewCount: number
}

type UserItem = {
  id: number
  username: string
  email: string
  bio?: string
  avatarUrl?: string
}

const router = useRouter()
const route = useRoute()

// 响应式数据
const keyword = ref('')
const activeTab = ref('blog')
const pageSize = ref(10)

// 文章相关
const blogResults = ref<BlogItem[]>([])
const loading = ref(false)
const currentBlogPage = ref(1)

// 用户相关
const userResults = ref<UserItem[]>([])
const currentUserPage = ref(1)

// 默认头像
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 计算属性
const totalBlogs = computed(() => blogResults.value.length)
const totalUsers = computed(() => userResults.value.length)

const paginatedBlogs = computed(() => {
  const start = (currentBlogPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return blogResults.value.slice(start, end)
})

const paginatedUsers = computed(() => {
  const start = (currentUserPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return userResults.value.slice(start, end)
})

// 方法
const searchBlogs = async () => {
  if (!keyword.value.trim()) return

  loading.value = true
  try {
    const response = await searchBlog(keyword.value.trim())
    console.log('博客搜索响应:', response)
    console.log('博客响应类型:', typeof response)
    console.log('博客响应长度:', response?.length)

    // 过滤掉空的用户对象
    const filteredBlogs = response?.filter((blog: any) =>
      blog && (blog.content || blog.title || blog.id)
    ) || []
    blogResults.value = filteredBlogs
    currentBlogPage.value = 1
  } catch (error) {
    ElMessage.error('搜索文章失败')
    console.error('搜索文章失败:', error)
    blogResults.value = []
  } finally {
    loading.value = false
  }
}

const searchUsers = async () => {
  if (!keyword.value.trim()) return

  loading.value = true
  try {
    const response = await searchUser(keyword.value.trim())
    console.log('用户搜索响应:', response)
    console.log('响应类型:', typeof response)
    console.log('响应长度:', response?.length)

    // 过滤掉空的用户对象
    const filteredUsers = response?.filter((user: any) =>
      user && (user.username || user.email || user.id)
    ) || []

    userResults.value = filteredUsers
    currentUserPage.value = 1
    console.log('过滤后的用户:', filteredUsers)
  } catch (error) {
    ElMessage.error('搜索用户失败')
    console.error('搜索用户失败:', error)
    userResults.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tabName: string) => {
  activeTab.value = tabName
  if (tabName === 'blog' && blogResults.value.length === 0) {
    searchBlogs()
  } else if (tabName === 'user' && userResults.value.length === 0) {
    searchUsers()
  }
}

const handleBlogPageChange = (page: number) => {
  currentBlogPage.value = page
  // 滚动到顶部
  document.querySelector('.content-container')?.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleUserPageChange = (page: number) => {
  currentUserPage.value = page
  // 滚动到顶部
  document.querySelector('.content-container')?.scrollTo({ top: 0, behavior: 'smooth' })
}

const viewBlogDetail = (blog: BlogItem) => {
  router.push({ name: 'BlogDetail', params: { id: blog.id } })
}

const viewUserProfile = (user: UserItem) => {
  router.push({ name: 'UserHome', params: { id: user.id } })
}

const formatDate = (isoString: string): string => {
  const d = new Date(isoString)
  return d.toLocaleString('zh-CN', { hour12: false })
}

// 初始化搜索
const initSearch = () => {
  const searchKeyword = route.query.keyword as string
  if (searchKeyword) {
    keyword.value = searchKeyword
    // 默认先搜索文章
    searchBlogs()
  }
}

// 监听路由变化
watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword) {
    keyword.value = newKeyword as string
    // 重新搜索当前选中的标签页
    if (activeTab.value === 'blog') {
      searchBlogs()
    } else {
      searchUsers()
    }
  }
})

onMounted(initSearch)
</script>
  
<style scoped>
.search-container {
  min-height: 100vh;
  background-color: #f8f9fa;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
}

.search-header {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.search-header h2 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 24px;
}

.search-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.search-keyword {
  font-size: 16px;
  color: #666;
  font-weight: 500;
}

.search-count {
  font-size: 14px;
  color: #999;
}

.tab-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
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

/* 文章卡片样式 */
.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
  padding: 20px;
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.author-name {
  font-weight: 500;
  color: #409eff;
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

/* 用户卡片样式 */
.user-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  padding: 20px;
}

.user-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0px;
  background-color: #fff;
  transition: all 0.3s ease;
}

.user-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.user-content {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.user-avatar {
  flex-shrink: 0;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.user-email {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #666;
}

.user-bio {
  margin: 0;
  font-size: 13px;
  color: #999;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: 30px 20px;
  background-color: #fff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-container {
    padding: 10px;
  }

  .search-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .user-cards-container {
    grid-template-columns: 1fr;
  }

  .user-content {
    flex-direction: column;
    text-align: center;
  }

}
</style>