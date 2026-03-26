<template>
  <div class="points-container">
    <el-row :gutter="20">
      <!-- 左侧积分信息 -->
      <el-col :span="12">
        <el-card class="balance-card">
          <template #header>
            <span>我的积分</span>
          </template>
          
          <div class="balance-content">
            <div class="balance-value">{{ pointsStore.balance }}</div>
            <div class="balance-label">可用积分</div>
          </div>
          
          <el-button type="primary" style="width: 100%; margin-top: 20px;" @click="$router.push('/student/mall')">
            去兑换
          </el-button>
        </el-card>
        
        <el-card class="stats-card" style="margin-top: 20px;">
          <template #header>
            <span>积分统计</span>
          </template>

          <div class="stats-list">
            <div class="stat-item">
              <div class="stat-label">累计获得</div>
              <div class="stat-value gained">{{ stats.totalGained }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">累计消耗</div>
              <div class="stat-value spent">{{ stats.totalSpent }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧积分明细 -->
      <el-col :span="12">
        <el-card class="records-card">
          <template #header>
            <div class="card-header">
              <span>积分明细</span>
              <el-select v-model="filterType" placeholder="全部类型" clearable size="default" @change="loadRecords">
                <el-option label="每日打卡" value="CHECK_IN" />
                <el-option label="分类答题" value="QUIZ" />
                <el-option label="识别垃圾" value="RECOGNITION" />
                <el-option label="商品兑换" value="EXCHANGE" />
              </el-select>
            </div>
          </template>
          
          <el-table :data="records" v-loading="loading" style="width: 100%">
            <el-table-column prop="type" label="来源" width="120">
              <template #default="{ row }">
                {{ getSourceText(row.type) }}
              </template>
            </el-table-column>
            <el-table-column prop="points" label="积分" width="80">
              <template #default="{ row }">
                <span :style="{ color: row.points > 0 ? '#67C23A' : '#F56C6C' }">
                  {{ row.points > 0 ? '+' : '' }}{{ row.points }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, prev, pager, next"
            @current-change="loadRecords"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { usePointsStore } from '@/stores/points'
import { getPointsRecords, getPointsStats, getPointsBalance } from '@/api/points'

const pointsStore = usePointsStore()
const loading = ref(false)
const records = ref([])
const filterType = ref('')

const stats = reactive({
  totalGained: 0,
  totalSpent: 0,
  checkInDays: 0
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return date
  return d.toLocaleString('zh-CN', { hour12: false })
}

const getSourceText = (type) => {
  const typeMap = {
    'CHECK_IN': '每日打卡',
    'QUIZ': '分类答题',
    'RECOGNITION': '识别垃圾',
    'EXCHANGE': '商品兑换'
  }
  return typeMap[type] || type
}

const loadRecords = async () => {
  loading.value = true

  try {
    const params = {
      page: pagination.page,
      limit: pagination.pageSize,
      type: filterType.value || undefined
    }

    const res = await getPointsRecords(params)
    // 响应格式：{ code: 200, message: "success", data: { records: [...], total: 0 } }
    records.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const balanceRes = await getPointsBalance()
    // 响应格式：{ code: 200, message: "success", data: 48 }
    pointsStore.setBalance(balanceRes.data)
  } catch (error) {
    console.error('获取积分失败:', error)
  }

  try {
    const statsRes = await getPointsStats()
    // 响应格式：{ code: 200, message: "success", data: { checkInDays, totalGained, totalSpent } }
    if (statsRes && statsRes.data) {
      stats.checkInDays = statsRes.data.checkInDays || 0
      stats.totalGained = statsRes.data.totalGained || 0
      stats.totalSpent = statsRes.data.totalSpent || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }

  loadRecords()
})
</script>

<style scoped lang="scss">
.points-container {
  .balance-card {
    .balance-content {
      text-align: center;
      padding: 20px 0;
      
      .balance-value {
        font-size: 48px;
        font-weight: bold;
        color: #409EFF;
      }
      
      .balance-label {
        font-size: 14px;
        color: #999;
        margin-top: 10px;
      }
    }
  }
  
  .stats-card {
    .stats-list {
      .stat-item {
        display: flex;
        justify-content: space-between;
        padding: 15px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .stat-label {
          color: #606266;
        }
        
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          
          &.gained {
            color: #67C23A;
          }
          
          &.spent {
            color: #F56C6C;
          }
        }
      }
    }
  }
  
  .records-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
