<template>
    <div class="body-container">
      <HeaderComponent />
      <div class="blog-detail-container" v-if="blog">
        <h2 class="blog-title">{{ blog.title }}</h2>
        <div class="user-info">
          <p class="blog-author">
            作者：
            <span class="author-link" @click="goToUserHome()">{{ blog.username }}</span>
          </p>
          <p class="user-email">@{{ blog.email }}</p>
        </div>
        <div class="blog-tags-container">
            <el-tag v-for="tag in blogTags" :key="tag" type="primary">{{ tag.name }}</el-tag>
        </div>
        <div class="markdown-body">
             <v-md-preview :text="blog.content || ''"></v-md-preview>
        </div>
        <div class="time">
          <span>发布时间：{{ formatDate(blog.createdAt) }}</span>
        </div>
        <div class="blog-footer">
          <el-button type="primary" @click="likeBlog">
            <span>{{ isLiked ? '已赞' : '赞同' }}</span>
            <el-icon class="el-icon--right">
              <component :is="isLiked ? StarFilled : Star" />
            </el-icon>
          </el-button>
          <div class="info">
            <span>点赞数：{{ blog.likeCount }}</span>
            <span>浏览数：{{ blog.viewCount }}</span>
          </div>
        </div>

        <!-- 评论区 -->
        <div class="comments-section">
          <div class="comments-header">
            <h3>
              <el-icon><ChatDotRound /></el-icon>
              评论 ({{ comments.length }})
            </h3>
          </div>

          <!-- 发表评论 -->
          <div class="comment-form">
            <el-input
              v-model="newComment"
              type="textarea"
              :rows="3"
              placeholder="写下你的评论..."
              maxlength="500"
              show-word-limit
            />
            <div class="comment-form-actions">
              <el-button
                type="primary"
                @click="submitComment"
                :loading="commentLoading"
                :disabled="!newComment.trim()"
              >
                发表评论
              </el-button>
            </div>
          </div>

          <!-- 评论列表 -->
          <div class="comments-list">
            <div
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
            >
              <div class="comment-content">
                <div class="comment-header">
                  <span
                    class="comment-author clickable-username"
                    @click="goToUserProfile(comment.username, comment.user_id || comment.userId)"
                  >
                    {{ comment.username }}
                  </span>
                  <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                  <el-button
                    v-if="canDelete(comment)"
                    type="danger"
                    size="small"
                    text
                    @click="handleDeleteComment(comment.id)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                <div class="comment-text">{{ comment.content }}</div>

                <!-- 回复按钮和展开按钮 -->
                <div class="comment-actions">
                  <el-button
                    type="primary"
                    size="small"
                    text
                    @click="toggleReplies(comment.id)"
                  >
                    <el-icon>
                      <component :is="expandedComments.has(comment.id) ? ArrowUp : ArrowDown" />
                    </el-icon>
                    {{ expandedComments.has(comment.id) ? '收起回复' : '查看回复' }}
                    <span v-if="commentReplies[comment.id]">({{ commentReplies[comment.id].length }})</span>
                  </el-button>
                </div>

                <!-- 回复区域 -->
                <div v-if="expandedComments.has(comment.id)" class="replies-section">
                  <!-- 发表回复 -->
                  <div class="reply-form">
                    <el-input
                      v-model="replyContent[comment.id]"
                      type="textarea"
                      :rows="2"
                      :placeholder="`回复 ${comment.username}...`"
                      maxlength="300"
                      show-word-limit
                    />
                    <div class="reply-form-actions">
                      <el-button
                        type="primary"
                        size="small"
                        @click="submitReply(comment.id, comment.user_id || comment.userId)"
                        :loading="replyLoading[comment.id]"
                        :disabled="!replyContent[comment.id]?.trim()"
                      >
                        回复
                      </el-button>
                    </div>
                  </div>

                  <!-- 回复列表 -->
                  <div class="replies-list">
                    <div
                      v-for="reply in commentReplies[comment.id]"
                      :key="reply.id"
                      class="reply-item"
                    >
                      <div class="reply-header">
                        <span
                          class="reply-author clickable-username"
                          @click="goToUserProfile(reply.fromUsername, reply.from_user_id || reply.fromUserId)"
                        >
                          {{ reply.fromUsername }}
                        </span>
                        <span class="reply-to">回复</span>
                        <span
                          class="reply-target clickable-username"
                          @click="goToUserProfile(reply.toUsername, reply.to_user_id || reply.toUserId)"
                        >
                          {{ reply.toUsername }}
                        </span>
                        <span class="reply-time">{{ formatDate(reply.createdAt) }}</span>
                        <el-button
                          v-if="canDelete(reply)"
                          type="danger"
                          size="small"
                          text
                          @click="handleDeleteReply(reply.id, comment.id)"
                        >
                          <el-icon><Delete /></el-icon>
                        </el-button>
                      </div>
                      <div class="reply-text">{{ reply.content }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 空状态 -->
            <div v-if="comments.length === 0" class="empty-comments">
              <el-empty description="暂无评论，快来发表第一条评论吧！" />
            </div>
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
// 修正點 1: 從 vue-router 引入 useRouter
import { useRouter, useRoute } from 'vue-router'
import { checkBlog, showUsedTag as showUsedTagApi, addToBrowseHistory } from '@/api/blog'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { Star, StarFilled, ChatDotRound, ArrowDown, ArrowUp, Delete } from '@element-plus/icons-vue'
import { toggleLike, getLike, getSelf } from '@/api/user'
import { createComment, listComment, deleteComment } from '@/api/comment'
import { createReply, listReply, deleteReply } from '@/api/reply'
import { ElMessage } from 'element-plus'

// 1. 引入 v-md-preview 相關模組
import VMdPreview from '@kangc/v-md-editor/lib/preview';
import '@kangc/v-md-editor/lib/style/preview.css';
import githubTheme from '@kangc/v-md-editor/lib/theme/github.js';
import '@kangc/v-md-editor/lib/theme/style/github.css';

// 2. 引入程式碼高亮相關
import Prism from 'prismjs';
// 引入您博客中可能用到的語言，例如：
import 'prismjs/components/prism-json';
import 'prismjs/components/prism-java';
import 'prismjs/components/prism-javascript';

// 3. 設定 v-md-preview
VMdPreview.use(githubTheme, {
  Prism,
});

// 修正點 2: 初始化 router 和 route
const router = useRouter()
const route = useRoute()

const blog = ref(null)
const isLiked = ref(false)
const blogTags = ref([])

// 评论相关状态
const comments = ref([])
const newComment = ref('')
const commentLoading = ref(false)
const currentUser = ref(null)

// 回复相关状态
const replyContent = ref({}) // 存储每个评论的回复内容
const replyLoading = ref({}) // 存储每个评论的回复加载状态
const expandedComments = ref(new Set()) // 存储展开的评论ID
const commentReplies = ref({}) // 存储每个评论的回复列表

  
  function formatDate(isoString) {
    const d = new Date(isoString)
    return d.toLocaleString('zh-CN', { hour12: false })
  }

  // 获取当前用户信息
  const fetchCurrentUser = async () => {
    try {
      const userInfo = await getSelf()
      currentUser.value = userInfo
    } catch (error) {
      console.error('获取当前用户信息失败:', error)
    }
  }

  // 获取评论列表
  const fetchComments = async () => {
    if (!blog.value?.id) return
    try {
      const response = await listComment(blog.value.id)
      comments.value = response || []
    } catch (error) {
      console.error('获取评论失败:', error)
      ElMessage.error('获取评论失败')
    }
  }

  // 发表评论
  const submitComment = async () => {
    if (!newComment.value.trim()) {
      ElMessage.warning('请输入评论内容')
      return
    }

    if (!blog.value?.id) return

    commentLoading.value = true
    try {
      await createComment(blog.value.id, newComment.value.trim())
      newComment.value = ''
      ElMessage.success('评论发表成功')
      await fetchComments() // 重新获取评论列表
    } catch (error) {
      ElMessage.error(error.message || '发表评论失败')
      console.error('发表评论失败:', error)
    } finally {
      commentLoading.value = false
    }
  }

  // 删除评论
  const handleDeleteComment = async (commentId) => {
    try {
      await deleteComment(commentId)
      ElMessage.success('评论删除成功')
      await fetchComments() // 重新获取评论列表
    } catch (error) {
      ElMessage.error(error.message || '删除评论失败')
      console.error('删除评论失败:', error)
    }
  }

  // 获取回复列表
  const fetchReplies = async (commentId) => {
    try {
      const response = await listReply(commentId)
      commentReplies.value[commentId] = response || []
    } catch (error) {
      console.error('获取回复失败:', error)
      ElMessage.error('获取回复失败')
    }
  }

  // 切换回复展开状态
  const toggleReplies = async (commentId) => {
    if (expandedComments.value.has(commentId)) {
      expandedComments.value.delete(commentId)
    } else {
      expandedComments.value.add(commentId)
      // 如果还没有加载回复，则加载
      if (!commentReplies.value[commentId]) {
        await fetchReplies(commentId)
      }
    }
  }

  // 发表回复
  const submitReply = async (commentId, toUserId) => {
    const content = replyContent.value[commentId]
    if (!content?.trim()) {
      ElMessage.warning('请输入回复内容')
      return
    }

    replyLoading.value[commentId] = true
    try {
      await createReply(commentId, toUserId, content.trim())
      replyContent.value[commentId] = ''
      ElMessage.success('回复发表成功')
      await fetchReplies(commentId) // 重新获取回复列表
    } catch (error) {
      ElMessage.error(error.message || '发表回复失败')
      console.error('发表回复失败:', error)
    } finally {
      replyLoading.value[commentId] = false
    }
  }

  // 删除回复
  const handleDeleteReply = async (replyId, commentId) => {
    try {
      await deleteReply(replyId)
      ElMessage.success('回复删除成功')
      await fetchReplies(commentId) // 重新获取回复列表
    } catch (error) {
      ElMessage.error(error.message || '删除回复失败')
      console.error('删除回复失败:', error)
    }
  }

  // 判断是否可以删除评论/回复（仅博客发布者可删除）
  const canDelete = (item) => {
    // 获取博客作者ID
    const blogAuthorId = blog.value.userId
    // 只有博客发布者才能删除评论区下的评论和回复
    return currentUser.value && currentUser.value.id === blogAuthorId
  }

  // 跳转到用户主页
  const goToUserProfile = async (username, userId) => {
    // 如果有用户ID，直接跳转
    if (userId) {
      router.push({ name: 'UserHome', params: { id: userId } })
      return
    }

    // 如果没有用户ID，通过用户名搜索
    if (username) {
      try {
        const { searchUser } = await import('@/api/user')
        const users = await searchUser(username)
        const matchedUser = users.find(user => user.username === username)
        if (matchedUser) {
          router.push({ name: 'UserHome', params: { id: matchedUser.id } })
        } else {
          ElMessage.warning('未找到对应的用户')
        }
      } catch (error) {
        console.error('搜索用户失败:', error)
        ElMessage.error('无法跳转到用户主页')
      }
    }
  }

  const likeBlog = async () => {
    if (!blog.value) return
    try {
      await toggleLike(blog.value.id)
      isLiked.value = !isLiked.value
      blog.value.likeCount += isLiked.value ? 1 : -1
    } catch (err) {
      ElMessage.error(err.message || '点赞失败，请稍后重试')
      console.error(err)
    }
  }

  const goToUserHome = async () => {
    console.log('点击用户名')
    console.log('完整博客数据:', blog.value)

    // 尝试从博客数据中获取用户ID
    const userId = blog.value?.userId || blog.value?.authorId || blog.value?.createdBy || blog.value?.uid

    if (userId) {
      console.log('找到用户ID，跳转到用户主页:', userId)
      router.push({ name: 'UserHome', params: { id: userId } })
      return
    }

    // 如果没有直接的用户ID，尝试通过用户名搜索用户
    if (blog.value?.username) {
      try {
        console.log('通过用户名搜索用户:', blog.value.username)
        const { searchUser } = await import('@/api/user')
        const users = await searchUser(blog.value.username)
        console.log('搜索到的用户:', users)

        // 查找完全匹配的用户名
        const matchedUser = users.find(user => user.username === blog.value.username)
        if (matchedUser) {
          console.log('找到匹配用户，跳转到用户主页:', matchedUser.id)
          router.push({ name: 'UserHome', params: { id: matchedUser.id } })
        } else {
          ElMessage.warning('未找到对应的用户')
        }
      } catch (error) {
        console.error('搜索用户失败:', error)
        ElMessage.error('无法跳转到用户主页')
      }
    } else {
      ElMessage.warning('无法获取用户信息')
    }
  }
  
  onMounted(async () => {
    const id = route.params.id

    // 获取当前用户信息
    await fetchCurrentUser()

    // 获取博客信息
    blog.value = await checkBlog(id)
    blogTags.value = await showUsedTagApi(id)
    await addToBrowseHistory(id)

    try {
      isLiked.value = await getLike(id)
    } catch (err) {
      console.error('获取点赞状态失败', err)
    }

    // 获取评论列表
    await fetchComments()
  })
  </script>
  
  <style scoped>
  .body-container {
    background-color: #f8f9fa;
    min-height: 100vh;
    padding-top: 80px;
  }
  .blog-detail-container {
    width: 90%;
    max-width: 800px;
    margin: 20px auto;
    padding: 24px;
    background-color: #fff;
    border-radius: 10px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
  .blog-title {
    font-size: 28px;
    font-weight: 600;
    margin-bottom: 16px;
  }
  .user-info {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
    color: #606266;
  }

  .author-link {
    color: #409eff;
    cursor: pointer;
    font-weight: 500;
    transition: color 0.3s ease;
  }

  .author-link:hover {
    color: #66b1ff;
    text-decoration: underline;
  }
  .blog-content {
    font-size: 16px;
    line-height: 1.8;
    margin-bottom: 20px;
  }
  .time {
    font-size: 12px;
    color: #909399;
    text-align: right;
    margin-bottom: 20px;
  }
  .blog-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .info span {
    margin-left: 16px;
    font-size: 14px;
    color: #909399;
  }

  .blog-tags-container {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  /* 评论区样式 */
  .comments-section {
    margin-top: 40px;
    padding-top: 30px;
    border-top: 1px solid #e1e8ed;
  }

  .comments-header {
    margin-bottom: 20px;
  }

  .comments-header h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: 600;
    color: #333;
    margin: 0;
  }

  /* 评论表单样式 */
  .comment-form {
    margin-bottom: 30px;
    padding: 20px;
    background-color: #f8f9fa;
    border-radius: 8px;
  }

  .comment-form-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 12px;
  }

  /* 评论列表样式 */
  .comments-list {
    space-y: 20px;
  }

  .comment-item {
    padding: 20px;
    background-color: #fff;
    border: 1px solid #e1e8ed;
    border-radius: 8px;
    margin-bottom: 16px;
  }

  .comment-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
  }

  .comment-author {
    font-weight: 600;
    color: #409eff;
  }

  .clickable-username {
    cursor: pointer;
    transition: color 0.3s ease;
  }

  .clickable-username:hover {
    color: #66b1ff;
    text-decoration: underline;
  }

  .comment-time {
    font-size: 12px;
    color: #999;
  }

  .comment-text {
    line-height: 1.6;
    color: #333;
    margin-bottom: 12px;
  }

  .comment-actions {
    display: flex;
    gap: 12px;
  }

  /* 回复区域样式 */
  .replies-section {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #f0f0f0;
  }

  .reply-form {
    margin-bottom: 16px;
    padding: 12px;
    background-color: #f8f9fa;
    border-radius: 6px;
  }

  .reply-form-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 8px;
  }

  .replies-list {
    space-y: 12px;
  }

  .reply-item {
    padding: 12px;
    background-color: #f8f9fa;
    border-radius: 6px;
    margin-bottom: 8px;
  }

  .reply-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 12px;
  }

  .reply-author {
    font-weight: 600;
    color: #409eff;
  }

  .reply-to {
    color: #999;
  }

  .reply-target {
    font-weight: 600;
    color: #409eff;
  }

  .reply-time {
    color: #999;
  }

  .reply-text {
    line-height: 1.5;
    color: #333;
    font-size: 14px;
  }

  /* 空状态样式 */
  .empty-comments {
    padding: 40px 20px;
    text-align: center;
  }

  /* 响应式设计 */
  @media (max-width: 768px) {
    .comment-form,
    .comment-item {
      padding: 16px;
    }

    .reply-form,
    .reply-item {
      padding: 12px;
    }

    .comment-header,
    .reply-header {
      flex-wrap: wrap;
      gap: 8px;
    }
  }
    .markdown-body {
      box-sizing: border-box;
      width: 100;
    }
  </style>
  