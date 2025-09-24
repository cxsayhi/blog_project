<template>
  <div class="creator-center-container">
    <HeaderComponent />

    <div class="content-container">
      <!-- 页面标题和导航 -->
      <div class="page-header">
        <div class="header-left">
          <el-button 
            type="text" 
            @click="goBack" 
            class="back-button"
          >
            <el-icon><ArrowLeft /></el-icon>
            返回个人主页
          </el-button>
          <h1 class="page-title">创作中心</h1>
          <p class="page-subtitle">数据洞察，助力创作</p>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToPublish">
            <el-icon><Edit /></el-icon>
            发布新文章
          </el-button>
        </div>
      </div>

      <!-- 概览统计卡片 -->
      <div class="overview-stats">
        <div class="stat-card">
          <div class="stat-icon articles-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ userBlogs.length }}</div>
            <div class="stat-label">发布文章</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon likes-icon">
            <el-icon><Star /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ totalLikes }}</div>
            <div class="stat-label">获得点赞</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon views-icon">
            <el-icon><View /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ totalViews }}</div>
            <div class="stat-label">总浏览量</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon avg-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ avgLikes }}</div>
            <div class="stat-label">平均点赞</div>
          </div>
        </div>
      </div>

      <!-- 数据统计图表 -->
      <BlogStatsLineChart :blog-data="blogStatsData" />

      <!-- 快速操作 -->
      <div class="quick-actions">
        <div class="actions-header">
          <h2>快速操作</h2>
        </div>
        <div class="actions-grid">
          <div class="action-item" @click="goToPublish">
            <div class="action-icon publish-icon">
              <el-icon><Edit /></el-icon>
            </div>
            <div class="action-content">
              <h3>发布文章</h3>
              <p>创作新的博客文章</p>
            </div>
          </div>
          <div class="action-item" @click="goToDrafts">
            <div class="action-icon draft-icon">
              <el-icon><DocumentCopy /></el-icon>
            </div>
            <div class="action-content">
              <h3>草稿箱</h3>
              <p>管理未发布的草稿</p>
            </div>
          </div>
          <div class="action-item" @click="goToProfile">
            <div class="action-icon profile-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="action-content">
              <h3>个人资料</h3>
              <p>编辑个人信息</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  Edit, 
  Document, 
  Star, 
  View, 
  TrendCharts, 
  DocumentCopy, 
  User 
} from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import BlogStatsLineChart from '@/components/BlogStatsLineChart.vue'
import { findMyBlog } from '@/api/blog'

// 类型定义
interface BlogItem {
  id: number
  title: string
  content: string
  username: string
  createdAt: string
  likeCount: number
  viewCount: number
}

const router = useRouter()

// 响应式数据
const userBlogs = ref<BlogItem[]>([])
const loading = ref(false)

// 计算属性
const totalLikes = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.likeCount, 0))
const totalViews = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.viewCount, 0))
const avgLikes = computed(() => {
  if (userBlogs.value.length === 0) return 0
  return Math.round(totalLikes.value / userBlogs.value.length)
})

// 为折线图组件准备数据
const blogStatsData = computed(() => {
  return userBlogs.value
    .slice(0, 10) // 最近10篇文章
    .map(blog => ({
      id: blog.id,
      title: blog.title,
      likes: blog.likeCount,
      views: blog.viewCount,
      createdAt: blog.createdAt
    }))
})

// 方法
const goBack = () => {
  router.push('/profile')
}

const goToPublish = () => {
  router.push('/write')
}

const goToDrafts = () => {
  router.push('/myDraft')
}

const goToProfile = () => {
  router.push('/profile')
}

// 获取用户博客数据
const fetchUserBlogs = async () => {
  loading.value = true
  try {
    const response = await findMyBlog()
    userBlogs.value = response || []
  } catch (error) {
    ElMessage.error('获取博客数据失败')
    console.error('获取博客数据失败:', error)
    userBlogs.value = []
  } finally {
    loading.value = false
  }
}

// 初始化
onMounted(() => {
  fetchUserBlogs()
})
</script>

<style scoped>
.creator-center-container {
  min-height: 100vh;
  background-color: #f8f9fa;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 90px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 30px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: white;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
}

.header-left {
  flex: 1;
}

.back-button {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 10px;
  padding: 0;
  font-size: 14px;
}

.back-button:hover {
  color: white;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  background: linear-gradient(45deg, #fff, #e0e7ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.header-right {
  flex-shrink: 0;
}

.header-right .el-button {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  backdrop-filter: blur(10px);
}

.header-right .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

/* 概览统计 */
.overview-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.articles-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.likes-icon {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.views-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.avg-icon {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

/* 快速操作 */
.quick-actions {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
}

.actions-header {
  margin-bottom: 25px;
}

.actions-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border-radius: 12px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.action-item:hover {
  background: #e9ecef;
  transform: translateY(-2px);
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.15);
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  flex-shrink: 0;
}

.publish-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.draft-icon {
  background: linear-gradient(135deg, #ffecd2, #fcb69f);
  color: #8b4513;
}

.profile-icon {
  background: linear-gradient(135deg, #a8edea, #fed6e3);
  color: #d63384;
}

.action-content {
  flex: 1;
}

.action-content h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.action-content p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-container {
    padding: 15px;
    padding-top: 90px;
  }

  .page-header {
    flex-direction: column;
    gap: 20px;
    padding: 20px;
  }

  .page-title {
    font-size: 28px;
  }

  .overview-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  .stat-card {
    padding: 20px;
  }

  .stat-number {
    font-size: 28px;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .overview-stats {
    grid-template-columns: 1fr;
  }

  .stat-card {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }

  .action-item {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }
}
</style>
