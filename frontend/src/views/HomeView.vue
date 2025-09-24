<template>
  <div class="home-container">
    <div class="common-layout">
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <img src="../assets/logo.png" alt="logo" class="logo">
          </div>
          <div class="header-center">
            <router-link to="/home" class="header-link" style="color: #409eff;">首页</router-link>
          </div>
          <div class="header-center">
            <router-link to="/popularBlog" class="header-link">热门博客</router-link>
          </div>
          <div class="header-center">
            <el-input v-model="keyword" placeholder="搜索" class="search-input" @keyup.enter="goSearch" style="width: 300px;"
            >
    <template #suffix>
      <el-icon class="el-input__icon" @click="goSearch">
        <Search />
      </el-icon>
    </template>

            ></el-input>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="goToProfile">个人中心</el-button>
          </div>
        </el-header>
        <el-container class="main-container">
          <el-aside width="300px" class="aside">
            <div class="aside-header">
              <h3>功能导航</h3>
            </div>
            <el-menu
              class="aside-menu"
              :default-active="activeMenu"
              @select="handleSelect"
            >
              <el-menu-item index="write">
                <el-icon><Edit /></el-icon>
                <span>写文章</span>
              </el-menu-item>
              <el-menu-item index="addTag">
                <el-icon><Box /></el-icon>
                <span>添加标签</span>
              </el-menu-item>
              <el-menu-item index="drafts">
                <el-icon><Document /></el-icon>
                <span>草稿箱</span>
              </el-menu-item>
              <el-menu-item index="my-posts">
                <el-icon><Collection /></el-icon>
                <span>我的文章</span>
              </el-menu-item>
              
              <el-menu-item index="favorites">
                <el-icon><Star /></el-icon>
                <span>我的收藏</span>
              </el-menu-item>
              
              <el-menu-item index="following">
                <el-icon><User /></el-icon>
                <span>我的关注</span>
              </el-menu-item>

            </el-menu>
          </el-aside>
          <el-main class="el-main">
            <div class="blog-cards-container">

              <el-card class="blog-card" v-for="(blog, index) in paginatedBlogs" :key="blog.id" @click="viewBlogDetail(blog)" style="cursor: pointer;">

                <div class="blog-content">
                  <h3>{{ blog.title }}</h3>
                  <div class="blog-header">
                  <div class="author-name">{{ blog.username }}</div>
                  <div class="blog-date">{{ formatDate(blog.createdAt) }}</div>
                </div>
                  <p>{{ blog.content }}</p>
                </div>

              </el-card>
            </div>

            <!-- 分页组件 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="totalBlogs"
                layout="total, prev, pager, next, jumper"
                @current-change="handlePageChange"
                background
              />
            </div>
          </el-main>
        </el-container>

        <!-- Footer -->
        <el-footer class="footer">
          <div class="footer-content">
            <p>&copy; 2025 cxsayhi</p>
            <p>All rights reserved</p>
          </div>
        </el-footer>
      </el-container>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElButton, ElAvatar, ElCard, ElMessage } from 'element-plus'
import { Edit, Document, Collection, Star, User, Search } from '@element-plus/icons-vue'
import { listBlog } from '@/api/blog'

//Dummy data for blogs
// const blogs = ref([
//   { avatarUrl: 'https://randomuser.me/api/portraits/men/1.jpg', authorName: 'John Doe', title: 'Blog Title 1', content: 'This is some content for blog 1.' },
//   { avatarUrl: 'https://randomuser.me/api/portraits/women/1.jpg', authorName: 'Jane Doe', title: 'Blog Title 2', content: 'This is some content for blog 2.' },
//   { avatarUrl: 'https://randomuser.me/api/portraits/men/2.jpg', authorName: 'Mike Ross', title: 'Blog Title 3', content: 'This is some content for blog 3.' }
// ])
const blogs = ref([])
const loading = ref(false)
const keyword = ref('')

// 分页相关状态
const currentPage = ref(1)
const pageSize = ref(10)

// 计算属性
const totalBlogs = computed(() => blogs.value.length)

const paginatedBlogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return blogs.value.slice(start, end)
})

const fetchBlogs = async () => {
  loading.value = true
  try {
    const response = await listBlog()
    blogs.value = response
  } catch (error) {
    ElMessage.error('获取博客列表失败')
    console.error('获取博客列表失败:', error)
  } finally {
    loading.value = false
  }
}
const viewBlogDetail = (blog) => {
  console.log(blog)
  router.push({
      name: 'BlogDetail',
      params: { id: blog.id }
  })
}

// Router instance to navigate to the profile page
const router = useRouter()

const goToProfile = () => {
  router.push('/profile')
}
const goSearch = () => {
  // 如果关键字为空，则不执行任何操作或给出提示
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  // 跳转到 /search 页面，并把 keyword作为 query 参数传过去
  router.push({
    path: '/search',
    query: {
      keyword: keyword.value.trim()
    }
  })
}

// 分页处理函数
const handlePageChange = (page) => {
  currentPage.value = page
  // 滚动到顶部以便用户看到新页面的内容
  document.querySelector('.el-main').scrollTop = 0
}
// 菜单相关
const activeMenu = ref('write')

const handleSelect = (key) => {
  switch (key) {
    case 'write':
      router.push('/write')
      break
    case 'addTag':
      router.push('/addTag')
      break
    case 'drafts':
      router.push('/myDraft')
      break
    case 'my-posts':
      router.push('/myBlog')
      break
    case 'favorites':
      router.push('/likedBlog')
      break
    case 'following':
      router.push('/following')
      break
  }
}

function formatDate(isoString) {
  const d = new Date(isoString)
  // zh-CN 不显示 AM/PM，hour12: false 强制 24 小时制
  return d.toLocaleString('zh-CN', { hour12: false })
}

onMounted(fetchBlogs)
</script>

<style scoped>

/* 保持原有样式 */
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  height: 64px; /* 或你 header 实际高度 */
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #e1e1e1;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 添加侧边栏样式 */
.aside {
  background-color: #fff;
  border-right: 1px solid #e1e1e1;
  padding: 20px 0;
}

.aside-header {
  padding: 0 20px;
  margin-bottom: 20px;
}

.aside-header h3 {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.aside-menu {
  border-right: none;
}

.aside-menu :deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  padding: 0 20px;
}

.aside-menu :deep(.el-menu-item.is-active) {
  background-color: #ecf5ff;
  color: #409eff;
}

.aside-menu :deep(.el-menu-item:hover) {
  background-color: #f5f7fa;
}

.aside-menu :deep(.el-icon) {
  margin-right: 10px;
  font-size: 18px;
}

/* 保持其他原有样式 */
.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.logo {
  height: 60px;
  width: auto;
  margin-right: 20px;
}

.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: 'Arial', sans-serif;
  padding: 0;
  background-color: #f8f9fa;
}

.common-layout {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.search-input {
  margin-right: 20px;
}

.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
  margin-top: 20px;
  overflow-y: auto;
  max-height: 80vh;
}

.blog-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0px;
  background-color: #fff;
}

.blog-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
}

.blog-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  justify-content: space-between;
}

.avatar {
  margin-right: 10px;
}

.author-name {
  font-weight: bold;
}

.blog-content h3 {
  font-size: 18px;
  margin: 0 0 10px 0;
  color: #333;
}

.blog-content p {
  line-height: 1.5;
  color: #777;
  margin: 0;
}

.main-container {
  min-width: 800px;
  min-height: 400px;
  width: 90%;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
  flex: 1;
}

.el-main {
  margin-top: -20px;
  padding: 0 20px 20px 20px;
}

.header-link {
  font-size: 15px;
  font-weight: bold;
  color: black;
  text-decoration: none;
  cursor: pointer;
}

.header-link:hover {
  text-decoration: underline;
  color: #409eff;
}

.blog-date {
  font-size: 12px;
  color: #999;
}

@media (max-width: 800px) {
  .main-container {
    padding: 10px;
  }
  
  .blog-card {
    padding: 12px;
  }
}
.blog-content p {
  display: -webkit-box;            /* 关键：多行 flex-box */
  -webkit-box-orient: vertical;    /* 垂直排列 */
  -webkit-line-clamp: 2;           /* 最多两行 */
  line-clamp: 2;                   /* 标准属性 */
  overflow: hidden;                /* 超出隐藏 */
  text-overflow: ellipsis;         /* 多余部分显示“…” */
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}

/* 將原本的樣式放在這裡 */

/* ===== 新增樣式 Start ===== */
.search-input .el-input__icon {
  cursor: pointer;
  transition: color 0.3s;
}

.search-input .el-input__icon:hover {
  color: var(--el-color-primary);
}
/* ===== 新增樣式 End ===== */

/* Footer 样式 */
.footer {
  background-color: #2c3e50;
  color: #ecf0f1;
  text-align: center;
  padding: 0;
  margin-top: auto;
  border-top: 1px solid #34495e;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-content p {
  margin: 5px 0;
  font-size: 14px;
  line-height: 1.5;
}

.footer-content p:first-child {
  font-weight: 600;
  font-size: 16px;
}

.footer-content p:last-child {
  color: #bdc3c7;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer {
    padding: 15px 0;
  }

  .footer-content p {
    font-size: 12px;
  }

  .footer-content p:first-child {
    font-size: 14px;
  }
}
</style>