<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <el-icon><House /></el-icon>
        <h1>用户注册</h1>
      </div>
      
      <el-form
        ref="formRef"
        :model="registerForm"
        :rules="rules"
        class="register-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入学号"
            size="large"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            size="large"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="name">
          <el-input
            v-model="registerForm.name"
            placeholder="请输入姓名"
            size="large"
            prefix-icon="UserFilled"
          />
        </el-form-item>
        
        <el-form-item prop="className">
          <el-input
            v-model="registerForm.className"
            :placeholder="registerForm.role === 'ADMIN' ? '管理员可留空' : '请输入班级'"
            size="large"
            prefix-icon="School"
          />
        </el-form-item>

        <el-form-item prop="role">
          <el-radio-group v-model="registerForm.role" size="large">
            <el-radio-button label="STUDENT">学生</el-radio-button>
            <el-radio-button label="ADMIN">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleRegister"
            style="width: 100%"
          >
            注册
          </el-button>
        </el-form-item>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import { ElMessage } from 'element-plus'
import { House, UserFilled, School } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  name: '',
  className: '',
  role: 'STUDENT'
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateClassName = (rule, value, callback) => {
  if (registerForm.role === 'STUDENT' && !value) {
    callback(new Error('请输入班级'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  className: [
    { validator: validateClassName, trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!await formRef.value.validate()) return

  loading.value = true

  try {
    // 如果是管理员，将 className 设为 null
    const submitData = { ...registerForm }
    if (submitData.role === 'ADMIN') {
      submitData.className = null
    }
    
    await register(submitData)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.register-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #0a0e27 0%, #050818 100%);
}

.register-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 245, 255, 0.15);

  .register-header {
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

  .register-form {
    .el-form-item {
      margin-bottom: 20px;
    }
  }

  .register-footer {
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
