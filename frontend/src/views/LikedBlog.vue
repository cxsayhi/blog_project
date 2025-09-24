<template>
    <div class="header">
        <HeaderComponent />
    </div>
    <div class="content-container">
        <el-main class="el-main">
            <div class="blog-cards-container">
              <el-card class="blog-card" v-for="(blog, index) in blogs" :key="index" @click="viewBlogDetail(blog)" style="cursor: pointer;">
               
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
          </el-main>
    </div>

</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElButton, ElAvatar, ElCard, ElMessage } from 'element-plus'
import { Edit, Document, Collection, Star, User } from '@element-plus/icons-vue'
import { findLikedBlog} from '@/api/blog'
import HeaderComponent from '@/components/HeaderComponent.vue'
const blogs = ref([])
const router = useRouter()
const loading = ref(false)

const viewBlogDetail = (blog) => {
  console.log(blog)
  router.push({
      name: 'BlogDetail',
      params: { id: blog.id }
  })
}
const fetchLikedBlog = async () => {
  loading.value = true
  try {
    const response = await findLikedBlog()
    blogs.value = response
  } catch (error) {
    ElMessage.error('获取博客列表失败')
    console.error('获取博客列表失败:', error)
  } finally {
    loading.value = false
  }
}

function formatDate(isoString) {
  const d = new Date(isoString)
  // zh-CN 不显示 AM/PM，hour12: false 强制 24 小时制
  return d.toLocaleString('zh-CN', { hour12: false })
}
onMounted(fetchLikedBlog)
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
  padding: 15px;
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
  background-color: #f8f9fa;
  min-height: 100vh;
  padding-top:80px;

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

</style>