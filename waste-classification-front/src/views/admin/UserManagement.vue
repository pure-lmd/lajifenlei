<template>
  <div class="user-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="showAddDialog">新增用户</el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="keyword" placeholder="学号/姓名" clearable />
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="className" placeholder="班级名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadUsers">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表 -->
      <el-table :data="users" v-loading="loading">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">
              {{ row.role === 'ADMIN' ? '管理员' : '学生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteUser(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadUsers"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const users = ref([])
const keyword = ref('')
const className = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadUsers = () => {
  loading.value = true
  // 模拟数据
  setTimeout(() => {
    users.value = [
      { id: 1, studentId: '2020001', name: '张三', className: '计算机 1 班', points: 1580, role: 'STUDENT' },
      { id: 2, studentId: '2020002', name: '李四', className: '软件 2 班', points: 1420, role: 'STUDENT' },
      { id: 3, studentId: '2020003', name: '王五', className: '网络 1 班', points: 1350, role: 'STUDENT' },
      { id: 999, studentId: 'admin', name: '管理员', className: '', points: 0, role: 'ADMIN' }
    ]
    pagination.total = users.value.length
    loading.value = false
  }, 500)
}

const resetFilter = () => {
  keyword.value = ''
  className.value = ''
  loadUsers()
}

const showAddDialog = () => {
  ElMessage.info('新增用户功能待实现')
}

const showEditDialog = (row) => {
  ElMessage.info('编辑用户功能待实现')
}

const deleteUser = (id) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadUsers()
  }).catch(() => {})
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped lang="scss">
.user-management-container {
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
