<template>
  <div class="category-detail-container">
    <!-- 头部 -->
    <Header />

    <!-- 主体内容 -->
    <main class="main-content">
      <div class="container">
        <div v-loading="loading" class="content">
          <!-- 分类信息 -->
          <div v-if="category" class="category-info">
            <h1 class="category-name">
              <el-icon><Folder /></el-icon>
              {{ category.name }}
            </h1>
            <p v-if="category.description" class="category-desc">
              {{ category.description }}
            </p>
            <el-tag type="info">共 {{ articles.length }} 篇文章</el-tag>
          </div>

          <!-- 文章列表 -->
          <div v-if="articles.length > 0" class="article-list">
            <el-card
              v-for="article in articles"
              :key="article.id"
              class="article-card"
              shadow="hover"
              @click="goToArticle(article.id)"
            >
              <div class="article-header">
                <h3 class="article-title">{{ article.title }}</h3>
              </div>
              <p class="article-summary">{{ article.summary }}</p>
              <div class="article-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ article.authorName }}
                </span>
                <span class="meta-item">
                  <el-icon><View /></el-icon>
                  {{ article.viewCount }}
                </span>
                <span class="meta-item">
                  <el-icon><ChatDotRound /></el-icon>
                  {{ article.commentCount }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(article.publishTime) }}
                </span>
              </div>
            </el-card>
          </div>

          <!-- 空状态 -->
          <el-empty
            v-else-if="!loading"
            description="该分类下暂无文章"
            :image-size="200"
          />
        </div>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <p>© 2024 个人博客系统. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getArticlesByCategoryId } from '@/api/category'
import { ElMessage } from 'element-plus'
import {
  Folder,
  User,
  View,
  ChatDotRound,
  Clock
} from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()

// 数据
const loading = ref(false)
const category = ref(null)
const articles = ref([])

// 方法
const fetchData = async () => {
  loading.value = true
  try {
    const categoryId = route.params.id
    const response = await getArticlesByCategoryId(categoryId)
    if (response.code === 200) {
      articles.value = response.data
      // 从第一篇文章中获取分类信息
      if (articles.value.length > 0) {
        category.value = {
          id: articles.value[0].categoryId,
          name: articles.value[0].categoryName
        }
      }
    } else {
      ElMessage.error(response.message || '获取数据失败')
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goHome = () => {
  router.push('/')
}

const goToArticle = (id) => {
  router.push(`/article/${id}`)
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 生命周期
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.category-detail-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

/* 主体内容 */
.main-content {
  flex: 1;
  padding: 30px 0;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

.content {
  min-height: 400px;
}

/* 分类信息 */
.category-info {
  background: white;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.category-name {
  font-size: 32px;
  margin: 0 0 15px 0;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-desc {
  color: #606266;
  margin: 0 0 15px 0;
  line-height: 1.6;
}

/* 文章列表 */
.article-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.article-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.article-header {
  margin-bottom: 12px;
}

.article-title {
  font-size: 20px;
  margin: 0;
  color: #303133;
  line-height: 1.4;
}

.article-summary {
  color: #606266;
  line-height: 1.6;
  margin: 0 0 15px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.article-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 页脚 */
.footer {
  background: #303133;
  color: white;
  text-align: center;
  padding: 30px 0;
  margin-top: 50px;
}

.footer p {
  margin: 0;
}
</style>
