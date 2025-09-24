<template>
  <div class="tag-manager-container">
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
            返回
          </el-button>
          <h1 class="page-title">标签管理</h1>
          <p class="page-subtitle">创建和管理您的博客标签</p>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="showBatchDialog = true">
            <el-icon><Plus /></el-icon>
            批量添加
          </el-button>
        </div>
      </div>

      <!-- 标签创建区域 -->
      <div class="create-section">
        <div class="section-header">
          <h2>创建新标签</h2>
          <p>为您的博客文章添加分类标签</p>
        </div>

        <div class="create-form">
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            @submit.prevent="submitTag"
          >
            <div class="input-group">
              <div class="input-wrapper">
                <el-input
                  v-model="form.name"
                  placeholder="输入标签名称..."
                  size="large"
                  class="tag-input"
                  @keyup.enter="submitTag"
                  clearable
                >
                  <template #prefix>
                    <el-icon><PriceTag /></el-icon>
                  </template>
                </el-input>
              </div>
              <el-button
                type="primary"
                size="large"
                @click="submitTag"
                :loading="submitting"
                class="submit-button"
              >
                <el-icon><Plus /></el-icon>
                添加标签
              </el-button>
            </div>

            <!-- 标签预览 -->
            <div v-if="form.name.trim()" class="tag-preview">
              <span class="preview-label">预览：</span>
              <el-tag size="large" class="preview-tag">
                {{ form.name.trim() }}
              </el-tag>
            </div>
          </el-form>
        </div>

        <!-- 快速标签模板 -->
        <div class="quick-tags">
          <span class="quick-label">常用标签：</span>
          <el-tag
            v-for="tag in quickTags"
            :key="tag"
            @click="addQuickTag(tag)"
            class="quick-tag"
            effect="plain"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>

      <!-- 已有标签管理区域 -->
      <div class="manage-section">
        <div class="section-header">
          <div class="header-left">
            <h2>已有标签 ({{ filteredTags.length }})</h2>
            <p>管理您的所有标签</p>
          </div>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索标签..."
              size="default"
              class="search-input"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button
              v-if="selectedTags.length > 0"
              type="danger"
              @click="batchDelete"
              :loading="deleting"
            >
              <el-icon><Delete /></el-icon>
              删除选中 ({{ selectedTags.length }})
            </el-button>
          </div>
        </div>

        <!-- 标签列表 -->
        <div v-if="loading" class="loading-container">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在加载标签...</p>
        </div>

        <div v-else-if="filteredTags.length === 0" class="empty-container">
          <el-empty :description="searchKeyword ? '没有找到匹配的标签' : '还没有任何标签'" />
        </div>

        <div v-else class="tags-grid">
          <div
            v-for="tag in filteredTags"
            :key="tag.id"
            class="tag-item"
            :class="{ selected: selectedTags.includes(tag.id) }"
            @click="toggleTagSelection(tag.id)"
          >
            <div class="tag-content">
              <el-tag size="large" class="tag-display">
                {{ tag.name }}
              </el-tag>
              <div class="tag-info">
                <span class="tag-id">ID: {{ tag.id }}</span>
                <span class="tag-usage">使用次数: {{ tag.usageCount || 0 }}</span>
              </div>
            </div>
            <div class="tag-actions">
              <el-button
                type="danger"
                size="small"
                text
                @click.stop="deleteTag(tag.id)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 批量添加对话框 -->
    <el-dialog
      v-model="showBatchDialog"
      title="批量添加标签"
      width="500px"
    >
      <div class="batch-form">
        <p class="batch-tip">每行输入一个标签名称，系统会自动去重</p>
        <el-input
          v-model="batchTags"
          type="textarea"
          :rows="8"
          placeholder="请输入标签名称，每行一个&#10;例如：&#10;前端开发&#10;Vue.js&#10;JavaScript&#10;CSS"
          class="batch-textarea"
        />
        <div v-if="batchPreview.length > 0" class="batch-preview">
          <p class="preview-title">将要添加的标签 ({{ batchPreview.length }}个)：</p>
          <div class="preview-tags">
            <el-tag
              v-for="tag in batchPreview"
              :key="tag"
              class="preview-tag"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showBatchDialog = false">取消</el-button>
          <el-button
            type="primary"
            @click="submitBatchTags"
            :loading="batchSubmitting"
            :disabled="batchPreview.length === 0"
          >
            添加 {{ batchPreview.length }} 个标签
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>
  
<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Plus,
  PriceTag,
  Search,
  Delete,
  Loading
} from '@element-plus/icons-vue'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { addTag, listTag, deleteTags } from '@/api/tag'

// 类型定义
interface TagItem {
  id: number
  name: string
  usageCount?: number
}

const router = useRouter()

// 响应式数据
const formRef = ref()
const form = reactive({
  name: ''
})

const rules = {
  name: [
    { required: true, message: '请输入标签名', trigger: 'blur' },
    { min: 1, max: 20, message: '标签名长度应在1-20个字符之间', trigger: 'blur' }
  ]
}

const tags = ref<TagItem[]>([])
const loading = ref(false)
const submitting = ref(false)
const deleting = ref(false)
const searchKeyword = ref('')
const selectedTags = ref<number[]>([])

// 批量添加相关
const showBatchDialog = ref(false)
const batchTags = ref('')
const batchSubmitting = ref(false)

// 快速标签模板
const quickTags = [
  '前端开发', 'Vue.js', 'JavaScript', 'CSS', 'HTML',
  '后端开发', 'Java', 'Python', 'Node.js', 'Spring',
  '数据库', 'MySQL', 'Redis', '算法', '数据结构',
  '移动开发', 'React', 'Angular', 'TypeScript', '工具'
]

// 计算属性
const filteredTags = computed(() => {
  if (!searchKeyword.value) return tags.value
  return tags.value.filter(tag =>
    tag.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const batchPreview = computed(() => {
  if (!batchTags.value.trim()) return []
  const lines = batchTags.value.split('\n')
    .map(line => line.trim())
    .filter(line => line.length > 0)
  // 去重
  return [...new Set(lines)]
})

// 方法
const goBack = () => {
  router.go(-1)
}

const fetchTags = async () => {
  loading.value = true
  try {
    const response = await listTag()
    tags.value = response || []
  } catch (error) {
    ElMessage.error('获取标签列表失败')
    console.error('获取标签列表失败:', error)
    tags.value = []
  } finally {
    loading.value = false
  }
}

const submitTag = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('请输入标签名')
    return
  }

  // 检查是否已存在
  const existingTag = tags.value.find(tag =>
    tag.name.toLowerCase() === form.name.trim().toLowerCase()
  )
  if (existingTag) {
    ElMessage.warning('该标签已存在')
    return
  }

  submitting.value = true
  try {
    await addTag(form.name.trim())
    ElMessage.success('标签添加成功')
    form.name = ''
    await fetchTags() // 刷新标签列表
  } catch (err: any) {
    ElMessage.error(err.message || '添加标签失败')
  } finally {
    submitting.value = false
  }
}

const addQuickTag = (tagName: string) => {
  // 检查是否已存在
  const existingTag = tags.value.find(tag =>
    tag.name.toLowerCase() === tagName.toLowerCase()
  )
  if (existingTag) {
    ElMessage.warning('该标签已存在')
    return
  }

  form.name = tagName
  submitTag()
}

const toggleTagSelection = (tagId: number) => {
  const index = selectedTags.value.indexOf(tagId)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
  } else {
    selectedTags.value.push(tagId)
  }
}

const deleteTag = async (tagId: number) => {
  try {
    await ElMessageBox.confirm('确认删除这个标签吗？', '提示', {
      type: 'warning'
    })

    deleting.value = true
    await deleteTags([tagId])
    ElMessage.success('标签删除成功')
    await fetchTags()

    // 从选中列表中移除
    const index = selectedTags.value.indexOf(tagId)
    if (index > -1) {
      selectedTags.value.splice(index, 1)
    }
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '删除标签失败')
    }
  } finally {
    deleting.value = false
  }
}

const batchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确认删除选中的 ${selectedTags.value.length} 个标签吗？`,
      '批量删除',
      { type: 'warning' }
    )

    deleting.value = true
    await deleteTags(selectedTags.value)
    ElMessage.success(`成功删除 ${selectedTags.value.length} 个标签`)
    selectedTags.value = []
    await fetchTags()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '批量删除失败')
    }
  } finally {
    deleting.value = false
  }
}

const submitBatchTags = async () => {
  if (batchPreview.value.length === 0) return

  batchSubmitting.value = true
  let successCount = 0
  let errorCount = 0

  try {
    for (const tagName of batchPreview.value) {
      try {
        // 检查是否已存在
        const existingTag = tags.value.find(tag =>
          tag.name.toLowerCase() === tagName.toLowerCase()
        )
        if (!existingTag) {
          await addTag(tagName)
          successCount++
        }
      } catch (error) {
        errorCount++
        console.error(`添加标签 "${tagName}" 失败:`, error)
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功添加 ${successCount} 个标签`)
      await fetchTags()
    }
    if (errorCount > 0) {
      ElMessage.warning(`${errorCount} 个标签添加失败`)
    }

    showBatchDialog.value = false
    batchTags.value = ''
  } finally {
    batchSubmitting.value = false
  }
}

// 初始化
onMounted(() => {
  fetchTags()
})
</script>
  
<style scoped>
.tag-manager-container {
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

/* 创建区域 */
.create-section {
  background: white;
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
}

.section-header {
  margin-bottom: 25px;
}

.section-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.section-header p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.create-form {
  margin-bottom: 25px;
}

.input-group {
  display: flex;
  gap: 15px;
  align-items: flex-start;
  margin-bottom: 20px;
}

.input-wrapper {
  flex: 1;
}

.tag-input {
  font-size: 16px;
}

.submit-button {
  min-width: 120px;
  font-weight: 600;
}

.tag-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.preview-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.preview-tag {
  font-size: 14px;
}

.quick-tags {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
}

.quick-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  margin-right: 5px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-tag:hover {
  background-color: #409eff;
  color: white;
  transform: translateY(-1px);
}

/* 管理区域 */
.manage-section {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
}

.manage-section .section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 25px;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.search-input {
  width: 250px;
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

.tags-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.tag-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  background: #fafafa;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tag-item:hover {
  border-color: #409eff;
  background: #f0f8ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.tag-item.selected {
  border-color: #409eff;
  background: #e6f4ff;
}

.tag-content {
  flex: 1;
}

.tag-display {
  margin-bottom: 8px;
}

.tag-info {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #999;
}

.tag-actions {
  flex-shrink: 0;
}

/* 批量添加对话框 */
.batch-form {
  padding: 10px 0;
}

.batch-tip {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  padding: 10px;
  background: #f0f8ff;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.batch-textarea {
  margin-bottom: 20px;
}

.batch-preview {
  margin-top: 15px;
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 120px;
  overflow-y: auto;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 6px;
}

.preview-tags .preview-tag {
  font-size: 12px;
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

  .create-section,
  .manage-section {
    padding: 20px;
  }

  .input-group {
    flex-direction: column;
    gap: 10px;
  }

  .submit-button {
    width: 100%;
  }

  .manage-section .section-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }

  .header-actions {
    flex-direction: column;
    gap: 10px;
  }

  .search-input {
    width: 100%;
  }

  .tags-grid {
    grid-template-columns: 1fr;
  }

  .quick-tags {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .quick-label {
    margin-bottom: 5px;
  }
}

@media (max-width: 480px) {
  .tag-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .tag-actions {
    align-self: flex-end;
  }

  .tag-info {
    flex-direction: column;
    gap: 5px;
  }

  .quick-tags {
    padding: 15px;
  }

  .preview-tags {
    max-height: 80px;
  }
}
</style>
  