<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>
      
      <el-form :model="userForm" label-width="100px" style="max-width: 600px;">
        <el-form-item label="学号">
          <el-input v-model="userForm.username" disabled />
        </el-form-item>
        
        <el-form-item label="姓名">
          <el-input v-model="userForm.name" />
        </el-form-item>
        
        <el-form-item label="班级">
          <el-input v-model="userForm.className" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleUpdate">保存修改</el-button>
        </el-form-item>
      </el-form>
      
      <el-divider />
      
      <el-form :model="passwordForm" label-width="100px" style="max-width: 600px;">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" />
        </el-form-item>
        
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" />
        </el-form-item>
        
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="warning" @click="handleChangePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo, changePassword } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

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

onMounted(() => {
  // 加载用户信息
  const userInfo = userStore.userInfo
  userForm.username = userInfo.username || ''
  userForm.name = userInfo.name || ''
  userForm.className = userInfo.className || ''
})

const handleUpdate = async () => {
  try {
    await updateUserInfo(userForm)
    ElMessage.success('更新成功')
    
    // 更新本地存储
    userStore.setUserInfo({
      ...userStore.userInfo,
      name: userForm.name,
      className: userForm.className
    })
  } catch (error) {
    console.error('更新失败:', error)
  }
}

const handleChangePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  
  try {
    await changePassword(passwordForm)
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
    console.error('修改密码失败:', error)
  }
}
</script>

<style scoped lang="scss">
.profile-container {
  max-width: 800px;
  margin: 0 auto;
}
</style>
