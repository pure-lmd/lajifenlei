<template>
  <div class="activities-container">
    <el-card>
      <template #header>
        <span>活动列表</span>
      </template>
      
      <!-- 筛选 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部" clearable @change="loadActivities">
            <el-option label="未开始" value="not_started" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="ended" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <!-- 活动列表 -->
      <div v-loading="loading" class="activity-list">
        <div v-for="activity in activities" :key="activity.id" class="activity-item">
          <div class="activity-header">
            <div class="activity-title">{{ activity.title }}</div>
            <el-tag :type="getStatusType(activity.status)">
              {{ getStatusText(activity.status) }}
            </el-tag>
          </div>
          
          <div class="activity-info">
            <span><el-icon><Clock /></el-icon> {{ activity.time }}</span>
            <span><el-icon><Location /></el-icon> {{ activity.location }}</span>
            <span><el-icon><User /></el-icon> 已报名：{{ activity.registeredCount }}/{{ activity.maxParticipants }}</span>
          </div>
          
          <div class="activity-desc">{{ activity.description }}</div>
          
          <div class="activity-footer">
            <el-button type="primary" @click="$router.push(`/student/activity/${activity.id}`)">
              查看详情
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && activities.length === 0" description="暂无活动" />
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadActivities"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getActivities } from '@/api/activity'
import { Clock, Location, User } from '@element-plus/icons-vue'

const loading = ref(false)
const activities = ref([])
const filterStatus = ref('')

const pagination = {
  page: 1,
  pageSize: 10,
  total: 0
}

const getStatusType = (status) => {
  const typeMap = {
    'NOT_STARTED': 'info',
    'ONGOING': 'success',
    'FINISHED': 'danger',
    'CANCELLED': 'danger',
    'not_started': 'info',
    'ongoing': 'success',
    'ended': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'NOT_STARTED': '未开始',
    'ONGOING': '进行中',
    'FINISHED': '已结束',
    'CANCELLED': '已取消',
    'not_started': '未开始',
    'ongoing': '进行中',
    'ended': '已结束'
  }
  return textMap[status] || status
}

const loadActivities = async () => {
  loading.value = true

  try {
    const params = {
      page: pagination.page,
      limit: pagination.pageSize,
      status: filterStatus.value || undefined
    }

    const res = await getActivities(params)
    // 后端返回格式：{ code: 200, message: 'success', data: { activities: [...], total: X } }
    const data = res.data || res
    activities.value = data.activities || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载活动失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadActivities()
})
</script>

<style scoped lang="scss">
.activities-container {
  .filter-form {
    margin-bottom: 20px;
  }

  .activity-list {
    .activity-item {
      padding: 20px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .activity-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 15px;

        .activity-title {
          font-size: 18px;
          font-weight: bold;
          color: #ffffff;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }
      }

      .activity-info {
        display: flex;
        gap: 20px;
        color: #b0c0e0;
        font-size: 14px;
        margin-bottom: 15px;

        span {
          display: flex;
          align-items: center;

          .el-icon {
            margin-right: 4px;
          }
        }
      }

      .activity-desc {
        color: #f0f5ff;
        line-height: 1.6;
        margin-bottom: 15px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
    }
  }
}
</style>
