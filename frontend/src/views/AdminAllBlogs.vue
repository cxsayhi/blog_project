<template>
    <div>
      <div class="content-container">
        <el-main ref="scrollContainer" @scroll="handleScroll">
            <div class="header-link" @click="router.push('/admin')">
                <el-icon><ArrowLeftBold /></el-icon>
                返回管理员首页
            </div>
          <div class="blog-cards-container">
            <el-card
              v-for="blog in blogs"
              :key="blog.id"
              class="blog-card"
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
                <el-button type="danger" text @click.stop="confirmDelete(blog.id)" >删除</el-button>
                <el-button type="warning" text @click.stop="openEditDialog(blog)" >编辑</el-button>
              </div>
            </el-card>
          </div>

          <!-- 加载更多提示 -->
          <div v-if="isLoadingMore" class="loading-more">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载中...</span>
          </div>

          <!-- 没有更多数据提示 -->
          <div v-if="!hasMore && blogs.length > 0" class="no-more">
            没有更多数据了
          </div>
  
          <!-- 编辑对话框 -->
          <el-dialog
            title="编辑博客"
            v-model="editDialogVisible"
            width="600px"
          >
            <el-form :model="editForm" label-width="80px">
              <el-form-item label="标题">
                <el-input v-model="editForm.title" />
              </el-form-item>
              <el-form-item label="内容">
                <el-input
                  type="textarea"
                  :rows="6"
                  v-model="editForm.content"
                />
              </el-form-item>
            </el-form>
            <span slot="footer" class="dialog-footer">
              <el-button @click="editDialogVisible = false">取 消</el-button>
              <el-button type="primary" @click="submitEdit">保 存</el-button>
            </span>
          </el-dialog>
        </el-main>
      </div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Loading } from '@element-plus/icons-vue'
  import { editContent } from '@/api/blog'
  import { adminDeleteBlog as deleteBlogApi, getAllBlogsPaginated } from '@/api/admin'
  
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
  const blogs = ref<BlogItem[]>([])
  const loading = ref(false)

  // 分页相关状态
  const currentPage = ref(0)
  const pageSize = ref(10)
  const hasMore = ref(true)
  const isLoadingMore = ref(false)

  // 编辑对话框状态
  const editDialogVisible = ref(false)
  const editForm = reactive({ id: 0, title: '', content: '' })
  
  /**
   * 格式化日期
   */
  const formatDate = (isoString: string): string => {
    const d = new Date(isoString)
    return d.toLocaleString('zh-CN', { hour12: false })
  }
  
  const viewBlogDetail = (blog: BlogItem) => {
    router.push({ name: 'BlogDetail', params: { id: blog.id } })
  }
  
  // 初始加载博客
  const fetchAllBlog = async () => {
    loading.value = true
    try {
      const response = await getAllBlogsPaginated(0, pageSize.value)
      blogs.value = response.content || []
      currentPage.value = 0
      hasMore.value = response.content && response.content.length === pageSize.value
    } catch (err) {
      ElMessage.error('获取博客列表失败')
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  // 加载更多博客
  const loadMoreBlogs = async () => {
    if (isLoadingMore.value || !hasMore.value) return

    isLoadingMore.value = true
    try {
      const nextPage = currentPage.value + 1
      const response = await getAllBlogsPaginated(nextPage, pageSize.value)

      if (response.content && response.content.length > 0) {
        blogs.value.push(...response.content)
        currentPage.value = nextPage
        hasMore.value = response.content.length === pageSize.value
      } else {
        hasMore.value = false
      }
    } catch (err) {
      ElMessage.error('加载更多博客失败')
      console.error(err)
    } finally {
      isLoadingMore.value = false
    }
  }

  // 滚动事件处理
  const scrollContainer = ref<HTMLElement>()
  const handleScroll = () => {
    if (!scrollContainer.value) return

    const { scrollTop, scrollHeight, clientHeight } = scrollContainer.value
    // 当滚动到距离底部100px时开始加载更多
    if (scrollTop + clientHeight >= scrollHeight - 100) {
      loadMoreBlogs()
    }
  }
  
  // 删除博客
  const confirmDelete = async (blogId: number) => {
    try {
      await ElMessageBox.confirm('确认删除这篇文章吗？', '提示', {
        type: 'warning'
      })
      await deleteBlogApi(blogId)
      ElMessage.success('删除成功')
      blogs.value = blogs.value.filter(b => b.id !== blogId)
    } catch (err) {
      if (err !== 'cancel') {
        ElMessage.error('删除失败')
        console.error(err)
      }
    }
  }
  
  // 打开编辑对话框并填充数据
  const openEditDialog = (blog: BlogItem) => {
    editForm.id = blog.id
    editForm.title = blog.title
    editForm.content = blog.content
    editDialogVisible.value = true
  }
  
  // 提交编辑
  const submitEdit = async () => {
    try {
      loading.value = true
      await editContent(editForm.id, editForm.title, editForm.content)
      ElMessage.success('编辑成功')
      // 更新本地列表
      const idx = blogs.value.findIndex(b => b.id === editForm.id)
      if (idx !== -1) {
        blogs.value[idx].title = editForm.title
        blogs.value[idx].content = editForm.content
      }
      editDialogVisible.value = false
    } catch (err) {
      ElMessage.error(err.message || '编辑失败，请稍后重试')
      console.error(err)
    } finally {
      loading.value = false
    }
  }
  
  onMounted(fetchAllBlog)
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
  min-height: 100vh;
  background-color: #f8f9fa;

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

/* Infinite scroll 相关样式 */
.loading-more {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    color: #666;
    font-size: 14px;
}

.loading-more .el-icon {
    margin-right: 8px;
    font-size: 16px;
}

.no-more {
    text-align: center;
    padding: 20px;
    color: #999;
    font-size: 14px;
}

</style>