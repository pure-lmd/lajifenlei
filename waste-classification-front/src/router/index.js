import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/student/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/student/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/student',
    name: 'StudentLayout',
    component: () => import('@/layouts/StudentLayout.vue'),
    redirect: '/student/home',
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'recognition',
        name: 'Recognition',
        component: () => import('@/views/student/Recognition.vue'),
        meta: { title: '垃圾识别' }
      },
      {
        path: 'records',
        name: 'RecognitionRecords',
        component: () => import('@/views/student/RecognitionRecords.vue'),
        meta: { title: '识别记录' }
      },
      {
        path: 'points',
        name: 'PointsCenter',
        component: () => import('@/views/student/PointsCenter.vue'),
        meta: { title: '积分中心' }
      },
      {
        path: 'mall',
        name: 'PointsMall',
        component: () => import('@/views/student/PointsMall.vue'),
        meta: { title: '积分商城' }
      },
      {
        path: 'orders',
        name: 'MyOrders',
        component: () => import('@/views/student/MyOrders.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'knowledge',
        name: 'Knowledge',
        component: () => import('@/views/student/Knowledge.vue'),
        meta: { title: '分类知识' }
      },
      {
        path: 'knowledge/:id',
        name: 'KnowledgeDetail',
        component: () => import('@/views/student/KnowledgeDetail.vue'),
        meta: { title: '知识详情' }
      },
      {
        path: 'activities',
        name: 'Activities',
        component: () => import('@/views/student/Activities.vue'),
        meta: { title: '活动列表' }
      },
      {
        path: 'activity/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/student/ActivityDetail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/student/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'knowledge',
        name: 'KnowledgeManagement',
        component: () => import('@/views/admin/KnowledgeManagement.vue'),
        meta: { title: '内容管理' }
      },
      {
        path: 'activities',
        name: 'ActivityManagement',
        component: () => import('@/views/admin/ActivityManagement.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'products',
        name: 'ProductManagement',
        component: () => import('@/views/admin/ProductManagement.vue'),
        meta: { title: '礼品管理' }
      },
      {
        path: 'orders',
        name: 'OrderManagement',
        component: () => import('@/views/admin/OrderManagement.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'records',
        name: 'RecordManagement',
        component: () => import('@/views/admin/RecordManagement.vue'),
        meta: { title: '识别记录管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 校园智能垃圾分类平台` : '校园智能垃圾分类平台'

  const token = localStorage.getItem('token')
  
  // 安全地解析 userInfo
  let userInfo = {}
  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      userInfo = JSON.parse(userInfoStr)
    }
  } catch (e) {
    console.error('解析 userInfo 失败:', e)
  }

  // Mock 模式下，如果没有 token，自动使用测试账号登录
  if (!token && to.name !== 'Register') {
    // 自动登录学生账号
    const testUser = { id: 1, username: '2020001', name: '张三', className: '计算机 1 班', role: 'STUDENT' }
    localStorage.setItem('token', 'mock-token-1')
    localStorage.setItem('userInfo', JSON.stringify(testUser))
    next(to.fullPath)
    return
  }

  // 需要登录的页面
  const authRequired = !['Login', 'Register'].includes(to.name)

  if (authRequired && !token) {
    next('/login')
    return
  }

  // 检查管理员权限
  if (to.path.startsWith('/admin') && userInfo.role !== 'ADMIN') {
    // 如果是测试访问，允许进入
    if (token?.startsWith('mock-token-')) {
      // 切换到管理员账号
      const adminUser = { id: 999, username: 'admin', name: '管理员', className: '', role: 'ADMIN' }
      localStorage.setItem('token', 'mock-token-999')
      localStorage.setItem('userInfo', JSON.stringify(adminUser))
      next(to.fullPath)
      return
    }
    next('/student/home')
    return
  }

  // 检查学生权限
  if (to.path.startsWith('/student') && userInfo.role !== 'STUDENT') {
    next('/admin/dashboard')
    return
  }

  next()
})

export default router
