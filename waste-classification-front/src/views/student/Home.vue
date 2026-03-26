<template>
  <div class="home-container">
    <!-- 欢迎横幅 -->
    <el-card class="welcome-banner">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>欢迎来到校园智能垃圾分类平台</h2>
          <p>让我们一起行动，为建设绿色校园贡献力量！</p>
        </div>
        <el-button type="primary" size="large" @click="$router.push('/student/recognition')">
          <el-icon><Picture /></el-icon>
          开始识别
        </el-button>
      </div>
    </el-card>
    
    <!-- 功能快捷入口 -->
    <el-row :gutter="20" class="quick-access">
      <el-col :span="6">
        <el-card class="access-card" shadow="hover" @click="$router.push('/student/recognition')">
          <el-icon class="access-icon"><Picture /></el-icon>
          <div class="access-title">垃圾识别</div>
          <div class="access-desc">AI 智能识别垃圾类型</div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="access-card" shadow="hover" @click="$router.push('/student/points')">
          <el-icon class="access-icon"><Coin /></el-icon>
          <div class="access-title">积分中心</div>
          <div class="access-desc">打卡答题赚积分</div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="access-card" shadow="hover" @click="$router.push('/student/mall')">
          <el-icon class="access-icon"><ShoppingCart /></el-icon>
          <div class="access-title">积分商城</div>
          <div class="access-desc">积分兑换好礼</div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="access-card" shadow="hover" @click="$router.push('/student/knowledge')">
          <el-icon class="access-icon"><Reading /></el-icon>
          <div class="access-title">分类知识</div>
          <div class="access-desc">学习垃圾分类知识</div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 数据统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">我的积分</div>
            <div class="stat-value">{{ pointsStore.balance }}</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">识别次数</div>
            <div class="stat-value">{{ stats.recognitionCount }}</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">参与活动</div>
            <div class="stat-value">{{ stats.activityCount }}</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">连续打卡</div>
            <div class="stat-value">{{ stats.checkInDays }}天</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 最新活动 -->
    <el-card class="activities-section">
      <template #header>
        <div class="card-header">
          <span>最新活动</span>
          <el-button text @click="$router.push('/student/activities')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="activities.length === 0" description="暂无活动" />
      
      <div v-else class="activity-list">
        <div v-for="activity in activities" :key="activity.id" class="activity-item">
          <div class="activity-info">
            <div class="activity-title">{{ activity.title }}</div>
            <div class="activity-meta">
              <span><el-icon><Clock /></el-icon> {{ activity.time }}</span>
              <span><el-icon><Location /></el-icon> {{ activity.location }}</span>
            </div>
          </div>
          <el-button type="primary" @click="$router.push(`/student/activity/${activity.id}`)">
            查看详情
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 分类知识推荐 -->
    <el-card class="knowledge-section">
      <template #header>
        <div class="card-header">
          <span>分类知识推荐</span>
          <el-button text @click="$router.push('/student/knowledge')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="knowledgeList.length === 0" description="暂无内容" />
      
      <div v-else class="knowledge-list">
        <div v-for="item in knowledgeList" :key="item.id" class="knowledge-item">
          <el-tag :type="getCategoryType(item.category)" size="small">
            {{ item.category }}
          </el-tag>
          <span class="knowledge-title" @click="$router.push(`/student/knowledge/${item.id}`)">
            {{ item.title }}
          </span>
          <span class="knowledge-views">
            <el-icon><View /></el-icon> {{ item.viewCount }}
          </span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { usePointsStore } from '@/stores/points'
import { getActivities } from '@/api/activity'
import { getKnowledgeContents } from '@/api/knowledge'
import { getRecognitionStats } from '@/api/recognition'
import { getPointsStats } from '@/api/points'
import { Picture, Coin, ShoppingCart, Reading, ArrowRight, Clock, Location, View } from '@element-plus/icons-vue'

const router = useRouter()
const pointsStore = usePointsStore()

const stats = reactive({
  recognitionCount: 0,
  activityCount: 0,
  checkInDays: 0
})

const activities = ref([])
const knowledgeList = ref([])

const getCategoryType = (category) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[category] || 'info'
}

// 加载数据
onMounted(async () => {
  // 加载积分余额
  try {
    const balanceRes = await import('@/api/points').then(m => m.getPointsBalance())
    pointsStore.setBalance(balanceRes.data)
  } catch (error) {
    console.error('获取积分失败:', error)
  }

  // 加载用户统计（识别次数、打卡天数）
  try {
    const [recognitionStats, pointsStats] = await Promise.all([
      getRecognitionStats(),
      getPointsStats()
    ])
    stats.recognitionCount = recognitionStats.data?.recognitionCount || 0
    stats.checkInDays = pointsStats.data?.checkInDays || 0
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }

  // 加载最新活动
  try {
    // 获取所有活动，然后取前 3 个
    const activitiesRes = await getActivities({ page: 1, limit: 3 })
    const data = activitiesRes.data || activitiesRes
    activities.value = data.activities || []
  } catch (error) {
    console.error('获取活动失败:', error)
  }

  // 加载知识推荐
  try {
    const knowledgeRes = await getKnowledgeContents({ page: 1, limit: 5 })
    const data = knowledgeRes.data || knowledgeRes
    knowledgeList.value = data.contents || data || []
  } catch (error) {
    console.error('获取知识失败:', error)
  }
})
</script>

<style scoped lang="scss">
.home-container {
  .welcome-banner {
    margin-bottom: 20px;

    .welcome-content {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .welcome-text {
        h2 {
          font-size: 24px;
          color: #ffffff;
          margin-bottom: 8px;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }

        p {
          color: #f0f5ff;
          font-size: 14px;
        }
      }
    }
  }
  
  .quick-access {
    margin-bottom: 20px;
    
    .access-card {
      text-align: center;
      padding: 20px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-5px);
      }
      
      .access-icon {
        font-size: 48px;
        color: #409EFF;
        margin-bottom: 10px;
      }
      
      .access-title {
        font-size: 16px;
        font-weight: bold;
        color: #ffffff;
        margin-bottom: 5px;
      }

      .access-desc {
        font-size: 12px;
        color: #b0c0e0;
      }
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
    
    .stat-card {
      .stat-item {
        text-align: center;

        .stat-label {
          font-size: 14px;
          color: #b0c0e0;
          margin-bottom: 10px;
        }

        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: #00f5ff;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }
      }
    }
  }
  
  .activities-section,
  .knowledge-section {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }
  
  .activity-list {
    .activity-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 15px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .activity-info {
        flex: 1;

        .activity-title {
          font-size: 16px;
          color: #ffffff;
          margin-bottom: 8px;
        }

        .activity-meta {
          font-size: 12px;
          color: #b0c0e0;

          span {
            margin-right: 15px;
            display: inline-flex;
            align-items: center;

            .el-icon {
              margin-right: 4px;
            }
          }
        }
      }
    }
  }
  
  .knowledge-list {
    .knowledge-item {
      display: flex;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .el-tag {
        margin-right: 10px;
      }
      
      .knowledge-title {
        flex: 1;
        color: #ffffff;
        cursor: pointer;

        &:hover {
          color: #00f5ff;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }
      }

      .knowledge-views {
        font-size: 12px;
        color: #b0c0e0;
        display: flex;
        align-items: center;

        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
}
</style>
