# 校园智能垃圾分类平台 - 前端

基于 Vue3 + Element Plus 的校园垃圾分类管理平台前端应用。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Element Plus** - 基于 Vue 3 的组件库
- **Pinia** - Vue 状态管理库
- **Vue Router** - Vue 官方路由管理器
- **Axios** - HTTP 客户端
- **ECharts** - 数据可视化图表库
- **Sass** - CSS 预处理器

## 项目结构

```
waste-classification-front/
├── src/
│   ├── api/              # API 接口定义
│   │   ├── user.js       # 用户相关 API
│   │   ├── recognition.js # 识别相关 API
│   │   ├── points.js     # 积分相关 API
│   │   ├── knowledge.js  # 知识相关 API
│   │   └── activity.js   # 活动相关 API
│   ├── layouts/          # 布局组件
│   │   ├── StudentLayout.vue  # 学生端布局
│   │   └── AdminLayout.vue    # 管理员后台布局
│   ├── router/           # 路由配置
│   │   └── index.js
│   ├── stores/           # Pinia 状态管理
│   │   ├── user.js       # 用户状态
│   │   └── points.js     # 积分状态
│   ├── utils/            # 工具函数
│   │   └── request.js    # Axios 请求封装
│   ├── views/            # 页面组件
│   │   ├── student/      # 学生端页面
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   ├── Home.vue
│   │   │   ├── Recognition.vue
│   │   │   ├── RecognitionRecords.vue
│   │   │   ├── PointsCenter.vue
│   │   │   ├── PointsMall.vue
│   │   │   ├── MyOrders.vue
│   │   │   ├── Knowledge.vue
│   │   │   ├── KnowledgeDetail.vue
│   │   │   ├── Activities.vue
│   │   │   ├── ActivityDetail.vue
│   │   │   └── Profile.vue
│   │   └── admin/        # 管理员后台页面
│   │       ├── Dashboard.vue
│   │       ├── UserManagement.vue
│   │       ├── KnowledgeManagement.vue
│   │       ├── ActivityManagement.vue
│   │       ├── ProductManagement.vue
│   │       ├── OrderManagement.vue
│   │       └── RecordManagement.vue
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

## 功能模块

### 学生端功能
1. **首页** - 展示快捷入口、数据统计、最新活动和知识推荐
2. **垃圾识别** - 上传图片进行 AI 识别，支持打卡和答题获取积分
3. **识别记录** - 查看历史识别记录，支持筛选和删除
4. **积分中心** - 查看积分余额、明细和统计
5. **积分商城** - 浏览商品并使用积分兑换
6. **我的订单** - 查看兑换订单和进度
7. **分类知识** - 学习垃圾分类知识
8. **活动列表** - 查看和报名校园活动
9. **个人中心** - 管理个人信息和修改密码

### 管理员后台功能
1. **数据统计** - 数据可视化展示（ECharts 图表）
2. **用户管理** - 管理学生用户信息
3. **识别记录管理** - 查看所有识别记录
4. **内容管理** - 管理垃圾分类知识内容
5. **活动管理** - 发布和管理校园活动
6. **礼品管理** - 管理积分商城商品
7. **订单管理** - 审核兑换订单

## 安装依赖

```bash
npm install
```

## 开发模式

```bash
npm run dev
```

启动后访问 http://localhost:3000

## 生产构建

```bash
npm run build
```

## 预览构建结果

```bash
npm run preview
```

## 环境变量配置

项目使用 Vite 代理转发 API 请求到后端服务器。默认配置：

- 开发环境：`http://localhost:8081`
- 生产环境：根据实际部署配置

如需修改后端 API 地址，请编辑 `vite.config.js` 中的 proxy 配置。

## 注意事项

1. 确保 Node.js 版本 >= 16
2. 确保后端服务已启动并运行在 8081 端口
3. 首次运行前请先安装所有依赖
4. 建议使用 Chrome、Edge 或 Firefox 浏览器

## 浏览器兼容性

- Chrome (最新两个版本)
- Edge (最新两个版本)
- Firefox (最新两个版本)
- Safari (最新两个版本)

## 开发规范

- 使用 ESLint 进行代码检查
- 组件采用 Composition API (script setup)
- 使用 Sass 作为 CSS 预处理器
- 遵循 Vue 3 官方风格指南

## 许可证

MIT
