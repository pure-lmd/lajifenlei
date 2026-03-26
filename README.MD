# 校园智能垃圾分类平台

## 项目简介

校园智能垃圾分类平台是一个基于 AI 识别的垃圾分类管理系统，通过 AI 识别、积分激励、知识科普等功能，提升校园垃圾分类的参与度与准确率。

## 技术栈

### 前端
- Vue 3 + Vite
- Vue Router（路由管理）
- Pinia（状态管理）
- Element Plus（UI 组件库）
- Axios（HTTP 请求）
- ECharts（数据可视化）
- Sass（样式预处理）

### 后端
- Spring Boot
- Redis（缓存）
- 本地文件存储
- 百度 AI API（垃圾识别）

## 项目结构

```
biyeshixi/
├── waste-classification-front/  # 前端项目
├── waste-classification-backend/  # 后端项目
├── 校园智能垃圾分类平台需求分析文档.docx
└── README.MD
```


## 快速开始

### 前端运行

```bash
# 进入前端目录
cd waste-classification-front

# 安装依赖（首次运行）
npm install

# 启动开发服务器（自动打开浏览器）
npm run dev

# 生产构建
npm run build

# 预览构建结果
npm run preview
```

**前端访问地址**: http://localhost:3000

### 后端运行

```bash
# 进入后端目录
cd waste-classification-backend

# 安装依赖（首次运行）
mvn clean install

# 启动后端服务
mvn spring-boot:run
```

**后端 API 地址**: http://localhost:8081/api

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+

### 配置说明

1. **数据库配置**：修改 `waste-classification-backend/src/main/resources/application.yml` 中的数据库连接信息
2. **Redis 配置**：修改 `application.yml` 中的 Redis 连接信息
3. **百度 AI 配置**：在 [百度 AI 开放平台](https://cloud.baidu.com/) 创建应用，获取 API Key 后配置到 `application.yml`
4. **文件存储**：项目使用本地文件存储，上传文件保存在 `./uploads` 目录

### 默认账号

- **管理员账号**:
  - 账号：`admin`
  - 密码：`admin123`

- **学生账号**:
  - 学号：`20260201`
  - 密码：`123456`

## 功能模块

### 学生端
- **首页** - 欢迎横幅、快捷入口、数据统计、最新活动、知识推荐
- **垃圾识别** - 上传图片识别垃圾类型，获得积分
- **积分中心** - 每日打卡、分类答题、积分明细
- **积分商城** - 浏览商品、积分兑换
- **我的订单** - 查看兑换订单、取消订单
- **识别记录** - 查看历史识别记录
- **分类知识** - 浏览垃圾分类知识文章
- **活动列表** - 查看活动、在线报名
- **个人中心** - 修改个人信息、修改密码

### 管理员端
- **数据统计** - 用户总数、识别次数、发放积分等可视化图表
- **用户管理** - 用户列表、启用/禁用用户
- **识别记录管理** - 查看所有学生识别记录
- **内容管理** - 管理垃圾分类知识内容
- **活动管理** - 发布和管理活动
- **礼品管理** - 管理积分商城商品
- **订单管理** - 审核兑换订单

## 开发说明


### 切换后端模式

连接真实后端服务，修改 `vite.config.js`：

```javascript
define: {
  __USE_MOCK__: false  // 改为 false
}
```



## 许可证

MIT License
