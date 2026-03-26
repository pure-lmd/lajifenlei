import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 是否使用 Mock 数据模式（通过环境变量控制）
const USE_MOCK = false

// 创建 axios 实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// Mock 数据导入
import { mock, delay, successResponse, errorResponse } from '@/utils/mock'

// Mock 请求处理函数
const mockRequest = async (config) => {
  const { url, method, data, params } = config
  const fullUrl = url + (params ? '?' + new URLSearchParams(params).toString() : '')
  
  await delay() // 模拟网络延迟

  // 用户相关 API
  if (url === '/auth/login' && method === 'post') {
    const user = mock.users.find(u => u.username === data.username && u.password === data.password && u.role === data.role)
    if (user) {
      return successResponse({
        token: 'mock-token-' + user.id,
        userInfo: { id: user.id, username: user.username, name: user.name, className: user.className, role: user.role }
      })
    }
    throw new Error('账号或密码错误')
  }

  if (url === '/auth/register' && method === 'post') {
    const exists = mock.users.find(u => u.username === data.username)
    if (exists) {
      throw new Error('该账号已存在')
    }
    return successResponse({ message: '注册成功' })
  }

  if (url === '/user/current' && method === 'get') {
    const token = localStorage.getItem('token')
    const userId = parseInt(token?.replace('mock-token-', '') || '0')
    const user = mock.users.find(u => u.id === userId)
    if (user) {
      return successResponse({ id: user.id, username: user.username, name: user.name, className: user.className, role: user.role })
    }
    throw new Error('用户未登录')
  }

  if (url === '/user/update' && method === 'put') {
    return successResponse({ message: '更新成功' })
  }

  if (url === '/user/change-password' && method === 'post') {
    return successResponse({ message: '密码修改成功' })
  }

  // 知识相关 API
  if (url === '/knowledge/contents' && method === 'get') {
    let result = mock.knowledge
    if (params?.category) {
      result = result.filter(k => k.category === params.category)
    }
    if (params?.keyword) {
      result = result.filter(k => k.title.includes(params.keyword))
    }
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 10
    const start = (page - 1) * limit
    const end = start + limit
    return successResponse({ contents: result.slice(start, end), total: result.length })
  }

  if (url.startsWith('/knowledge/content/') && method === 'get') {
    const id = parseInt(url.split('/').pop())
    const content = mock.knowledge.find(k => k.id === id)
    if (content) {
      return successResponse({ content })
    }
    throw new Error('内容不存在')
  }

  if (url === '/knowledge/search' && method === 'get') {
    const keyword = params?.keyword || ''
    const result = mock.knowledge.filter(k => k.title.includes(keyword))
    return successResponse({ contents: result })
  }

  if (url.startsWith('/knowledge/content/') && url.endsWith('/view') && method === 'post') {
    return successResponse({ message: '阅读量已增加' })
  }

  // 活动相关 API
  if (url === '/activity/list' && method === 'get') {
    let result = mock.activities
    if (params?.status) {
      result = result.filter(a => a.status === params.status)
    }
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 10
    const start = (page - 1) * limit
    const end = start + limit
    return successResponse({ activities: result.slice(start, end), total: result.length })
  }

  if (url.startsWith('/activity/') && !url.includes('/') && method === 'get') {
    const id = parseInt(url.split('/').pop())
    const activity = mock.activities.find(a => a.id === id)
    if (activity) {
      return successResponse({ activity })
    }
    throw new Error('活动不存在')
  }

  if (url.startsWith('/activity/') && url.endsWith('/register') && method === 'post') {
    return successResponse({ message: '报名成功' })
  }

  if (url.startsWith('/activity/') && url.endsWith('/cancel') && method === 'post') {
    return successResponse({ message: '取消成功' })
  }

  if (url === '/activity/my-registrations' && method === 'get') {
    return successResponse({ registrations: [] })
  }

  // 积分相关 API
  if (url === '/points/checkin' && method === 'post') {
    return successResponse({ points: 10, message: '打卡成功' })
  }

  if (url === '/points/quiz' && method === 'get') {
    return successResponse({ questions: mock.quizQuestions.slice(0, parseInt(params?.limit) || 5) })
  }

  if (url === '/points/quiz/submit' && method === 'post') {
    const answers = data?.answers || []
    let correctCount = 0
    answers.forEach(a => {
      const question = mock.quizQuestions.find(q => q.id === a.questionId)
      if (question && question.correctAnswer === a.answer) {
        correctCount++
      }
    })
    const points = correctCount * 10
    return successResponse({ points, correctCount, total: answers.length })
  }

  if (url === '/points/balance' && method === 'get') {
    const token = localStorage.getItem('token')
    const userId = parseInt(token?.replace('mock-token-', '') || '0')
    const user = mock.users.find(u => u.id === userId)
    return successResponse(user?.points || 0)
  }

  if (url === '/points/records' && method === 'get') {
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 10
    const start = (page - 1) * limit
    const end = start + limit
    return successResponse({ records: mock.pointsRecords.slice(start, end), total: mock.pointsRecords.length })
  }

  // 商城相关 API
  if (url === '/mall/products' && method === 'get') {
    let result = mock.products
    if (params?.type) {
      result = result.filter(p => p.type === params.type)
    }
    if (params?.keyword) {
      result = result.filter(p => p.name.includes(params.keyword))
    }
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 6
    const start = (page - 1) * limit
    const end = start + limit
    return successResponse({ products: result.slice(start, end), total: result.length })
  }

  if (url.startsWith('/mall/product/') && method === 'get') {
    const id = parseInt(url.split('/').pop())
    const product = mock.products.find(p => p.id === id)
    if (product) {
      return successResponse({ product })
    }
    throw new Error('商品不存在')
  }

  if (url === '/mall/exchange' && method === 'post') {
    return successResponse({ orderId: Date.now(), message: '兑换成功' })
  }

  if (url === '/mall/orders' && method === 'get') {
    return successResponse({ orders: mock.orders })
  }

  if (url.startsWith('/mall/order/') && url.endsWith('/cancel') && method === 'post') {
    return successResponse({ message: '取消成功' })
  }

  // 管理员商品相关 API
  if (url === '/mall/admin/products' && method === 'get') {
    return successResponse(mock.products)
  }

  if (url === '/mall/admin/product' && method === 'post') {
    const newProduct = {
      id: data.id || Date.now(),
      name: data.name,
      type: data.type,
      requiredPoints: data.requiredPoints,
      stock: data.stock,
      description: data.description,
      imageUrl: data.imageUrl,
      enabled: data.enabled !== undefined ? data.enabled : true
    }
    if (!data.id) {
      mock.products.push(newProduct)
    } else {
      const index = mock.products.findIndex(p => p.id === data.id)
      if (index !== -1) {
        mock.products[index] = newProduct
      }
    }
    return successResponse(newProduct)
  }

  if (url.startsWith('/mall/admin/product/') && method === 'delete') {
    const id = parseInt(url.split('/').pop())
    mock.products = mock.products.filter(p => p.id !== id)
    return successResponse({ message: '删除成功' })
  }

  if (url === '/mall/admin/product/status' && method === 'put') {
    const product = mock.products.find(p => p.id === data.id)
    if (product) {
      product.enabled = data.enabled
      return successResponse({ message: '状态更新成功' })
    }
    throw new Error('商品不存在')
  }

  if (url === '/mall/admin/upload/image' && method === 'post') {
    // 模拟图片上传，返回一个占位图 URL
    const file = data instanceof FormData ? data.get('file') : null
    if (file) {
      const url = URL.createObjectURL(file)
      return successResponse({ url, filename: file.name })
    }
    throw new Error('上传失败')
  }

  // 识别相关 API
  if (url === '/recognition/upload' && method === 'post') {
    const types = ['可回收物', '厨余垃圾', '有害垃圾', '其他垃圾']
    const randomType = types[Math.floor(Math.random() * types.length)]
    const result = { ...mock.recognitionResults[randomType], confidence: Math.floor(Math.random() * 15) + 80 }
    return successResponse({ 
      file: { url: URL.createObjectURL(data), name: 'upload.jpg' },
      result 
    })
  }

  if (url === '/recognition/records' && method === 'get') {
    let result = mock.recognitionRecords
    if (params?.type) {
      result = result.filter(r => r.type === params.type)
    }
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 10
    const start = (page - 1) * limit
    const end = start + limit
    return successResponse({ records: result.slice(start, end), total: result.length })
  }

  if (url.startsWith('/recognition/record/') && method === 'delete') {
    return successResponse({ message: '删除成功' })
  }

  // 管理员相关 API
  if (url === '/admin/stats' && method === 'get') {
    return successResponse({
      userCount: mock.users.length,
      recognitionCount: mock.recognitionRecords.length * 100,
      pointsIssued: mock.pointsRecords.filter(r => r.points > 0).reduce((sum, r) => sum + r.points, 0) * 10,
      activityCount: mock.activities.length
    })
  }

  if (url === '/admin/users' && method === 'get') {
    const page = parseInt(params?.page) || 1
    const limit = parseInt(params?.limit) || 10
    const start = (page - 1) * limit
    const end = start + limit
    const filtered = mock.users.filter(u => {
      const matchKeyword = !params?.keyword || u.studentId?.includes(params.keyword) || u.name?.includes(params.keyword)
      const matchClass = !params?.className || u.className?.includes(params.className)
      return matchKeyword && matchClass
    })
    return successResponse({ users: filtered.slice(start, end), total: filtered.length })
  }

  throw new Error('Mock API 未实现：' + url)
}

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 直接返回完整响应，让调用者处理
    return res
  },
  error => {
    console.error('响应错误:', error)
    // 只在有响应时显示错误消息
    if (error.response && error.response.data && error.response.data.message) {
      ElMessage.error(error.response.data.message || '网络错误')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

// 包装请求函数，支持 Mock 模式
const createRequest = (originalFn) => {
  return async (config) => {
    if (USE_MOCK) {
      try {
        const result = await mockRequest(config)
        return result
      } catch (error) {
        ElMessage.error(error.message || '请求失败')
        throw error
      }
    }
    return originalFn(config)
  }
}

// 包装 request 对象
const wrappedRequest = createRequest(request)
wrappedRequest.create = axios.create
wrappedRequest.defaults = request.defaults

export default wrappedRequest
