import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  
  // 安全地解析 userInfo
  const getUserInfoFromStorage = () => {
    try {
      const userInfoStr = localStorage.getItem('userInfo')
      if (!userInfoStr) return {}
      return JSON.parse(userInfoStr)
    } catch (e) {
      console.error('解析 userInfo 失败:', e)
      return {}
    }
  }
  const userInfo = ref(getUserInfoFromStorage())

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userRole = computed(() => userInfo.value.role || '')
  const isStudent = computed(() => userRole.value === 'STUDENT')
  const isAdmin = computed(() => userRole.value === 'ADMIN')

  // 方法
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    userRole,
    isStudent,
    isAdmin,
    setToken,
    setUserInfo,
    logout
  }
})
