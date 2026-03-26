<template>
  <div class="records-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的识别记录</span>
          <el-button @click="loadRecords">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="时间范围">
          <el-select v-model="filterForm.timeRange" @change="loadRecords">
            <el-option label="最近 7 天" value="7" />
            <el-option label="最近 30 天" value="30" />
            <el-option label="全部" value="all" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="垃圾类型">
          <el-select v-model="filterForm.type" placeholder="全部" clearable @change="loadRecords">
            <el-option label="可回收物" value="可回收物" />
            <el-option label="厨余垃圾" value="厨余垃圾" />
            <el-option label="有害垃圾" value="有害垃圾" />
            <el-option label="其他垃圾" value="其他垃圾" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <!-- 记录列表 -->
      <el-table :data="records" v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <el-image
              :src="getImageUrl(row.imageUrl)"
              fit="cover"
              style="width: 80px; height: 80px;"
              :preview-src-list="[getImageUrl(row.imageUrl)]"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><picture-filled /></el-icon>
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="垃圾类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getType(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="suggestion" label="投放建议" min-width="200" show-overflow-tooltip />
        <el-table-column prop="pointsEarned" label="获得积分" width="100">
          <template #default="{ row }">
            <span style="color: #67C23A;">+{{ row.pointsEarned }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="recognitionTime" label="识别时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.recognitionTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDelete(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadRecords"
        @current-change="loadRecords"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecognitionRecords, deleteRecord } from '@/api/recognition'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, PictureFilled } from '@element-plus/icons-vue'

const loading = ref(false)
const records = ref([])

const filterForm = reactive({
  timeRange: '7',
  type: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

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

const getType = (type) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[type] || 'info'
}

const formatDate = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}

const loadRecords = async () => {
  loading.value = true

  try {
    const params = {
      page: pagination.page - 1, // 后端从 0 开始
      size: pagination.pageSize,
      timeRange: filterForm.timeRange !== 'all' ? parseInt(filterForm.timeRange) : undefined,
      type: filterForm.type || undefined
    }

    const res = await getRecognitionRecords(params)
    // 响应格式：{ code: 200, message: "success", data: { content: [...], totalElements: 0 } }
    const pageData = res.data || res
    records.value = pageData.content || []
    pagination.total = pageData.totalElements || 0
  } catch (error) {
    console.error('加载记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条识别记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteRecord(id)
    ElMessage.success('删除成功')
    loadRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped lang="scss">
.records-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .filter-form {
    margin-bottom: 20px;
  }

  .image-error {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 80px;
    height: 80px;
    color: #ccc;

    .el-icon {
      font-size: 32px;
    }
  }
}
</style>
