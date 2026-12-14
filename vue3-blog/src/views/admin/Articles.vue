<template>
  <div class="articles-page">
    <div class="page-header">
      <h2 class="page-title">文章管理</h2>
    </div>

    <el-card>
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
        <el-input v-model="queryParams.keyword" placeholder="搜索标题" clearable style="width: 200px"
          @keyup.enter="fetchArticles" @clear="fetchArticles" />
        <el-button type="primary" @click="fetchArticles">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="articles" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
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
        <el-table-column prop="authorName" label="作者" width="100" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="viewCount" label="阅读" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.reviewStatus)">{{ row.reviewStatusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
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
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryList } from '@/api/category'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const articles = ref([])
const categories = ref([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  reviewStatus: '',
  categoryId: null,
  keyword: ''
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
    const res = await request({
      url: '/articles/all',
      method: 'get',
      params: queryParams
    })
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

const goToArticle = (id) => {
  window.open(`/article/${id}`, '_blank')
}

onMounted(() => {
  fetchCategories()
  fetchArticles()
})
</script>

<style scoped>
.articles-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  color: #303133;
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
