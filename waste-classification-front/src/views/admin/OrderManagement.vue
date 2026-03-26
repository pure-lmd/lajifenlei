<template>
  <div class="order-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
        </div>
      </template>

      <!-- 筛选 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部" clearable>
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已发放" value="DELIVERED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadOrders">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 订单列表 -->
      <el-table :data="orders" v-loading="loading">
        <el-table-column prop="id" label="订单号" width="120" />
        <el-table-column prop="username" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="productName" label="商品" min-width="150" />
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="approveOrder(row)" :disabled="row.status !== 'PENDING'">通过</el-button>
            <el-button size="small" type="danger" @click="rejectOrder(row)" :disabled="row.status !== 'PENDING'">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadOrders"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const filterStatus = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'DELIVERED': 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'DELIVERED': '已发放'
  }
  return textMap[status] || status
}

const loadOrders = () => {
  loading.value = true
  setTimeout(() => {
    orders.value = [
      { id: 1, username: '2020001', name: '张三', productName: '笔记本', points: 500, status: 'PENDING', createTime: '2026-03-26 10:00:00' },
      { id: 2, username: '2020002', name: '李四', productName: '钢笔', points: 300, status: 'APPROVED', createTime: '2026-03-25 15:30:00' },
      { id: 3, username: '2020003', name: '王五', productName: '保温杯', points: 800, status: 'DELIVERED', createTime: '2026-03-24 09:20:00' }
    ]
    pagination.total = orders.value.length
    loading.value = false
  }, 500)
}

const approveOrder = (row) => {
  row.status = 'APPROVED'
  ElMessage.success('订单已通过')
}

const rejectOrder = (row) => {
  row.status = 'REJECTED'
  ElMessage.warning('订单已拒绝')
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.order-management-container {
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
