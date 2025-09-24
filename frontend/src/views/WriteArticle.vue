<template>
  <div class="write-container">
    <HeaderComponent />

    <el-main class="write-main">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入文章标题"
          />
        </el-form-item>

        <el-form-item label="标签" prop="tags">
          <el-select
            v-model="form.tags"
            multiple
            filterable
            placeholder="选择标签"
          >
            <el-option
              v-for="tag in allTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <v-md-editor
            v-model="form.content"
            height="500px"
            placeholder="请在此处输入 Markdown 内容..."
          ></v-md-editor>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitArticle">
            发布
          </el-button>
          <el-button type="info" @click="saveToDraft" :loading="draftLoading">
            保存草稿
          </el-button>
        </el-form-item>
      </el-form>
    </el-main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import HeaderComponent from '@/components/HeaderComponent.vue'

// ===== 變更點 Start =====
// 1. 引入 v-md-editor 相關模組
import VMdEditor from '@kangc/v-md-editor/lib/base-editor';
import '@kangc/v-md-editor/lib/style/base-editor.css';
import githubTheme from '@kangc/v-md-editor/lib/theme/github.js';
import '@kangc/v-md-editor/lib/theme/style/github.css';
import Prism from 'prismjs';

// 2. 設定 v-md-editor
VMdEditor.use(githubTheme, {
  Prism,
});
// ===== 變更點 End =====

// 后端接口
import { publishBlog } from '@/api/blog'
import { listTag } from '@/api/tag'
import { saveDraft } from '@/api/draft'
import { getSelf } from '@/api/user'

// 表单引用
const formRef = ref(null)
// 表单数据 (無需變動)
const form = reactive({
  title: '',
  tags: [],
  content: '' // 現在這裡將會儲存 Markdown 文本
})
// 校验规则 (無需變動)
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}
// 标签列表
const allTags = ref([])
// 草稿相关状态
const draftLoading = ref(false)
const currentUser = ref(null)

// 获取当前用户信息
const fetchCurrentUser = async () => {
  try {
    currentUser.value = await getSelf()
  } catch (error) {
    console.error('获取当前用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 加载标签和用户信息
onMounted(async () => {
  try {
    allTags.value = await listTag()
    await fetchCurrentUser()
  } catch {
    ElMessage.error('初始化失败')
  }
})

const router = useRouter()

// 发布文章
const submitArticle = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    try {
      // publishBlog 會將 form.content (Markdown 文本) 發送到後端
      await publishBlog(form)
      ElMessage.success('发布成功')
      router.push('/home')
    } catch (err) {
      ElMessage.error(err.message || '发布失败')
    }
  })
}

// 保存草稿
const saveToDraft = async () => {
  if (!currentUser.value) {
    ElMessage.error('请先登录')
    return
  }

  // 检查是否有内容可以保存
  if (!form.title.trim() && !form.content.trim()) {
    ElMessage.warning('请输入标题或内容后再保存草稿')
    return
  }

  draftLoading.value = true
  try {
    const draftData = {
      userId: currentUser.value.id,
      title: form.title || '无标题',
      content: form.content,
      tags: form.tags
    }

    await saveDraft(draftData)
    ElMessage.success('草稿保存成功')
  } catch (err) {
    ElMessage.error(err.message || '保存草稿失败')
  } finally {
    draftLoading.value = false
  }
}
</script>

<style scoped>
.write-container {
  background-color: #f8f9fa;
  min-height: 100vh;
}
.write-main {
  width: 90%;
  margin: 20px auto;
  background-color: #fff;
  padding: 20px;
  padding-top: 80px;
  border-radius: 8px;
}
</style>