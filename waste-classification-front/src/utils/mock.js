/**
 * Mock 数据工具 - 用于前端独立测试
 * 模拟后端 API 返回数据
 */

// 模拟用户数据
const mockUsers = [
  { id: 1, username: '2020001', password: '123456', name: '张三', className: '计算机 1 班', role: 'STUDENT', points: 1580, status: 'ACTIVE', registerTime: '2024-01-15' },
  { id: 2, username: '2020002', password: '123456', name: '李四', className: '软件 2 班', role: 'STUDENT', points: 1420, status: 'ACTIVE', registerTime: '2024-01-16' },
  { id: 3, username: '2020003', password: '123456', name: '王五', className: '网络 1 班', role: 'STUDENT', points: 1350, status: 'DISABLED', registerTime: '2024-01-17' },
  { id: 999, username: 'admin', password: 'admin123', name: '管理员', className: '', role: 'ADMIN', points: 0, status: 'ACTIVE', registerTime: '2024-01-01' }
]

// 模拟知识内容
const mockKnowledge = [
  { id: 1, title: '塑料瓶属于什么垃圾？', category: '可回收物', contentType: 'ARTICLE', summary: '塑料瓶是可回收物，应该放入可回收物垃圾桶。', content: '<p>塑料瓶是由 PET（聚对苯二甲酸乙二醇酯）制成的，属于可回收物。</p><p>投放前请将瓶内液体倒干净，瓶盖和瓶身分离后分别投放。</p>', viewCount: 1256, status: 'PUBLISHED', publishTime: '2024-01-15 10:00:00' },
  { id: 2, title: '剩饭剩菜如何处理？', category: '厨余垃圾', contentType: 'ARTICLE', summary: '剩饭剩菜属于厨余垃圾，应该沥干水分后投放。', content: '<p>剩饭剩菜是典型的厨余垃圾，可以进行堆肥处理。</p><p>投放时请注意：1. 沥干水分 2. 去除包装袋 3. 避免混入其他垃圾</p>', viewCount: 986, status: 'PUBLISHED', publishTime: '2024-01-16 14:30:00' },
  { id: 3, title: '废旧电池的危害', category: '有害垃圾', contentType: 'ARTICLE', summary: '废旧电池含有重金属，属于有害垃圾。', content: '<p>电池中含有汞、镉、铅等重金属，随意丢弃会污染土壤和水源。</p><p>请将废旧电池投放到有害垃圾收集容器中。</p>', viewCount: 2341, status: 'PUBLISHED', publishTime: '2024-01-17 09:15:00' },
  { id: 4, title: '用过的纸巾是什么垃圾？', category: '其他垃圾', contentType: 'ARTICLE', summary: '用过的纸巾属于其他垃圾。', content: '<p>用过的纸巾由于已经被污染，无法回收利用，属于其他垃圾。</p><p>干净的纸巾属于可回收物，但用过的纸巾应该投放到其他垃圾桶。</p>', viewCount: 756, status: 'PUBLISHED', publishTime: '2024-01-18 16:45:00' },
  { id: 5, title: '玻璃制品的回收', category: '可回收物', contentType: 'ARTICLE', summary: '玻璃制品可以回收再利用。', content: '<p>玻璃瓶、玻璃杯等玻璃制品属于可回收物。</p><p>投放时请小心轻放，避免破碎伤人。</p>', viewCount: 543, status: 'PUBLISHED', publishTime: '2024-01-19 11:20:00' },
  { id: 6, title: '过期药品如何处理？', category: '有害垃圾', contentType: 'ARTICLE', summary: '过期药品属于有害垃圾。', content: '<p>过期药品及其包装物属于有害垃圾。</p><p>请不要随意丢弃，应投放到有害垃圾收集点。</p>', viewCount: 1876, status: 'PUBLISHED', publishTime: '2024-01-20 08:00:00' },
  { id: 7, title: '果皮果核的分类', category: '厨余垃圾', contentType: 'ARTICLE', summary: '果皮果核属于厨余垃圾。', content: '<p>各种水果的果皮、果核都属于厨余垃圾。</p><p>可以进行堆肥处理，变成有机肥料。</p>', viewCount: 654, status: 'PUBLISHED', publishTime: '2024-01-21 15:30:00' },
  { id: 8, title: '快递包装的分类', category: '可回收物', contentType: 'ARTICLE', summary: '快递纸箱属于可回收物。', content: '<p>快递纸箱属于可回收物，但需要去除胶带。</p><p>塑料袋包装属于其他垃圾。</p>', viewCount: 432, status: 'PUBLISHED', publishTime: '2024-01-22 10:45:00' }
]

// 模拟活动数据
const mockActivities = [
  { id: 1, title: '垃圾分类知识讲座', time: '2024-03-25 14:00-16:00', location: '学术报告厅', description: '邀请环保专家讲解垃圾分类知识，提高同学们的环保意识。', content: '<p>本次讲座将详细介绍垃圾分类的意义、方法和技巧。</p><p>参与讲座可获得 50 积分奖励。</p>', organizer: '学生会', registeredCount: 156, maxParticipants: 200, registrationDeadline: '2024-03-24 23:59:59', status: 'ongoing' },
  { id: 2, title: '校园环保志愿活动', time: '2024-03-30 09:00-12:00', location: '校园广场', description: '组织志愿者在校园内进行环保宣传和垃圾清理活动。', content: '<p>活动内容包括：1. 环保宣传 2. 垃圾清理 3. 分类指导</p><p>参与志愿活动可获得 100 积分奖励。</p>', organizer: '青年志愿者协会', registeredCount: 45, maxParticipants: 50, registrationDeadline: '2024-03-28 23:59:59', status: 'not_started' },
  { id: 3, title: '变废为宝创意大赛', time: '2024-04-05 13:30-17:00', location: '艺术中心', description: '利用废旧物品制作创意作品，展示同学们的创新思维。', content: '<p>参赛作品需使用废旧物品制作，体现环保理念。</p><p>获奖作品可获得丰厚积分奖励和证书。</p>', organizer: '艺术学院', registeredCount: 28, maxParticipants: 30, registrationDeadline: '2024-04-01 23:59:59', status: 'not_started' },
  { id: 4, title: '垃圾分类趣味运动会', time: '2024-03-20 14:00-17:00', location: '体育场', description: '通过趣味运动游戏学习垃圾分类知识。', content: '<p>设置多个垃圾分类主题游戏项目。</p><p>参与即可获奖励，优胜者获得额外积分。</p>', organizer: '体育部', registeredCount: 200, maxParticipants: 200, registrationDeadline: '2024-03-18 23:59:59', status: 'ended' }
]

// 模拟积分商品
const mockProducts = [
  { id: 1, name: '笔记本套装', description: '精美笔记本 + 签字笔套装，适合学习和办公使用。', requiredPoints: 200, stock: 50, type: 'study', imageUrl: 'https://via.placeholder.com/300x200?text=Notebook', status: 'ON_SALE' },
  { id: 2, name: '环保购物袋', description: '可折叠环保购物袋，方便携带，减少塑料污染。', requiredPoints: 100, stock: 100, type: 'daily', imageUrl: 'https://via.placeholder.com/300x200?text=EcoBag', status: 'ON_SALE' },
  { id: 3, name: '保温杯', description: '304 不锈钢保温杯，保温保冷效果好。', requiredPoints: 350, stock: 30, type: 'daily', imageUrl: 'https://via.placeholder.com/300x200?text=Thermos', status: 'ON_SALE' },
  { id: 4, name: '运动毛巾', description: '速干运动毛巾，吸汗透气。', requiredPoints: 150, stock: 60, type: 'sports', imageUrl: 'https://via.placeholder.com/300x200?text=Towel', status: 'ON_SALE' },
  { id: 5, name: '跳绳', description: '专业跳绳，适合健身锻炼。', requiredPoints: 180, stock: 40, type: 'sports', imageUrl: 'https://via.placeholder.com/300x200?text=JumpRope', status: 'ON_SALE' },
  { id: 6, name: '书签套装', description: '金属书签套装，精美实用。', requiredPoints: 80, stock: 80, type: 'study', imageUrl: 'https://via.placeholder.com/300x200?text=Bookmark', status: 'ON_SALE' },
  { id: 7, name: '多肉植物', description: '小型多肉植物盆栽，美化环境。', requiredPoints: 250, stock: 0, type: 'other', imageUrl: 'https://via.placeholder.com/300x200?text=Plant', status: 'OFF_SALE' },
  { id: 8, name: '文件夹套装', description: 'A4 文件夹套装，整理资料好帮手。', requiredPoints: 120, stock: 70, type: 'study', imageUrl: 'https://via.placeholder.com/300x200?text=Folder', status: 'ON_SALE' }
]

// 模拟积分记录
const mockPointsRecords = [
  { id: 1, source: '每日打卡', points: 10, time: '2024-03-24 08:00:00', description: '连续打卡第 5 天' },
  { id: 2, source: '分类答题', points: 50, time: '2024-03-23 15:30:00', description: '答题正确率 80%' },
  { id: 3, source: '识别垃圾', points: 5, time: '2024-03-23 12:00:00', description: '识别可回收物' },
  { id: 4, source: '识别垃圾', points: 5, time: '2024-03-22 18:00:00', description: '识别厨余垃圾' },
  { id: 5, source: '商品兑换', points: -200, time: '2024-03-21 10:00:00', description: '兑换笔记本套装' },
  { id: 6, source: '每日打卡', points: 10, time: '2024-03-21 08:00:00', description: '连续打卡第 3 天' },
  { id: 7, source: '活动参与', points: 50, time: '2024-03-20 16:00:00', description: '参与环保讲座' },
  { id: 8, source: '分类答题', points: 30, time: '2024-03-19 14:00:00', description: '答题正确率 60%' }
]

// 模拟订单数据
const mockOrders = [
  { id: 1, orderNo: 'DD202403210001', productId: 1, productName: '笔记本套装', points: 200, status: 'DELIVERED', exchangeTime: '2024-03-21 10:00:00', remark: '已发放' },
  { id: 2, orderNo: 'DD202403220001', productId: 2, productName: '环保购物袋', points: 100, status: 'APPROVED', exchangeTime: '2024-03-22 14:30:00', remark: '审核通过' },
  { id: 3, orderNo: 'DD202403230001', productId: 4, productName: '运动毛巾', points: 150, status: 'PENDING', exchangeTime: '2024-03-23 09:15:00', remark: '待审核' }
]

// 模拟识别记录
const mockRecognitionRecords = [
  { id: 1, imageUrl: 'https://via.placeholder.com/300x300?text=Bottle', type: '可回收物', suggestion: '请放入可回收物垃圾桶', notice: '请确保瓶内无液体', confidence: 95, pointsEarned: 5, recognitionTime: '2024-03-24 10:00:00' },
  { id: 2, imageUrl: 'https://via.placeholder.com/300x300?text=Food', type: '厨余垃圾', suggestion: '请沥干水分后投放', notice: '避免混入包装袋', confidence: 92, pointsEarned: 5, recognitionTime: '2024-03-23 12:30:00' },
  { id: 3, imageUrl: 'https://via.placeholder.com/300x300?text=Battery', type: '有害垃圾', suggestion: '请投放到有害垃圾收集容器', notice: '小心轻放，避免破损', confidence: 98, pointsEarned: 10, recognitionTime: '2024-03-22 15:45:00' },
  { id: 4, imageUrl: 'https://via.placeholder.com/300x300?text=Tissue', type: '其他垃圾', suggestion: '请放入其他垃圾桶', notice: '用过的纸巾不可回收', confidence: 88, pointsEarned: 5, recognitionTime: '2024-03-21 18:20:00' },
  { id: 5, imageUrl: 'https://via.placeholder.com/300x300?text=Glass', type: '可回收物', suggestion: '请小心投放，避免破碎', notice: '玻璃制品需单独回收', confidence: 91, pointsEarned: 5, recognitionTime: '2024-03-20 09:10:00' }
]

// 模拟答题题目
const mockQuizQuestions = [
  { id: 1, question: '塑料瓶属于什么垃圾？', options: [{ key: 'A', value: '可回收物' }, { key: 'B', value: '厨余垃圾' }, { key: 'C', value: '有害垃圾' }, { key: 'D', value: '其他垃圾' }], correctAnswer: 'A' },
  { id: 2, question: '剩饭剩菜属于什么垃圾？', options: [{ key: 'A', value: '可回收物' }, { key: 'B', value: '厨余垃圾' }, { key: 'C', value: '有害垃圾' }, { key: 'D', value: '其他垃圾' }], correctAnswer: 'B' },
  { id: 3, question: '废旧电池属于什么垃圾？', options: [{ key: 'A', value: '可回收物' }, { key: 'B', value: '厨余垃圾' }, { key: 'C', value: '有害垃圾' }, { key: 'D', value: '其他垃圾' }], correctAnswer: 'C' },
  { id: 4, question: '用过的纸巾属于什么垃圾？', options: [{ key: 'A', value: '可回收物' }, { key: 'B', value: '厨余垃圾' }, { key: 'C', value: '有害垃圾' }, { key: 'D', value: '其他垃圾' }], correctAnswer: 'D' },
  { id: 5, question: '玻璃制品属于什么垃圾？', options: [{ key: 'A', value: '可回收物' }, { key: 'B', value: '厨余垃圾' }, { key: 'C', value: '有害垃圾' }, { key: 'D', value: '其他垃圾' }], correctAnswer: 'A' }
]

// 模拟识别结果
const mockRecognitionResults = {
  '可回收物': { type: '可回收物', suggestion: '请放入可回收物垃圾桶，可回收物包括废纸、塑料、玻璃、金属和布料等。', notice: '请确保物品干净干燥，避免污染其他可回收物。', confidence: 92, pointsEarned: 5 },
  '厨余垃圾': { type: '厨余垃圾', suggestion: '请沥干水分后放入厨余垃圾桶。', notice: '避免混入塑料袋、餐巾纸等其他垃圾。', confidence: 89, pointsEarned: 5 },
  '有害垃圾': { type: '有害垃圾', suggestion: '请投放到有害垃圾收集容器，有害垃圾包括废电池、废灯管、废药品等。', notice: '请小心轻放，避免破损造成污染。', confidence: 95, pointsEarned: 10 },
  '其他垃圾': { type: '其他垃圾', suggestion: '请放入其他垃圾桶。', notice: '其他垃圾是指除上述类别之外的生活垃圾。', confidence: 85, pointsEarned: 5 }
}

// 导出 Mock 数据
export const mock = {
  users: mockUsers,
  knowledge: mockKnowledge,
  activities: mockActivities,
  products: mockProducts,
  pointsRecords: mockPointsRecords,
  orders: mockOrders,
  recognitionRecords: mockRecognitionRecords,
  quizQuestions: mockQuizQuestions,
  recognitionResults: mockRecognitionResults
}

// 模拟延迟
export const delay = (ms = 300) => new Promise(resolve => setTimeout(resolve, ms))

// 生成成功响应
export const successResponse = (data, message = 'success') => {
  return { code: 200, message, data }
}

// 生成错误响应
export const errorResponse = (message = '请求失败', code = 500) => {
  return { code, message }
}
