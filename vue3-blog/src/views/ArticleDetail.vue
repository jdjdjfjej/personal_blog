<template>
  <div class="article-detail-container">
    <Header />
    <main class="main-content">
      <div class="container">
        <div v-loading="loading" class="content">
          <article v-if="article" class="article">
            <div class="article-body">
              <header class="article-header">
                <el-tag effect="dark" round class="category-tag">{{ article.categoryName }}</el-tag>
                <h1 class="article-title">{{ article.title }}</h1>
                <div class="article-meta">
                  <div class="author-info">
                    <el-avatar :size="40">{{ article.authorName?.[0] }}</el-avatar>
                    <div class="author-details">
                      <span class="author-name">{{ article.authorName }}</span>
                      <span class="publish-time">发布于 {{ formatDate(article.publishTime) }}</span>
                    </div>
                  </div>
                  <div class="article-stats">
                    <span class="stat-item"><el-icon><View /></el-icon>{{ article.viewCount }} 阅读</span>
                    <span class="stat-item"><el-icon><ChatDotRound /></el-icon>{{ comments.length }} 评论</span>
                  </div>
                </div>
              </header>
              <div class="article-content" v-html="formatContent(article.content)"></div>
              <div class="article-footer">
                <div class="tags"><el-tag type="info" effect="plain" round>{{ article.categoryName }}</el-tag></div>
                <el-button @click="goBack" round><el-icon><ArrowLeft /></el-icon>返回列表</el-button>
              </div>
            </div>
          </article>
          <div v-if="article" class="comments-section">
            <div class="section-header">
              <h2 class="section-title">💬 评论区</h2>
              <el-tag effect="plain" round>{{ comments.length }} 条评论</el-tag>
            </div>
            <div class="comment-form">
              <div class="form-header">
                <el-avatar v-if="userStore.isLoggedIn" :size="40">{{ userStore.nickname?.[0] }}</el-avatar>
                <el-avatar v-else :size="40" icon="User" />
              </div>
              <div class="form-body">
                <el-input v-model="commentContent" type="textarea" :rows="3" :placeholder="userStore.isLoggedIn ? '写下你的评论...' : '请登录后发表评论'" :disabled="!userStore.isLoggedIn" class="comment-input" />
                <div class="form-actions">
                  <el-button v-if="userStore.isLoggedIn" type="primary" :loading="submitting" @click="submitComment" round>发表评论</el-button>
                  <el-button v-else type="primary" @click="goToLogin" round>登录后评论</el-button>
                </div>
              </div>
            </div>
            <div v-if="comments.length > 0" class="comments-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-avatar">
                  <el-avatar :src="comment.avatar" :size="44">{{ comment.nickname ? comment.nickname[0] : comment.username[0] }}</el-avatar>
                </div>
                <div class="comment-body">
                  <div class="comment-header">
                    <div class="comment-info">
                      <span class="comment-author">{{ comment.nickname || comment.username }}</span>
                      <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                    </div>
                    <el-button v-if="canDeleteComment(comment)" type="danger" text size="small" @click="handleDeleteComment(comment)"><el-icon><Delete /></el-icon>删除</el-button>
                  </div>
                  <p class="comment-text">{{ comment.content }}</p>
                </div>
              </div>
            </div>
            <div v-else class="empty-comments">
              <p class="empty-text">暂无评论</p>
              <p class="empty-hint">快来抢沙发吧~</p>
            </div>
          </div>
        </div>
      </div>
    </main>
    <footer class="footer"><p>© 2024 个人博客系统. All rights reserved.</p></footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getArticleDetail } from '@/api/article'
import { getCommentList, createComment, deleteComment } from '@/api/comment'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, ChatDotRound, ArrowLeft, Delete } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const article = ref(null)
const comments = ref([])
const commentContent = ref('')

const fetchData = async () => {
  loading.value = true
  try {
    const articleId = route.params.id
    const [articleRes, commentsRes] = await Promise.all([getArticleDetail(articleId), getCommentList(articleId)])
    if (articleRes.code === 200) article.value = articleRes.data
    if (commentsRes.code === 200) comments.value = commentsRes.data || []
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) { ElMessage.warning('请输入评论内容'); return }
  submitting.value = true
  try {
    const res = await createComment({ articleId: article.value.id, content: commentContent.value })
    if (res.code === 200) {
      ElMessage.success('评论成功')
      commentContent.value = ''
      const commentsRes = await getCommentList(article.value.id)
      if (commentsRes.code === 200) comments.value = commentsRes.data || []
    }
  } catch (error) { console.error('评论失败:', error) }
  finally { submitting.value = false }
}

const goToLogin = () => router.push('/login')
const goBack = () => router.push('/')
const canDeleteComment = (comment) => {
  if (!userStore.isLoggedIn) return false
  const currentUser = userStore.userInfo
  if (currentUser && currentUser.id === comment.userId) return true
  if (userStore.isAdmin) return true
  return false
}

const handleDeleteComment = (comment) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => {
    try {
      const res = await deleteComment(comment.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        const commentsRes = await getCommentList(article.value.id)
        if (commentsRes.code === 200) comments.value = commentsRes.data || []
      } else { ElMessage.error(res.msg || '删除失败') }
    } catch (error) { console.error('删除评论失败:', error); ElMessage.error('删除失败，请稍后重试') }
  }).catch(() => {})
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>').replace(/#{3}\s(.+)/g, '<h3>$1</h3>').replace(/#{2}\s(.+)/g, '<h2>$1</h2>').replace(/#{1}\s(.+)/g, '<h1>$1</h1>').replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>').replace(/\*(.+?)\*/g, '<em>$1</em>').replace(/```(.+?)```/gs, '<pre><code>$1</code></pre>')
}

onMounted(() => { fetchData() })
</script>

<style scoped>
.article-detail-container { min-height: 100vh; display: flex; flex-direction: column; background: #f8fafc; }
.main-content { flex: 1; padding: 40px 0; }
.container { max-width: 900px; margin: 0 auto; padding: 0 20px; }
.article { background: white; border-radius: 20px; overflow: hidden; margin-bottom: 30px; box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08); }
.article-body { padding: 40px; }
.article-header { margin-bottom: 30px; }
.category-tag { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; margin-bottom: 16px; }
.article-title { font-size: 36px; font-weight: 800; color: #1e293b; margin: 0 0 24px 0; line-height: 1.3; }
.article-meta { display: flex; justify-content: space-between; align-items: center; padding: 20px 0; border-top: 1px solid #f1f5f9; border-bottom: 1px solid #f1f5f9; }
.author-info { display: flex; align-items: center; gap: 12px; }
.author-details { display: flex; flex-direction: column; }
.author-name { font-weight: 600; color: #1e293b; font-size: 15px; }
.publish-time { font-size: 13px; color: #94a3b8; }
.article-stats { display: flex; gap: 20px; }
.stat-item { display: flex; align-items: center; gap: 6px; color: #64748b; font-size: 14px; }
.article-content { color: #334155; line-height: 1.9; font-size: 17px; }
.article-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 40px; padding-top: 30px; border-top: 1px solid #f1f5f9; }
.comments-section { background: white; border-radius: 20px; padding: 40px; box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08); }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.section-title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.comment-form { display: flex; gap: 16px; padding: 24px; background: #f8fafc; border-radius: 16px; margin-bottom: 30px; }
.form-body { flex: 1; }
.form-actions { margin-top: 12px; display: flex; justify-content: flex-end; }
.comments-list { display: flex; flex-direction: column; gap: 24px; }
.comment-item { display: flex; gap: 16px; padding: 24px; background: #f8fafc; border-radius: 16px; transition: all 0.3s; }
.comment-item:hover { background: #f1f5f9; }
.comment-body { flex: 1; }
.comment-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.comment-info { display: flex; flex-direction: column; gap: 4px; }
.comment-author { font-weight: 600; color: #1e293b; font-size: 15px; }
.comment-time { font-size: 13px; color: #94a3b8; }
.comment-text { color: #475569; line-height: 1.7; margin: 0; font-size: 15px; }
.empty-comments { text-align: center; padding: 60px 20px; }
.empty-text { font-size: 18px; color: #334155; margin: 0 0 8px 0; }
.empty-hint { font-size: 14px; color: #94a3b8; margin: 0; }
.footer { background: #1e293b; color: white; text-align: center; padding: 30px 0; margin-top: auto; }
.footer p { margin: 0; color: #64748b; font-size: 14px; }
@media (max-width: 768px) { .article-body { padding: 24px; } .article-title { font-size: 26px; } .article-meta { flex-direction: column; gap: 16px; align-items: flex-start; } .comments-section { padding: 24px; } .comment-form { flex-direction: column; } }
</style>
