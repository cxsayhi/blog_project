<template>
  <div class="draft-detail-container">
    <HeaderComponent />

    <el-main class="draft-detail-main">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <div v-else-if="!draft" class="error-container">
        <el-empty description="草稿不存在或已被删除">
          <el-button type="primary" @click="goBack">返回草稿列表</el-button>
        </el-empty>
      </div>

      <div v-else class="draft-content">
        <div class="draft-header">
          <div class="draft-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
          </div>
          <h1 class="draft-title">{{ draft.title || '无标题' }}</h1>
          <div class="draft-meta">
            <span class="draft-date">
              <el-icon><Clock /></el-icon>
              创建时间：{{ formatDate(draft.createdAt) }}
            </span>
            <div class="draft-tags" v-if="draft.tags && draft.tags.length > 0">
              <span class="tags-label">标签：</span>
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

        <el-divider />

        <div class="draft-body">
          <div class="content-preview">
            <h3>内容预览</h3>
            <div class="markdown-content">
              <v-md-preview :text="draft.content || '暂无内容'"></v-md-preview>
            </div>
          </div>
        </div>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Clock, Loading } from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { checkDraft } from '@/api/draft'
import { listTag } from '@/api/tag'

// ===== Markdown 预览相关 =====
import VMdPreview from '@kangc/v-md-editor/lib/preview';
import '@kangc/v-md-editor/lib/style/preview.css';
import githubTheme from '@kangc/v-md-editor/lib/theme/github.js';
import '@kangc/v-md-editor/lib/theme/style/github.css';
import Prism from 'prismjs';

// 配置 v-md-editor
VMdPreview.use(githubTheme, {
  Prism,
});

const router = useRouter()
const route = useRoute()

// 响应式数据
const draft = ref(null)
const loading = ref(true)
const allTags = ref([])

// 获取所有标签
const fetchTags = async () => {
  try {
    allTags.value = await listTag()
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

// 获取草稿详情
const fetchDraftDetail = async (draftId) => {
  loading.value = true
  try {
    const draftData = await checkDraft(draftId)
    draft.value = draftData
  } catch (error) {
    console.error('获取草稿详情失败:', error)
    ElMessage.error('获取草稿详情失败')
    draft.value = null
  } finally {
    loading.value = false
  }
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

// 返回草稿列表
const goBack = () => {
  router.push('/myDraft')
}

// 初始化
onMounted(async () => {
  const draftId = route.params.id
  if (draftId) {
    await fetchTags()
    await fetchDraftDetail(draftId)
  } else {
    ElMessage.error('草稿ID不存在')
    goBack()
  }
})
</script>

<style scoped>
.draft-detail-container {
  background-color: #f8f9fa;
  min-height: 100vh;
}

.draft-detail-main {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 80px;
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

.error-container {
  padding: 40px 0;
}

.draft-content {
  background-color: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.draft-header {
  margin-bottom: 20px;
}

.draft-actions {
  margin-bottom: 20px;
}

.draft-title {
  margin: 0 0 20px 0;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
}

.draft-meta {
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: #606266;
  font-size: 14px;
}

.draft-date {
  display: flex;
  align-items: center;
  gap: 6px;
}

.draft-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.tags-label {
  font-weight: 500;
}

.tag-item {
  margin: 0;
}

.draft-body {
  margin-top: 20px;
}

.content-preview h3 {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.markdown-content {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background-color: #fafafa;
  min-height: 200px;
}

/* Markdown 内容样式 */
.markdown-content :deep(.v-md-editor-preview) {
  background-color: transparent;
  padding: 0;
}

.markdown-content :deep(.v-md-editor-preview__wrapper) {
  padding: 0;
}

@media (max-width: 768px) {
  .draft-detail-main {
    padding: 10px;
  }

  .draft-content {
    padding: 20px;
  }

  .draft-title {
    font-size: 24px;
  }

  .draft-meta {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>