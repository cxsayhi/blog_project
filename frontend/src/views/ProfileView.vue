<template>
  <div class="profile-view-container">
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
          <div class="user-info-edit">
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
              <!-- 按钮 -->
          </div>
            <div class="action-section">
            <el-button
              type="primary"
              plain
              @click="openEditDialog"
              class="action-button"
            >
              修改个人信息
            </el-button>
            <el-button
              type="success"
              plain
              @click="goToCreatorCenter"
              class="action-button creator-button"
            >
              <el-icon><TrendCharts /></el-icon>
              创作中心
            </el-button>
          </div>
        </div>
          

          <!-- 操作按钮 -->

        </div>
      </div>
  
      <!-- 修改个人信息对话框 -->
      <el-dialog
        v-model="editDialogVisible"
        title="修改个人信息"
        width="400px"
      >
        <el-form :model="editForm" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="editForm.username" />
          </el-form-item>
          <el-form-item label="个人简介">
            <el-input
              type="textarea"
              :rows="4"
              v-model="editForm.bio"
            />
          </el-form-item>
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              action=""
              :before-upload="beforeAvatarUpload"
              :show-file-list="false"
              :on-change="handleAvatarChange"
            >
              <el-button type="primary">点击上传头像</el-button>
            </el-upload>
          </el-form-item>
        </el-form>
  
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="editDialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="submitEdit">保 存</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 我的博客列表 -->
      <div class="user-blogs-container">
        <div class="blogs-header">
          <h2>我的博客</h2>
        </div>

        <div v-if="loading" class="loading-container">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在加载博客...</p>
        </div>

        <div v-else-if="userBlogs.length === 0" class="empty-container">
          <el-empty description="您还没有发布任何博客" />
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
              <el-button type="danger" text @click.stop="confirmDelete(blog.id)">删除</el-button>
              <el-button type="warning" text @click.stop="openEditBlogDialog(blog)">编辑</el-button>
            </div>
          </el-card>
        </div>
      </div>
    </div>

    <!-- 编辑博客对话框 -->
    <el-dialog
      title="编辑博客"
      v-model="editBlogDialogVisible"
      width="600px"
    >
      <el-form :model="editBlogForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="editBlogForm.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            type="textarea"
            :rows="6"
            v-model="editBlogForm.content"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editBlogDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitBlogEdit">保 存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>
  
  <script setup lang="ts">
  import { ref, reactive, onMounted, computed } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Loading, TrendCharts } from '@element-plus/icons-vue'
  import { editUsername, editBio, editAvatar, getSelf } from '@/api/user'
  import { findMyBlog, deleteBlog as deleteBlogApi, editContent } from '@/api/blog'
  import { useRouter } from 'vue-router'
  import HeaderComponent from '@/components/HeaderComponent.vue'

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

  const editDialogVisible = ref(false)
  const editForm = reactive({
    username: '',
    bio: '',
    avatarUrl: '',
  })

  // 编辑博客对话框状态
  const editBlogDialogVisible = ref(false)
  const editBlogForm = reactive({ id: 0, title: '', content: '' })

  // 默认头像 - 使用更现代的默认头像
  const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default&backgroundColor=b6e3f4,c0aede,d1d4f9,ffd5dc,ffdfbf'
  // 备用默认头像（本地fallback）
  const fallbackAvatar = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTIwIiBoZWlnaHQ9IjEyMCIgdmlld0JveD0iMCAwIDEyMCAxMjAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIxMjAiIGhlaWdodD0iMTIwIiByeD0iNjAiIGZpbGw9IiNGNUY1RjUiLz4KPHN2ZyB4PSIzMCIgeT0iMzAiIHdpZHRoPSI2MCIgaGVpZ2h0PSI2MCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSIjOTk5Ij4KPHA+dGggZD0iTTEyIDJDMTMuMSAyIDE0IDIuOSAxNCA0QzE0IDUuMSAxMy4xIDYgMTIgNkMxMC45IDYgMTAgNS4xIDEwIDRDMTAgMi45IDEwLjkgMiAxMiAyWk0yMSAxOVYyMEgzVjE5QzMgMTYuMzMgOCAxNSAxMiAxNUMxNiAxNSAyMSAxNi4zMyAyMSAxOVpNMTIgN0MxNS4xNiA3IDE4IDkuODQgMTggMTNWMTRIMTVWMTNDMTUgMTEuMzQgMTMuNjYgMTAgMTIgMTBDMTAuMzQgMTAgOSAxMS4zNCA5IDEzVjE0SDZWMTNDNiA5Ljg0IDguODQgNyAxMiA3WiIvPgo8L3N2Zz4KPC9zdmc+'

  // 计算属性
  const totalLikes = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.likeCount, 0))
  const totalViews = computed(() => userBlogs.value.reduce((sum, blog) => sum + blog.viewCount, 0))
  
  const beforeAvatarUpload = (file: any) => {
    const isImage = file.type.startsWith('image/')
    if (!isImage) {
      ElMessage.error('只能上传图片')
    }
    return isImage
  }

  const handleAvatarChange = async (file: any) => {
    try {
      const response = await editAvatar(file.raw)
      user.value.avatarUrl = response.avatarUrl
      editForm.avatarUrl = response.avatarUrl
      ElMessage.success('头像上传成功')
    } catch (err) {
      ElMessage.error(err.message || '头像上传失败')
    }
  }
  
  const openEditDialog = () => {
    // 打开对话框时，将当前用户信息复制到编辑表单
    editForm.username = user.value.username
    editForm.bio = user.value.bio
    editForm.avatarUrl = user.value.avatarUrl
    editDialogVisible.value = true
  }
  
  const submitEdit = async () => {
    try {
      const { username, bio } = editForm
  
      if (username !== user.value.username) {
        await editUsername(username)
        user.value.username = username
      }
  
      if (bio !== user.value.bio) {
        await editBio(bio)
        user.value.bio = bio
      }
  
      ElMessage.success('个人信息更新成功')
      editDialogVisible.value = false
    } catch (err) {
      ElMessage.error(err.message || '更新失败')
    }
  }
  
  // 获取用户博客
  const fetchUserBlogs = async () => {
    loading.value = true
    try {
      const response = await findMyBlog()
      userBlogs.value = response || []
    } catch (error) {
      ElMessage.error('获取博客列表失败')
      console.error('获取博客列表失败:', error)
      userBlogs.value = []
    } finally {
      loading.value = false
    }
  }

  // 格式化日期
  const formatDate = (isoString: string): string => {
    const d = new Date(isoString)
    return d.toLocaleString('zh-CN', { hour12: false })
  }

  // 查看博客详情
  const viewBlogDetail = (blog: BlogItem) => {
    router.push({ name: 'BlogDetail', params: { id: blog.id } })
  }

  // 跳转到创作中心
  const goToCreatorCenter = () => {
    router.push('/creator-center')
  }

  // 头像加载失败处理
  const handleAvatarError = () => {
    console.warn('头像加载失败，使用备用头像')
    if (user.value.avatarUrl !== fallbackAvatar) {
      user.value.avatarUrl = fallbackAvatar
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
      userBlogs.value = userBlogs.value.filter(b => b.id !== blogId)
    } catch (err) {
      if (err !== 'cancel') {
        ElMessage.error('删除失败')
        console.error(err)
      }
    }
  }

  // 打开编辑博客对话框
  const openEditBlogDialog = (blog: BlogItem) => {
    editBlogForm.id = blog.id
    editBlogForm.title = blog.title
    editBlogForm.content = blog.content
    editBlogDialogVisible.value = true
  }

  // 提交博客编辑
  const submitBlogEdit = async () => {
    try {
      loading.value = true
      await editContent(editBlogForm.id, editBlogForm.title, editBlogForm.content)
      ElMessage.success('编辑成功')
      // 更新本地列表
      const idx = userBlogs.value.findIndex(b => b.id === editBlogForm.id)
      if (idx !== -1) {
        userBlogs.value[idx].title = editBlogForm.title
        userBlogs.value[idx].content = editBlogForm.content
      }
      editBlogDialogVisible.value = false
    } catch (err: any) {
      ElMessage.error(err.message || '编辑失败，请稍后重试')
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const fetchSelf = async () => {
    try {
      const res = await getSelf()
      user.value = res
      // 统一处理空头像的情况
      if (!user.value.avatarUrl || user.value.avatarUrl === null || user.value.avatarUrl === '') {
        user.value.avatarUrl = defaultAvatar
      }
    } catch (err: any) {
      ElMessage.error(err.message || '获取个人信息失败')
    }
  }

  // 初始化
  const initProfile = async () => {
    await fetchSelf()
    await fetchUserBlogs()
  }

  onMounted(initProfile)
  </script>

<style scoped>
.profile-view-container {
  min-height: 100vh;
  background-color: #f8f9fa;
}
.user-info-edit {
  display: flex;
  justify-content: space-between;
}
.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 90px;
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
.user-stats {
  margin-right: 30px;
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

/* 操作按钮样式 */
.action-section {
  margin-top: 20px;
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.action-button {
  min-width: 120px;
  max-width:160px;
  flex: 1;
  border: none;
}

.creator-button {
  border: none;
  font-weight: 600;
}

.creator-button:hover {
  background: linear-gradient(135deg, #5daf34, #7bc253);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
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
  font-weight: 600;
  color: #333;
  margin: 0;
}

.loading-container {
  text-align: center;
  padding: 50px 0;
  color: #666;
}

.loading-container .el-icon {
  font-size: 24px;
  margin-bottom: 10px;
}

.empty-container {
  text-align: center;
  padding: 50px 0;
}

.blog-cards-container {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  gap: 20px;
}

.blog-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s ease;
  background-color: #fff;
}

.blog-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-color: #409eff;
}

.blog-content {
  padding: 0;
}

.blog-content h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
  line-height: 1.4;
}

.blog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.blog-date {
  font-size: 12px;
  color: #999;
}

.blog-content p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
}

.blog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  border-top: 1px solid #f0f0f0;
  background-color: #fafafa;
}

.blog-footer span {
  font-size: 12px;
  color: #999;
  margin-right: 15px;
}

.blog-footer .el-button {
  margin-left: 8px;
}

/* 头像上传样式 */
.avatar-uploader {
  display: inline-block;
}
</style>
  