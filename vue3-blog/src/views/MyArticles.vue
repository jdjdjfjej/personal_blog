<template>
  <div class="my-articles-container">
    <Header />
    <main class="main-content">
      <div class="container">
        <el-card class="articles-card">
          <template #header>
            <div class="card-header">
              <h2>我的文章</h2>
              <el-button type="primary" @click="goToWrite">
                <el-icon><Plus /></el-icon>写文章
              </el-button>
            </div>
          </template>

          <!-- 筛选 -->
          <div class="filter-bar">
            <el-select v-model="queryParams.reviewStatus" placeholder="审核状态" clearable @change="fetchArticles">
              <el-option label="待审核" value="PENDING" />
              <el-option label="已通过" value="APPROVED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
            <el-select v-model="queryParams.categoryId" placeholder="分类" clearable @change="fetchArticles">
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </div>

          <!-- 文章列表 -->
          <el-table v-loading="loading" :data="articles" style="width: 100%">
            <el-table-column label="封面" width="100">
              <template #default="{ row }">
                <el-image v-if="row.imgUrl" :src="row.imgUrl" fit="cover" class="article-cover"
                  :preview-src-list="[row.imgUrl]" preview-teleported />
                <span v-else class="no-cover">无封面</span>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="标题" min-width="200">
              <template #default="{ row }">
                <el-link type="primary" @click="goToArticle(row.id)">{{ row.title }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="categoryName" label="分类" width="120" />
            <el-table-column prop="viewCount" label="阅读" width="80" align="center" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.reviewStatus)">{{ row.reviewStatusDesc }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="150" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="goToEdit(row.id)">编辑</el-button>
                <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
              :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
              @size-change="fetchArticles" @current-change="fetchArticles" />
          </div>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyArticles, deleteArticle } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()

const loading = ref(false)
const articles = ref([])
const categories = ref([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  reviewStatus: '',
  categoryId: null
})

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) categories.value = res.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const res = await getMyArticles(queryParams)
    if (res.code === 200) {
      articles.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取文章失败:', error)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const goToWrite = () => router.push('/write')
const goToEdit = (id) => router.push(`/write/${id}`)
const goToArticle = (id) => router.push(`/article/${id}`)

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除文章"${row.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteArticle(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchArticles()
      }
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchCategories()
  fetchArticles()
})
</script>

<style scoped>
.my-articles-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.main-content {
  padding: 30px 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.articles-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.article-cover {
  width: 80px;
  height: 50px;
  border-radius: 4px;
}

.no-cover {
  color: #909399;
  font-size: 12px;
}
</style>
