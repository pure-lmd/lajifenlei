<template>
  <div class="student-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/student/home')">
          <el-icon><House /></el-icon>
          <span>校园智能垃圾分类平台</span>
        </div>
        
        <el-menu mode="horizontal" :default-active="activeMenu" class="nav-menu" router>
          <el-menu-item index="/student/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/student/recognition">
            <el-icon><Picture /></el-icon>
            <span>垃圾识别</span>
          </el-menu-item>
          <el-menu-item index="/student/records">
            <el-icon><Document /></el-icon>
            <span>识别记录</span>
          </el-menu-item>
          <el-menu-item index="/student/knowledge">
            <el-icon><Reading /></el-icon>
            <span>分类知识</span>
          </el-menu-item>
          <el-menu-item index="/student/activities">
            <el-icon><Ticket /></el-icon>
            <span>活动列表</span>
          </el-menu-item>
          <el-menu-item index="/student/points">
            <el-icon><Coin /></el-icon>
            <span>积分中心</span>
          </el-menu-item>
          <el-menu-item index="/student/mall">
            <el-icon><ShoppingCart /></el-icon>
            <span>积分商城</span>
          </el-menu-item>
        </el-menu>
        
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              {{ userStore.userInfo.username || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="records">识别记录</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区 -->
    <el-main class="main-content">
      <router-view />
    </el-main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import {
  House, HomeFilled, Picture, Reading, Ticket, Coin, ShoppingCart, ArrowDown, Document
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/student/profile')
      break
    case 'orders':
      router.push('/student/orders')
      break
    case 'records':
      router.push('/student/records')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('退出登录成功')
      router.push('/login')
      break
  }
}
</script>

<style scoped lang="scss">
.student-layout {
  min-height: 100vh;
  background: transparent;
}

.header {
  background: rgba(10, 14, 39, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.3);
  position: relative;

  .header-content {
    display: flex;
    align-items: center;
    height: 70px;
    max-width: 1600px;
    margin: 0 auto;
    padding: 0 20px;

    .logo {
      display: flex;
      align-items: center;
      color: #00f5ff;
      font-size: 18px;
      font-weight: bold;
      cursor: pointer;
      margin-right: 30px;
      white-space: nowrap;
      text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
      transition: all 0.3s ease;

      &:hover {
        text-shadow: 0 0 20px rgba(0, 245, 255, 0.8);
      }

      .el-icon {
        margin-right: 8px;
        font-size: 28px;
        color: #00f5ff;
      }
    }

    .nav-menu {
      flex: 1;
      background-color: transparent;
      border: none;
      min-width: 600px;

      :deep(.el-menu-item) {
        color: rgba(255, 255, 255, 0.9) !important;
        font-size: 14px;
        padding: 0 16px;
        margin: 0 4px;
        border-radius: 8px;
        transition: all 0.3s ease;

        &:hover {
          background: rgba(0, 245, 255, 0.1) !important;
          color: #ffffff !important;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }

        &.is-active {
          background: linear-gradient(135deg, rgba(0, 245, 255, 0.2), rgba(123, 47, 247, 0.2)) !important;
          color: #ffffff !important;
        }
      }
    }

    .user-info {
      .user-name {
        color: #ffffff;
        cursor: pointer;
        display: flex;
        align-items: center;
        white-space: nowrap;
        padding: 8px 16px;
        border-radius: 20px;
        background: rgba(0, 245, 255, 0.1);
        transition: all 0.3s ease;

        &:hover {
          background: rgba(0, 245, 255, 0.2);
          box-shadow: 0 0 15px rgba(0, 245, 255, 0.3);
        }

        .el-icon {
          margin-left: 4px;
        }
      }
    }
  }
}

.main-content {
  max-width: 1600px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 70px);
}
</style>
