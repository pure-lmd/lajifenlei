<template>
  <div class="record-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>识别记录管理</span>
        </div>
      </template>
      
      <!-- 筛�?-->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学生">
          <el-input v-model="studentName" placeholder="学号/姓名" clearable />
        </el-form-item>
        <el-form-item label="垃圾类型">
          <el-select v-model="wasteType" placeholder="全部" clearable>
            <el-option label="可回收物" value="可回收物" />
            <el-option label="厨余垃圾" value="厨余垃圾" />
            <el-option label="有害垃圾" value="有害垃圾" />
            <el-option label="其他垃圾" value="其他垃圾" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary">查询</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 记录列表 -->
      <el-table :data="records" v-loading="loading">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image :src="getImageUrl(row.imageUrl)" fit="cover" style="width: 60px; height: 60px;" />
          </template>
        </el-table-column>
        <el-table-column prop="type" label="垃圾类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getType(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pointsEarned" label="获得积分" width="80" />
        <el-table-column prop="recognitionTime" label="识别时间" width="180" />
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadRecords"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecognitionRecords } from '@/api/recognition'

const loading = ref(false)
const records = ref([])
const studentName = ref('')
const wasteType = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const getType = (type) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[type] || 'info'
}

// 构建图片完整 URL
const getImageUrl = (relativeUrl) => {
  if (!relativeUrl) return ''
  // 后端返回的 URL 已经包含 /api 前缀，直接使用
  // 检查是否已经包含 /api 前缀
  if (relativeUrl.startsWith('/api')) {
    return relativeUrl
  }
  return '/api' + relativeUrl
}

const loadRecords = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1,
      size: pagination.pageSize
    }
    // 调用管理员专�?API
    const res = await fetch('/api/recognition/records/all', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    const result = await res.json()
    // 后端 Page 对象返回的格式：{ content: [...], totalElements, ... }
    records.value = result.data?.content || []
    pagination.total = result.data?.totalElements || 0
  } catch (error) {
    console.error('加载记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped lang="scss">
.record-management-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .filter-form {
    margin-bottom: 20px;
  }
}
</style>
