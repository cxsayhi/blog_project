<template>
  <div class="draft-container">
    <HeaderComponent />

    <el-main class="draft-main">
      <div class="draft-header">
        <h2>我的草稿</h2>
        <el-button type="primary" @click="goToWrite">
          <el-icon><Edit /></el-icon>
          写新文章
        </el-button>
      </div>

      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <div v-else-if="drafts.length === 0" class="empty-container">
        <el-empty description="暂无草稿">
          <el-button type="primary" @click="goToWrite">开始写作</el-button>
        </el-empty>
      </div>

      <div v-else class="draft-list">
        <el-card
          v-for="draft in drafts"
          :key="draft.id"
          class="draft-card"
          shadow="hover"
        >
          <div class="draft-content">
            <div class="draft-info">
              <h3 class="draft-title" @click="viewDraftDetail(draft.id)">
                {{ draft.title || '无标题' }}
              </h3>
              <p class="draft-preview">
                {{ getContentPreview(draft.content) }}
              </p>
              <div class="draft-meta">
                <span class="draft-date">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(draft.createdAt) }}
                </span>
                <div class="draft-tags" v-if="draft.tags && draft.tags.length > 0">
                  <el-tag
                    v-for="tagId in draft.tags"
                    :key="tagId"
                    size="small"
                    class="tag-item"
                  >
                    {{ getTagName(tagId) }}
                  </el-tag>
                </div>
              </div>
            </div>
            <div class="draft-actions">
              <el-button
                type="danger"
                text
                size="small"
                @click="confirmDelete(draft)"
                :loading="deleteLoading[draft.id]"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete, Clock, Loading } from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { findDraftByUser, deleteDraft } from '@/api/draft'
import { getSelf } from '@/api/user'
import { listTag } from '@/api/tag'

const router = useRouter()

// 响应式数据
const drafts = ref([])
const loading = ref(true)
const deleteLoading = ref({})
const currentUser = ref(null)
const allTags = ref([])

// 获取当前用户信息
const fetchCurrentUser = async () => {
  try {
    currentUser.value = await getSelf()
  } catch (error) {
    console.error('获取当前用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 获取所有标签
const fetchTags = async () => {
  try {
    allTags.value = await listTag()
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

// 获取草稿列表
const fetchDrafts = async () => {
  if (!currentUser.value) return

  loading.value = true
  try {
    const draftList = await findDraftByUser(currentUser.value.id)
    drafts.value = draftList || []
  } catch (error) {
    console.error('获取草稿列表失败:', error)
    ElMessage.error('获取草稿列表失败')
  } finally {
    loading.value = false
  }
}

// 获取内容预览
const getContentPreview = (content) => {
  if (!content) return '暂无内容'
  // 移除markdown语法，只显示纯文本
  const plainText = content.replace(/[#*`_~\[\]()]/g, '').trim()
  return plainText.length > 100 ? plainText.substring(0, 100) + '...' : plainText
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 根据标签ID获取标签名称
const getTagName = (tagId) => {
  const tag = allTags.value.find(t => t.id === tagId)
  return tag ? tag.name : `标签${tagId}`
}

// 跳转到写文章页面
const goToWrite = () => {
  router.push('/write')
}

// 查看草稿详情
const viewDraftDetail = (draftId) => {
  router.push({ name: 'DraftDetail', params: { id: draftId } })
}

// 确认删除草稿
const confirmDelete = async (draft) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除草稿"${draft.title || '无标题'}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await deleteThisDraft(draft.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除操作失败:', error)
    }
  }
}

// 删除草稿
const deleteThisDraft = async (draftId) => {
  deleteLoading.value[draftId] = true
  try {
    await deleteDraft(draftId)
    ElMessage.success('草稿删除成功')
    // 重新获取草稿列表
    await fetchDrafts()
  } catch (error) {
    console.error('删除草稿失败:', error)
    ElMessage.error('删除草稿失败')
  } finally {
    deleteLoading.value[draftId] = false
  }
}

// 初始化
onMounted(async () => {
  await fetchCurrentUser()
  await fetchTags()
  await fetchDrafts()
})
</script>

<style scoped>
.draft-container {
  background-color: #f8f9fa;
  min-height: 100vh;
}

.draft-main {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
}

.draft-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.draft-header h2 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}

.loading-container .el-icon {
  font-size: 32px;
  margin-bottom: 16px;
}

.empty-container {
  padding: 40px 0;
}

.draft-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.draft-card {
  transition: all 0.3s ease;
}

.draft-card:hover {
  transform: translateY(-2px);
}

.draft-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.draft-info {
  flex: 1;
}

.draft-title {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  cursor: pointer;
  transition: color 0.3s ease;
}

.draft-title:hover {
  color: #409eff;
}

.draft-preview {
  margin: 0 0 16px 0;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.draft-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.draft-date {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}

.draft-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag-item {
  margin: 0;
}

.draft-actions {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .draft-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .draft-content {
    flex-direction: column;
    gap: 16px;
  }

  .draft-actions {
    align-self: flex-end;
  }
}
</style>