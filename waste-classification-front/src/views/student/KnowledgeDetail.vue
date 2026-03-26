<template>
  <div class="knowledge-detail-container">
    <el-card>
      <template #header>
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </template>
      
      <div v-loading="loading">
        <h1>{{ content.title }}</h1>

        <div class="meta-info">
          <el-tag :type="getCategoryType(content.category)">{{ content.category }}</el-tag>
          <span><el-icon><Clock /></el-icon> {{ formatDate(content.createTime) }}</span>
          <span><el-icon><View /></el-icon> {{ content.viewCount }} 次阅读</span>
        </div>
        
        <el-divider />
        
        <div class="content-body" v-html="content.content"></div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getKnowledgeContent } from '@/api/knowledge'
import { ArrowLeft, Clock, View } from '@element-plus/icons-vue'

const route = useRoute()
const loading = ref(false)
const content = ref({})

const getCategoryType = (category) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[category] || 'info'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return 'Invalid Date'
  return d.toLocaleString('zh-CN')
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getKnowledgeContent(route.params.id)
    content.value = res.data.content || {}
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
.knowledge-detail-container {
  max-width: 900px;
  margin: 0 auto;
  
  h1 {
    font-size: 24px;
    color: #303133;
    margin-bottom: 15px;
  }
  
  .meta-info {
    display: flex;
    align-items: center;
    gap: 15px;
    color: #606266;
    margin-bottom: 20px;
    
    span {
      display: flex;
      align-items: center;
      
      .el-icon {
        margin-right: 4px;
      }
    }
  }
  
  .content-body {
    line-height: 1.8;
    color: #303133;
  }
}
</style>
