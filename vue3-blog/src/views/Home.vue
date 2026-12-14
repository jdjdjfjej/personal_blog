<template>
  <div class="home-container">
    <!-- 头部 -->
    <Header />

    <!-- Hero 区域 -->
    <section class="hero">
      <div class="hero-content">
        <h1 class="hero-title">探索知识的海洋</h1>
        <p class="hero-subtitle">记录生活，分享技术，与你一起成长</p>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-number">{{ totalArticleCount }}</span>
            <span class="stat-label">篇文章</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ categories.length }}</span>
            <span class="stat-label">个分类</span>
          </div>
        </div>
      </div>
      <div class="hero-decoration">
        <div class="floating-shape shape-1"></div>
        <div class="floating-shape shape-2"></div>
        <div class="floating-shape shape-3"></div>
      </div>
    </section>

    <!-- 主体内容 -->
    <main class="main-content">
      <div class="container">
        <!-- 分类导航 -->
        <aside class="sidebar">
          <div class="category-card">
            <div class="category-header">
              <h2 class="category-title">
                <span class="title-icon">📚</span>
                文章分类
              </h2>
            </div>
            <div class="category-list">
              <div 
                class="category-item"
                :class="{ active: activeCategory === 'all' }"
                @click="handleCategorySelect('all')"
              >
                <div class="category-icon">📖</div>
                <span class="category-name">全部文章</span>
                <span class="category-count">{{ totalArticleCount }}</span>
              </div>
              <div
                v-for="category in categories"
                :key="category.id"
                class="category-item"
                :class="{ active: activeCategory === category.id.toString() }"
                @click="handleCategorySelect(category.id.toString())"
              >
                <div class="category-icon">📁</div>
                <span class="category-name">{{ category.name }}</span>
                <span class="category-count">{{ category.articleCount }}</span>
              </div>
            </div>
          </div>
        </aside>

        <!-- 文章列表 -->
        <section class="content">
          <div v-loading="loading" class="article-list">
            <!-- 当前分类标题 -->
            <div class="list-header">
              <h2 class="list-title">{{ currentCategoryName }}</h2>
              <div class="list-info">
                <el-tag type="info" effect="plain" round>
                  共 {{ filteredArticles.length }} 篇
                </el-tag>
              </div>
            </div>

            <!-- 文章卡片 -->
            <div v-if="filteredArticles.length > 0" class="articles-grid">
              <article
                v-for="article in filteredArticles"
                :key="article.id"
                class="article-card"
                @click="goToArticle(article.id)"
              >
                <!-- 封面图片 -->
                <div class="card-cover" :class="{ 'no-cover': !article.imgUrl }">
                  <img v-if="article.imgUrl" :src="article.imgUrl" :alt="article.title" />
                  <div v-else class="cover-placeholder">
                    <span>{{ article.title[0] }}</span>
                  </div>
                  <div class="cover-overlay">
                    <el-tag size="small" effect="dark" round>{{ article.categoryName }}</el-tag>
                  </div>
                </div>
                
                <!-- 文章信息 -->
                <div class="card-content">
                  <h3 class="card-title">{{ article.title }}</h3>
                  <p class="card-summary">{{ article.summary || '暂无摘要' }}</p>
                  <div class="card-footer">
                    <div class="author-info">
                      <el-avatar :size="24">{{ article.authorName?.[0] }}</el-avatar>
                      <span class="author-name">{{ article.authorName }}</span>
                    </div>
                    <div class="card-stats">
                      <span class="stat"><el-icon><View /></el-icon>{{ article.viewCount }}</span>
                      <span class="stat"><el-icon><ChatDotRound /></el-icon>{{ article.commentCount || 0 }}</span>
                    </div>
                  </div>
                  <div class="card-date">
                    <el-icon><Clock /></el-icon>
                    {{ formatDate(article.publishTime) }}
                  </div>
                </div>
              </article>
            </div>

            <!-- 空状态 -->
            <div v-else class="empty-state">
              <div class="empty-icon">📭</div>
              <p class="empty-text">暂无文章</p>
              <p class="empty-hint">该分类下还没有文章，换个分类看看吧~</p>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-brand">
          <span class="footer-logo">✨ 个人博客</span>
          <p class="footer-desc">记录生活，分享技术</p>
        </div>
        <div class="footer-links">
          <a href="#">关于我们</a>
          <a href="#">联系方式</a>
          <a href="#">隐私政策</a>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 个人博客系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoriesWithArticles } from '@/api/category'
import { ElMessage } from 'element-plus'
import { View, ChatDotRound, Clock } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()

// 数据
const loading = ref(false)
const categories = ref([])
const allArticles = ref([])
const activeCategory = ref('all')

// 计算属性
const totalArticleCount = computed(() => allArticles.value.length)

const currentCategoryName = computed(() => {
  if (activeCategory.value === 'all') return '全部文章'
  const category = categories.value.find(c => c.id.toString() === activeCategory.value)
  return category ? category.name : '全部文章'
})

const filteredArticles = computed(() => {
  if (activeCategory.value === 'all') return allArticles.value
  const categoryId = parseInt(activeCategory.value)
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.articles : []
})

// 方法
const fetchData = async () => {
  loading.value = true
  try {
    const response = await getCategoriesWithArticles()
    if (response.code === 200) {
      categories.value = response.data
      allArticles.value = []
      categories.value.forEach(category => {
        if (category.articles?.length > 0) {
          allArticles.value.push(...category.articles)
        }
      })
      allArticles.value.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime))
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleCategorySelect = (index) => {
  activeCategory.value = index
}

const goToArticle = (id) => {
  router.push(`/article/${id}`)
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f8fafc;
}

/* Hero 区域 */
.hero {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 80px 20px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  color: white;
  margin: 0 0 16px 0;
  letter-spacing: 2px;
  text-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 40px 0;
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 60px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #667eea;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 4px;
}

.hero-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.floating-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 300px;
  height: 300px;
  background: #667eea;
  top: -100px;
  left: -100px;
}

.shape-2 {
  width: 200px;
  height: 200px;
  background: #764ba2;
  bottom: -50px;
  right: 10%;
  animation-delay: 2s;
}

.shape-3 {
  width: 150px;
  height: 150px;
  background: #fff;
  top: 20%;
  right: 5%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

/* 主体内容 */
.main-content {
  flex: 1;
  padding: 40px 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 30px;
  display: flex;
  gap: 40px;
}

/* 侧边栏 */
.sidebar {
  width: 280px;
  flex-shrink: 0;
}

.category-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 100px;
}

.category-header {
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.category-title {
  font-size: 18px;
  font-weight: 600;
  color: white;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 20px;
}

.category-list {
  padding: 12px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 4px;
}

.category-item:hover {
  background: #f8fafc;
}

.category-item.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.category-item.active .category-name {
  color: #667eea;
  font-weight: 600;
}

.category-icon {
  font-size: 18px;
}

.category-name {
  flex: 1;
  font-size: 14px;
  color: #334155;
}

.category-count {
  font-size: 12px;
  color: #94a3b8;
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 20px;
}

/* 内容区域 */
.content {
  flex: 1;
  min-width: 0;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.list-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

/* 文章网格 */
.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.article-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.12);
}

.card-cover {
  height: 180px;
  position: relative;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.article-card:hover .card-cover img {
  transform: scale(1.1);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-placeholder span {
  font-size: 48px;
  color: white;
  font-weight: 700;
}

.cover-overlay {
  position: absolute;
  top: 12px;
  left: 12px;
}

.card-content {
  padding: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin: 0 0 16px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-name {
  font-size: 13px;
  color: #64748b;
}

.card-stats {
  display: flex;
  gap: 12px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
}

.card-date {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
  margin-top: 12px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 20px;
  color: #334155;
  margin: 0 0 8px 0;
}

.empty-hint {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

/* 页脚 */
.footer {
  background: #1e293b;
  color: white;
  margin-top: auto;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 50px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-logo {
  font-size: 20px;
  font-weight: 600;
}

.footer-desc {
  font-size: 14px;
  color: #94a3b8;
  margin: 8px 0 0 0;
}

.footer-links {
  display: flex;
  gap: 30px;
}

.footer-links a {
  color: #94a3b8;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
}

.footer-bottom {
  border-top: 1px solid #334155;
  padding: 20px;
  text-align: center;
}

.footer-bottom p {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

/* 响应式 */
@media (max-width: 1024px) {
  .container {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
  }
  
  .category-card {
    position: static;
  }
  
  .hero-title {
    font-size: 36px;
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 50px 20px;
  }
  
  .hero-title {
    font-size: 28px;
  }
  
  .hero-stats {
    gap: 30px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .articles-grid {
    grid-template-columns: 1fr;
  }
  
  .footer-content {
    flex-direction: column;
    text-align: center;
    gap: 30px;
  }
}
</style>
