<template>
  <div class="dashboard-container">
    <!-- 数据卡片 -->
    <el-row :gutter="20" class="data-cards">
      <el-col :span="6">
        <el-card class="data-card">
          <div class="data-item">
            <div class="data-icon" style="background: #409EFF;">
              <el-icon><User /></el-icon>
            </div>
            <div class="data-content">
              <div class="data-value">{{ stats.userCount }}</div>
              <div class="data-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="data-card">
          <div class="data-item">
            <div class="data-icon" style="background: #67C23A;">
              <el-icon><Picture /></el-icon>
            </div>
            <div class="data-content">
              <div class="data-value">{{ stats.recognitionCount }}</div>
              <div class="data-label">识别次数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="data-card">
          <div class="data-item">
            <div class="data-icon" style="background: #E6A23C;">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="data-content">
              <div class="data-value">{{ stats.pointsIssued }}</div>
              <div class="data-label">发放积分</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="data-card">
          <div class="data-item">
            <div class="data-icon" style="background: #F56C6C;">
              <el-icon><Ticket /></el-icon>
            </div>
            <div class="data-content">
              <div class="data-value">{{ stats.activityCount }}</div>
              <div class="data-label">活动数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>近 7 天识别趋势</span>
          </template>
          <div ref="recognitionChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>垃圾分类占比</span>
          </template>
          <div ref="wasteTypeChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>积分获取来源分布</span>
          </template>
          <div ref="pointsSourceChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>学生积分排行 TOP10</span>
          </template>
          <el-table :data="topStudents" style="width: 100%" height="300">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="username" label="学号" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="className" label="班级" width="100" />
            <el-table-column prop="points" label="积分" width="100">
              <template #default="{ row }">
                <span style="color: #F56C6C; font-weight: bold;">{{ row.points }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { User, Picture, Coin, Ticket } from '@element-plus/icons-vue'

const stats = reactive({
  userCount: 0,
  recognitionCount: 0,
  pointsIssued: 0,
  activityCount: 0
})

const topStudents = ref([
  { username: '2020001', name: '张三', className: '计算机 1 班', points: 1580 },
  { username: '2020002', name: '李四', className: '软件 2 班', points: 1420 },
  { username: '2020003', name: '王五', className: '网络 1 班', points: 1350 },
  { username: '2020004', name: '赵六', className: '计算机 2 班', points: 1280 },
  { username: '2020005', name: '钱七', className: '软件 1 班', points: 1200 },
  { username: '2020006', name: '孙八', className: '网络 2 班', points: 1150 },
  { username: '2020007', name: '周九', className: '计算机 3 班', points: 1100 },
  { username: '2020008', name: '吴十', className: '软件 3 班', points: 1050 },
  { username: '2020009', name: '郑十一', className: '网络 3 班', points: 1000 },
  { username: '2020010', name: '王十二', className: '计算机 4 班', points: 950 }
])

const recognitionChartRef = ref(null)
const wasteTypeChartRef = ref(null)
const pointsSourceChartRef = ref(null)

const initCharts = () => {
  nextTick(() => {
    // 近 7 天识别趋势
    const recognitionChart = echarts.init(recognitionChartRef.value)
    recognitionChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLabel: { color: '#b0c0e0' }
      },
      yAxis: {
        type: 'value',
        axisLabel: { color: '#b0c0e0' }
      },
      series: [{
        data: [120, 200, 150, 80, 70, 110, 130],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 245, 255, 0.5)' },
            { offset: 1, color: 'rgba(0, 245, 255, 0)' }
          ])
        },
        itemStyle: { color: '#00f5ff' }
      }]
    })

    // 垃圾分类占比
    const wasteTypeChart = echarts.init(wasteTypeChartRef.value)
    wasteTypeChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { top: 'bottom', textStyle: { color: '#b0c0e0' } },
      series: [{
        type: 'pie',
        radius: '60%',
        data: [
          { value: 1200, name: '可回收物', itemStyle: { color: '#67C23A' } },
          { value: 735, name: '厨余垃圾', itemStyle: { color: '#E6A23C' } },
          { value: 580, name: '有害垃圾', itemStyle: { color: '#F56C6C' } },
          { value: 484, name: '其他垃圾', itemStyle: { color: '#909399' } }
        ],
        label: { color: '#ffffff' },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    })

    // 积分来源分布
    const pointsSourceChart = echarts.init(pointsSourceChartRef.value)
    pointsSourceChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { top: 'bottom', textStyle: { color: '#b0c0e0' } },
      series: [{
        type: 'pie',
        radius: '60%',
        data: [
          { value: 820, name: '每日打卡', itemStyle: { color: '#409EFF' } },
          { value: 535, name: '分类答题', itemStyle: { color: '#67C23A' } },
          { value: 380, name: '识别垃圾', itemStyle: { color: '#E6A23C' } }
        ],
        label: { color: '#ffffff' },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    })

    window.addEventListener('resize', () => {
      recognitionChart.resize()
      wasteTypeChart.resize()
      pointsSourceChart.resize()
    })
  })
}

onMounted(() => {
  setTimeout(() => {
    stats.userCount = 1256
    stats.recognitionCount = 8432
    stats.pointsIssued = 45680
    stats.activityCount = 28
    initCharts()
  }, 500)
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .data-cards {
    .data-card {
      background: rgba(16, 20, 50, 0.6);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(0, 245, 255, 0.2);
      box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.37);
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 0 20px rgba(0, 245, 255, 0.3), 0 8px 32px 0 rgba(0, 0, 0, 0.37);
      }
      
      .data-item {
        display: flex;
        align-items: center;

        .data-icon {
          width: 60px;
          height: 60px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
          box-shadow: 0 0 15px rgba(0, 0, 0, 0.3);

          .el-icon {
            font-size: 30px;
            color: white;
          }
        }

        .data-content {
          flex: 1;

          .data-value {
            font-size: 28px;
            font-weight: bold;
            color: #ffffff;
            text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
          }

          .data-label {
            font-size: 14px;
            color: #b0c0e0;
            margin-top: 5px;
          }
        }
      }
    }
  }
}
</style>
