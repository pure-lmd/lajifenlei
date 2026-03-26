<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <el-icon><House /></el-icon>
        <h1>校园智能垃圾分类平台</h1>
      </div>
      
      <el-form
        ref="formRef"
        :model="loginForm"
        :rules="rules"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入学号/账号"
            size="large"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-radio-group v-model="loginForm.role">
            <el-radio label="STUDENT">学生</el-radio>
            <el-radio label="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login } from '@/api/user'
import { ElMessage } from 'element-plus'
import { House } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  role: 'STUDENT'
})

const rules = {
  username: [
    { required: true, message: '请输入学号/账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!await formRef.value.validate()) return

  loading.value = true

  try {
    const res = await login(loginForm)

    // 保存 token 和用户信息
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.userInfo)

    ElMessage.success('登录成功')

    // 根据角色跳转到不同页面
    if (res.data.userInfo.role === 'ADMIN') {
      router.push('/admin/dashboard')
    } else {
      router.push('/student/home')
    }
  } catch (error) {
    console.error('登录失败:', error)
    // 显示错误提示
    const errorMsg = error.response?.data?.message || error.message || '登录失败，请检查账号和密码'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #0a0e27 0%, #050818 100%);
}

.login-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 245, 255, 0.15);

  .login-header {
    text-align: center;
    margin-bottom: 30px;

    .el-icon {
      font-size: 50px;
      color: #00f5ff;
      margin-bottom: 10px;
    }

    h1 {
      font-size: 24px;
      color: #0a0e27;
      margin: 0;
    }
  }

  .login-form {
    .el-form-item {
      margin-bottom: 20px;
    }
  }

  .login-footer {
    text-align: center;
    margin-top: 20px;

    a {
      color: #7b2ff7;
      text-decoration: none;
      margin-left: 8px;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}
</style>
