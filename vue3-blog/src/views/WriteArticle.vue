<template>
  <div class="write-container">
    <Header />
    <main class="main-content">
      <div class="container">
        <el-card class="write-card">
          <template #header>
            <div class="card-header">
              <h2>{{ isEdit ? '编辑文章' : '写文章' }}</h2>
            </div>
          </template>
          
          <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入文章标题" maxlength="100" show-word-limit />
            </el-form-item>
            
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="摘要" prop="summary">
              <el-input v-model="form.summary" type="textarea" :rows="3" 
                placeholder="请输入文章摘要（选填，不填则自动截取）" maxlength="200" show-word-limit />
            </el-form-item>
            
            <el-form-item label="内容" prop="content">
              <el-input v-model="form.content" type="textarea" :rows="15" 
                placeholder="请输入文章内容，支持 Markdown 格式" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">
                {{ isEdit ? '保存修改' : '发布文章' }}
              </el-button>
              <el-button @click="goBack">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createArticle, updateArticle, getArticleDetail } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { ElMessage } from 'element-plus'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const loading = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  categoryId: null,
  summary: '',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }]
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchArticle = async () => {
  if (!isEdit.value) return
  try {
    const res = await getArticleDetail(route.params.id)
    if (res.code === 200) {
      const article = res.data
      form.title = article.title
      form.categoryId = article.categoryId
      form.summary = article.summary
      form.content = article.content
    }
  } catch (error) {
    console.error('获取文章失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    let res
    if (isEdit.value) {
      res = await updateArticle(route.params.id, form)
    } else {
      res = await createArticle(form)
    }
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '发布成功，等待审核')
      router.push('/my-articles')
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    loading.value = false
  }
}

const goBack = () => router.back()

onMounted(() => {
  fetchCategories()
  fetchArticle()
})
</script>

<style scoped>
.write-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.main-content {
  padding: 30px 0;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

.write-card {
  border-radius: 8px;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}
</style>
