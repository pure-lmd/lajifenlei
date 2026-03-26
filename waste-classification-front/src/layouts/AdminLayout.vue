<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
        <div class="logo">
          <el-icon><Setting /></el-icon>
          <span v-show="!isCollapse">管理后台</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>数据统计</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/records">
            <el-icon><Document /></el-icon>
            <template #title>识别记录</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/knowledge">
            <el-icon><Reading /></el-icon>
            <template #title>内容管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/activities">
            <el-icon><Ticket /></el-icon>
            <template #title>活动管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/products">
            <el-icon><ShoppingBag /></el-icon>
            <template #title>礼品管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/orders">
            <el-icon><List /></el-icon>
            <template #title>订单管理</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <!-- 顶部导航 -->
        <el-header class="header">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="toggleCollapse">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </div>
          
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                {{ userStore.userInfo.username || '管理员' }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 主内容区 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { 
  Setting, DataAnalysis, User, Document, Reading, Ticket, ShoppingBag, List,
  Fold, Expand, ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
  background: transparent;

  .el-container {
    height: 100%;
  }

  .sidebar {
    background: rgba(10, 14, 39, 0.95);
    backdrop-filter: blur(20px);
    border-right: 1px solid rgba(0, 245, 255, 0.2);
    transition: width 0.3s;
    box-shadow: 4px 0 30px rgba(0, 0, 0, 0.3);

    .logo {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 60px;
      color: #00f5ff;
      font-size: 18px;
      font-weight: bold;
      border-bottom: 1px solid rgba(0, 245, 255, 0.2);
      text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);

      .el-icon {
        margin-right: 8px;
        font-size: 20px;
        color: #00f5ff;
      }
    }

    .el-menu {
      border-right: none;
      background: transparent !important;
      
      .el-menu-item {
        color: rgba(255, 255, 255, 0.8) !important;
        
        &:hover {
          background: rgba(0, 245, 255, 0.1) !important;
          color: #ffffff !important;
        }
        
        &.is-active {
          background: linear-gradient(135deg, rgba(0, 245, 255, 0.2), rgba(123, 47, 247, 0.2)) !important;
          color: #ffffff !important;
        }
      }
    }
  }

  .header {
    background: rgba(10, 14, 39, 0.95);
    backdrop-filter: blur(20px);
    border-bottom: 1px solid rgba(0, 245, 255, 0.2);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    box-shadow: 0 4px 30px rgba(0, 0, 0, 0.3);

    .header-left {
      .collapse-btn {
        font-size: 20px;
        cursor: pointer;
        color: #ffffff;

        &:hover {
          color: #00f5ff;
          text-shadow: 0 0 10px rgba(0, 245, 255, 0.5);
        }
      }
    }

    .header-right {
      .user-name {
        color: #ffffff;
        cursor: pointer;
        display: flex;
        align-items: center;
        padding: 8px 16px;
        border-radius: 20px;
        background: rgba(0, 245, 255, 0.1);
        border: 1px solid rgba(0, 245, 255, 0.2);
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

  .main-content {
    background: transparent;
    padding: 20px;
    min-height: calc(100vh - 60px);
  }
}
</style>
