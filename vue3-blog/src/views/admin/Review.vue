<template>
  <div class="review-page">
    <div class="page-header">
      <h2 class="page-title">文章审核</h2>
    </div>

    <el-card>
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
            <el-link type="primary" @click="previewArticle(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="100" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="createTime" label="提交时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleReview(row, 'APPROVED')">通过</el-button>
            <el-button type="danger" size="small" @click="handleReview(row, 'REJECTED')">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && articles.length === 0" description="暂无待审核文章" />

      <!-- 分页 -->
      <div v-if="total > 0" class="pagination">
        <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
          :total="total" layout="total, prev, pager, next"
          @current-change="fetchArticles" />
      </div>
    </el-card>

    <!-- 预览对话框 -->
    <el-dialog v-model="previewVisible" :title="previewArticle?.title" width="800px">
      <div class="preview-content">
        <div class="preview-meta">
          <span>作者：{{ currentArticle?.authorName }}</span>
          <span>分类：{{ currentArticle?.categoryName }}</span>
          <span>时间：{{ formatDate(currentArticle?.createTime) }}</span>
        </div>
        <!-- 封面图片 -->
        <div v-if="currentArticle?.imgUrl" class="preview-cover">
          <img :src="currentArticle.imgUrl" :alt="currentArticle.title" />
        </div>
        <el-divider />
        <div class="preview-body" v-html="formatContent(currentArticle?.content)"></div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="success" @click="handleReview(currentArticle, 'APPROVED')">通过</el-button>
        <el-button type="danger" @click="handleReview(currentArticle, 'REJECTED')">拒绝</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝原因" width="500px">
      <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因（选填）" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const articles = ref([])
const total = ref(0)
const previewVisible = ref(false)
const rejectVisible = ref(false)
const currentArticle = ref(null)
const rejectReason = ref('')

const queryParams = reactive({
  page: 1,
  size: 10,
  reviewStatus: 'PENDING'
})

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

const previewArticle = (row) => {
  currentArticle.value = row
  previewVisible.value = true
}

const handleReview = async (row, status) => {
  currentArticle.value = row
  if (status === 'REJECTED') {
    rejectReason.value = ''
    rejectVisible.value = true
    return
  }
  await submitReview(row.id, status, '')
}

const confirmReject = async () => {
  await submitReview(currentArticle.value.id, 'REJECTED', rejectReason.value)
  rejectVisible.value = false
}

const submitReview = async (articleId, reviewStatus, rejectReason) => {
  submitting.value = true
  try {
    const res = await request({
      url: '/articles/review',
      method: 'post',
      data: { articleId, reviewStatus, rejectReason }
    })
    if (res.code === 200) {
      ElMessage.success(reviewStatus === 'APPROVED' ? '审核通过' : '已拒绝')
      previewVisible.value = false
      fetchArticles()
    }
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    submitting.value = false
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

onMounted(() => {
  fetchArticles()
})
</script>

<style scoped>
.review-page {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.preview-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
}

.preview-cover {
  margin: 15px 0;
  border-radius: 8px;
  overflow: hidden;
}

.preview-cover img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.preview-body {
  line-height: 1.8;
  color: #303133;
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
