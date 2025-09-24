<template>
    <div class="header">
        <HeaderComponent />
    </div>
    <div class="content-container">
        <el-main class="el-main">
            <div class="blog-cards-container">
              <el-card class="blog-card" v-for="blog in paginatedBlogs" :key="blog.id" @click="viewBlogDetail(blog)" style="cursor: pointer;">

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
    </div>

</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listBlogByPopularity } from '@/api/blog'
import HeaderComponent from '@/components/HeaderComponent.vue'

interface BlogItem {
  id: number
  title: string
  content: string
  username: string
  createdAt: string
  likeCount: number
  viewCount: number
}

const blogs = ref<BlogItem[]>([])
const router = useRouter()
const loading = ref(false)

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

const viewBlogDetail = (blog: BlogItem) => {
  console.log(blog)
  router.push({
      name: 'BlogDetail',
      params: { id: blog.id }
  })
}
const fetchBlogsByPopularity = async () => {
  loading.value = true
  try {
    const response = await listBlogByPopularity()
    blogs.value = response
  } catch (error) {
    ElMessage.error('获取博客列表失败')
    console.error('获取博客列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 分页处理函数
const handlePageChange = (page: number) => {
  currentPage.value = page
  // 滚动到顶部以便用户看到新页面的内容
  document.querySelector('.el-main')?.scrollTo({ top: 0, behavior: 'smooth' })
}

function formatDate(isoString: string) {
  const d = new Date(isoString)
  // zh-CN 不显示 AM/PM，hour12: false 强制 24 小时制
  return d.toLocaleString('zh-CN', { hour12: false })
}
onMounted(fetchBlogsByPopularity)
</script>

<style scoped>
.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
  margin-top: 20px;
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

.content-container {
  min-width: 800px;
  min-height:400px;
  width: 90%;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
  background-color: #f8f9fa;
  min-height: 100vh;

}

.el-main {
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

.blog-footer {
    display: flex;
    justify-content: left;
    align-items: center;
    margin-top: 20px;
}
.blog-content p {
  display: -webkit-box;            /* 关键：多行 flex-box */
  -webkit-box-orient: vertical;    /* 垂直排列 */
  -webkit-line-clamp: 2;           /* 最多两行 */
  line-clamp: 2;                   /* 标准属性 */
  overflow: hidden;                /* 超出隐藏 */
  text-overflow: ellipsis;         /* 多余部分显示“…” */
}

.blog-footer {
    display: flex;
    justify-content: left;
    align-items: center;
    margin-top: 20px;
}
.blog-footer span {
    margin-right: 20px;
    font-size: 12px;
    color: #999;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}

:deep(.header #popularBlog .header-link) {
    color: #409eff;
}
</style>