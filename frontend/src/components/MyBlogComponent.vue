<template>
    <div>
      <div class="content-container">
        <el-main>
          <div class="blog-cards-container">
            <el-card
              v-for="blog in paginatedBlogs"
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
                <el-button type="danger" text @click.stop="confirmDelete(blog.id)">删除</el-button>
                <el-button type="warning" text @click.stop="openEditDialog(blog)">编辑</el-button>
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
  import { ref, reactive, onMounted, computed, watch } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { findMyBlog, findMyBlogByTimeAsc, findMyBlogByTimeDesc, deleteBlog as deleteBlogApi, editContent } from '@/api/blog'

  interface BlogItem {
    id: number
    title: string
    content: string
    username: string
    createdAt: string
    likeCount: number
    viewCount: number
  }

  // 定义props
  interface Props {
    sortOrder?: string
  }

  const props = withDefaults(defineProps<Props>(), {
    sortOrder: 'desc'
  })

  const router = useRouter()
  const blogs = ref<BlogItem[]>([])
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
  
  const fetchMyBlog = async () => {
    loading.value = true
    try {
      // 根据排序参数调用不同的API
      switch (props.sortOrder) {
        case 'asc':
          blogs.value = await findMyBlogByTimeAsc()
          break
        case 'desc':
          blogs.value = await findMyBlogByTimeDesc()
          break
        default:
          blogs.value = await findMyBlog()
      }
      // 重置到第一页
      currentPage.value = 1
    } catch (err) {
      ElMessage.error('获取博客列表失败')
      console.error(err)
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
  
  // 监听排序参数变化
  watch(() => props.sortOrder, () => {
    fetchMyBlog()
  })

  onMounted(fetchMyBlog)
  </script>

<style scoped>
.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
  margin-top: 20px;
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

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 20px 0;
}
.blog-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0px;
  background-color: #fff;
}
</style>