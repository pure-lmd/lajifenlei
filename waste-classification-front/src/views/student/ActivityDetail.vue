<template>
  <div class="activity-detail-container">
    <el-card>
      <template #header>
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </template>
      
      <div v-loading="loading">
        <h1>{{ activity.title }}</h1>

        <!-- 活动海报图片 -->
        <div v-if="activity.posterImage" class="poster-image">
          <el-image 
            :src="activity.posterImage" 
            fit="contain"
            :preview-src-list="[activity.posterImage]"
          />
        </div>

        <div class="meta-info">
          <el-tag :type="getStatusType(activity.status)" size="large">
            {{ getStatusText(activity.status) }}
          </el-tag>
          <span><el-icon><Clock /></el-icon> {{ activity.time }}</span>
          <span><el-icon><Location /></el-icon> {{ activity.location }}</span>
        </div>
        
        <el-alert
          :title="'报名截止：' + activity.registrationDeadline"
          type="warning"
          :closable="false"
          style="margin: 20px 0;"
        />
        
        <el-descriptions :column="2" border style="margin: 20px 0;">
          <el-descriptions-item label="报名人数">
            {{ activity.registeredCount }} / {{ activity.maxParticipants }}
          </el-descriptions-item>
          <el-descriptions-item label="发布方">
            {{ activity.organizer }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider />
        
        <div class="content-body">
          <h3>活动内容</h3>
          <p v-html="activity.content"></p>
        </div>
        
        <div class="action-bar">
          <el-button 
            v-if="canRegister" 
            type="primary" 
            size="large" 
            @click="handleRegister"
            :disabled="registered || isFull"
          >
            {{ getRegisterButtonText() }}
          </el-button>
          
          <el-button 
            v-if="registered && canCancel" 
            type="danger" 
            size="large" 
            @click="handleCancel"
          >
            取消报名
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getActivityDetail, registerActivity, cancelRegistration } from '@/api/activity'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Clock, Location } from '@element-plus/icons-vue'

const route = useRoute()
const loading = ref(false)
const activity = ref({})
const registered = ref(false)

const canRegister = computed(() => {
  const status = activity.value.status
  return status === 'NOT_STARTED' || status === 'ONGOING' || status === 'not_started' || status === 'ongoing'
})

const isFull = computed(() => {
  return activity.value.registeredCount >= activity.value.maxParticipants
})

const canCancel = computed(() => {
  return canRegister.value && registered.value
})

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

const getRegisterButtonText = () => {
  if (registered.value) return '已报名'
  if (isFull.value) return '名额已满'
  return '立即报名'
}

const handleRegister = async () => {
  try {
    await registerActivity(route.params.id)
    ElMessage.success('报名成功')
    registered.value = true
    loadActivityDetail()
  } catch (error) {
    console.error('报名失败:', error)
  }
}

const handleCancel = async () => {
  try {
    await cancelRegistration(route.params.id)
    ElMessage.success('取消成功')
    registered.value = false
    loadActivityDetail()
  } catch (error) {
    console.error('取消失败:', error)
  }
}

const loadActivityDetail = async () => {
  loading.value = true

  try {
    const res = await getActivityDetail(route.params.id)
    activity.value = res.data || {}
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadActivityDetail()
})
</script>

<style scoped lang="scss">
.activity-detail-container {
  max-width: 900px;
  margin: 0 auto;

  h1 {
    font-size: 24px;
    color: #ffffff;
    margin-bottom: 15px;
    text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
  }

  .poster-image {
    margin: 20px 0;
    text-align: center;

    .el-image {
      max-width: 600px;
      width: 100%;
      height: auto;
      border-radius: 8px;
    }
  }

  .meta-info {
    display: flex;
    align-items: center;
    gap: 15px;
    color: #b0c0e0;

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
    color: #f0f5ff;

    h3 {
      color: #ffffff;
      text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
      margin-bottom: 10px;
    }

    p {
      color: #f0f5ff;
    }
  }

  .action-bar {
    margin-top: 30px;
    text-align: center;
  }
}
</style>
