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

    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="getRules"
        label-width="80px"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input
            v-model="form.studentId"
            placeholder="请输入学号"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            :placeholder="isEdit ? '不修改请留空' : '请输入密码'"
            show-password
          />
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio label="STUDENT">学生</el-radio>
            <el-radio label="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, createUser, updateUser, deleteUser as apiDeleteUser } from '@/api/admin-user'

const loading = ref(false)
const users = ref([])
const keyword = ref('')
const className = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  studentId: '',
  name: '',
  password: '',
  className: '',
  role: 'STUDENT'
})

// 动态验证规则
const getRules = computed(() => {
  return {
    studentId: [
      { required: true, message: '请输入学号', trigger: 'blur' }
    ],
    name: [
      { required: true, message: '请输入姓名', trigger: 'blur' }
    ],
    password: [
      { required: !isEdit.value, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
    ],
    role: [
      { required: true, message: '请选择角色', trigger: 'change' }
    ]
  }
})

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      keyword: keyword.value,
      className: className.value,
      page: pagination.page,
      limit: pagination.pageSize
    })
    // 响应格式：{ code: 200, message: "success", data: { users: [...], total: 0 } }
    users.value = res.data.users || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
    users.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const resetFilter = () => {
  keyword.value = ''
  className.value = ''
  pagination.page = 1
  loadUsers()
}

const showAddDialog = () => {
  isEdit.value = false
  form.id = null
  form.studentId = ''
  form.name = ''
  form.password = ''
  form.className = ''
  form.role = 'STUDENT'
  dialogVisible.value = true
  // 重置表单验证
  setTimeout(() => {
    formRef.value?.clearValidate()
  }, 0)
}

const showEditDialog = (row) => {
  isEdit.value = true
  form.id = row.id
  form.studentId = row.studentId
  form.name = row.name
  form.password = ''
  form.className = row.className || ''
  form.role = row.role
  dialogVisible.value = true
  // 重置表单验证
  setTimeout(() => {
    formRef.value?.clearValidate()
  }, 0)
}

const handleSubmit = async () => {
  if (!await formRef.value.validate()) return

  submitLoading.value = true

  try {
    // 编辑时，密码为空则不传递密码字段
    const data = {
      studentId: form.studentId,
      name: form.name,
      className: form.className,
      role: form.role
    }

    if (!isEdit.value || (isEdit.value && form.password)) {
      data.password = form.password
    }

    if (isEdit.value) {
      await updateUser(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createUser(data)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    loadUsers()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const deleteUser = (id) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await apiDeleteUser(id)
      ElMessage.success('删除成功')
      loadUsers()
    } catch (error) {
      console.error('删除失败:', error)
    }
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
