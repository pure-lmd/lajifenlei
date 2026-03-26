<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>

      <!-- 基本信息 -->
      <div class="section">
        <h3>基本信息</h3>
        <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px" style="max-width: 600px;">
          <el-form-item label="学号">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>

          <el-form-item label="姓名" prop="name">
            <el-input v-model="userForm.name" placeholder="请输入姓名" />
          </el-form-item>

          <el-form-item label="班级" prop="className">
            <el-input v-model="userForm.className" placeholder="请输入班级" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleUpdate" :loading="updateLoading">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-divider />

      <!-- 修改密码 -->
      <div class="section">
        <h3>修改密码</h3>
        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" style="max-width: 600px;">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
          </el-form-item>

          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
          </el-form-item>

          <el-form-item>
            <el-button type="warning" @click="handleChangePassword" :loading="passwordLoading">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getCurrentUser, updateUserInfo, changePassword } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const userFormRef = ref(null)
const passwordFormRef = ref(null)
const updateLoading = ref(false)
const passwordLoading = ref(false)

const userForm = reactive({
  username: '',
  name: '',
  className: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 验证规则
const validateName = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入姓名'))
  } else if (value.length < 2 || value.length > 20) {
    callback(new Error('姓名长度应在 2-20 个字符之间'))
  } else {
    callback()
  }
}

const validateOldPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入原密码'))
  } else {
    callback()
  }
}

const validateNewPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error('密码长度应在 6-20 个字符之间'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const userRules = {
  name: [{ validator: validateName, trigger: 'blur' }],
  className: [{ max: 50, message: '班级名称不能超过 50 个字符', trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ validator: validateOldPassword, trigger: 'blur' }],
  newPassword: [{ validator: validateNewPassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getCurrentUser()
    const data = res.data || res
    userForm.username = data.username || ''
    userForm.name = data.name || ''
    userForm.className = data.className || ''
    
    // 更新本地存储
    userStore.setUserInfo(data)
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

onMounted(() => {
  loadUserInfo()
})

const handleUpdate = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    updateLoading.value = true
    try {
      await updateUserInfo({
        name: userForm.name,
        className: userForm.className
      })
      ElMessage.success('更新成功')
      
      // 更新本地存储
      userStore.setUserInfo({
        ...userStore.userInfo,
        name: userForm.name,
        className: userForm.className
      })
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '更新失败')
    } finally {
      updateLoading.value = false
    }
  })
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    passwordLoading.value = true
    try {
      await changePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      ElMessage.success('密码修改成功，请重新登录')
      
      // 清空表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      
      // 退出登录
      setTimeout(() => {
        userStore.logout()
        window.location.href = '/login'
      }, 1500)
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '修改密码失败')
    } finally {
      passwordLoading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.profile-container {
  max-width: 800px;
  margin: 0 auto;
  
  .section {
    h3 {
      font-size: 16px;
      color: #ffffff;
      margin-bottom: 20px;
      text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
    }
  }
}
</style>
