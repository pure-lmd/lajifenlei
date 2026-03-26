# 校园智能垃圾分类平台 - 后端

基于 SpringBoot 的校园垃圾分类平台后端服务。

## 技术栈

- **框架**: SpringBoot 3.2.0
- **JDK**: JDK 17
- **数据库**: MySQL 8.0+
- **缓存**: Redis
- **文件存储**: 本地文件存储
- **AI 识别**: 百度 AI 垃圾分类 API
- **ORM**: Spring Data JPA
- **认证**: JWT

## 项目结构

```
waste-classification-backend/
├── src/main/java/com/campus/waste/
│   ├── WasteClassificationApplication.java    # 启动类
│   ├── config/                                 # 配置类
│   │   ├── CorsConfig.java                    # CORS 跨域配置
│   │   ├── MinioConfig.java                   # MinIO 配置
│   │   └── RedisConfig.java                   # Redis 配置
│   ├── controller/                             # 控制器层
│   │   ├── AuthController.java                # 认证控制器
│   │   ├── AdminUserController.java           # 管理员用户控制器
│   │   ├── RecognitionController.java         # 识别控制器
│   │   ├── MallController.java                # 商城控制器
│   │   ├── KnowledgeController.java           # 知识控制器
│   │   └── ActivityController.java            # 活动控制器
│   ├── dto/                                    # 数据传输对象
│   │   └── Result.java                        # 统一响应结果
│   ├── entity/                                 # 实体类
│   │   ├── User.java                          # 用户
│   │   ├── RecognitionRecord.java             # 识别记录
│   │   ├── PointsRecord.java                  # 积分记录
│   │   ├── PointsProduct.java                 # 积分商品
│   │   ├── ExchangeOrder.java                 # 兑换订单
│   │   ├── KnowledgeContent.java              # 知识内容
│   │   ├── Activity.java                      # 活动
│   │   └── ActivityRegistration.java          # 活动报名
│   ├── exception/                              # 异常处理
│   │   └── GlobalExceptionHandler.java        # 全局异常处理器
│   ├── repository/                             # 数据访问层
│   │   ├── UserRepository.java
│   │   ├── RecognitionRecordRepository.java
│   │   ├── PointsRecordRepository.java
│   │   ├── PointsProductRepository.java
│   │   ├── ExchangeOrderRepository.java
│   │   ├── KnowledgeContentRepository.java
│   │   ├── ActivityRepository.java
│   │   └── ActivityRegistrationRepository.java
│   ├── service/                                # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── RecognitionService.java
│   │   ├── PointsService.java
│   │   ├── MallService.java
│   │   ├── KnowledgeService.java
│   │   ├── ActivityService.java
│   │   └── BaiduAiService.java                # 百度 AI 服务
│   └── util/                                   # 工具类
│       ├── JwtUtil.java                       # JWT 工具
│       ├── PasswordEncoder.java               # 密码加密工具
│       └── SystemProperties.java              # 系统配置属性
└── src/main/resources/
    ├── application.yml                         # 应用配置文件
    └── db/init.sql                            # 数据库初始化脚本
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 2. 安装依赖

```bash
cd waste-classification-backend
mvn clean install
```

### 3. 数据库配置

1. 创建 MySQL 数据库并执行初始化脚本：
```bash
mysql -u root -p < src/main/resources/db/init.sql
```

2. 修改 `application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/waste_classification
    username: your_username
    password: your_password
```

### 4. Redis 配置

修改 `application.yml` 中的 Redis 配置：
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

### 5. 文件存储配置

项目使用本地文件存储，上传的文件保存在 `./uploads` 目录下。

可在 `application.yml` 中修改上传目录：
```yaml
file:
  upload-dir: ./uploads
```

支持的文件上传类型：
- 垃圾识别图片：保存在 `./uploads/recognition/`
- 商品图片：保存在 `./uploads/product/`
- 知识封面图片：保存在 `./uploads/knowledge/`
- 知识视频：保存在 `./uploads/video/`
- 活动图片：保存在 `./uploads/activity/`

### 6. 百度 AI 配置

在 [百度 AI 开放平台](https://cloud.baidu.com/) 创建应用，获取 API Key，然后修改 `application.yml`：
```yaml
baidu-ai:
  app-id: your_app_id
  api-key: your_api_key
  secret-key: your_secret_key
```

### 7. 启动应用

```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8081/api` 启动

### 注意事项

1. 上传目录 `./uploads` 会自动创建，无需手动创建
2. 确保应用对上传目录有读写权限
3. 生产环境建议配置更大的文件上传限制

## 默认账号

- **管理员账号**:
  - 账号：`admin`
  - 密码：`admin123`

- **学生账号**:
  - 学号：`20260201`
  - 密码：`123456`

## API 接口文档

### 认证接口

- **POST** `/auth/login` - 用户登录
- **POST** `/auth/register` - 用户注册

### 用户管理接口（管理员）

- **GET** `/admin/users` - 获取用户列表（分页，支持关键词和班级筛选）
  - 参数：`keyword`（学号/姓名）, `className`（班级）, `page`, `limit`
- **GET** `/admin/users/{id}` - 获取用户详情
- **POST** `/admin/users` - 新增用户
  - 参数：`studentId`, `name`, `password`, `className`, `role`
- **PUT** `/admin/users/{id}` - 更新用户信息
  - 参数：`name`, `className`, `role`, `password`（可选，不修改则留空）
- **DELETE** `/admin/users/{id}` - 删除用户
- **POST** `/admin/users/{id}/toggle-status` - 切换用户状态（禁用/启用）

### 垃圾识别接口

- **POST** `/recognition/upload` - 上传并识别垃圾图片
- **GET** `/recognition/reports` - 获取识别记录
- **GET** `/recognition/reports/recent` - 获取最近 7 天的识别记录

### 积分商城接口

- **GET** `/mall/products` - 获取商品列表
- **GET** `/mall/products/{id}` - 获取商品详情
- **POST** `/mall/exchange` - 兑换商品
- **GET** `/mall/orders` - 获取订单列表
- **POST** `/mall/orders/audit` - 审核订单（管理员）
- **POST** `/mall/orders/deliver` - 发放订单（管理员）

### 知识内容接口

- **GET** `/knowledge/contents` - 获取内容列表
- **GET** `/knowledge/category/{category}` - 按分类获取内容
- **GET** `/knowledge/search` - 搜索内容
- **GET** `/knowledge/{id}` - 获取内容详情

### 活动接口

- **GET** `/activity/list` - 获取所有活动
- **GET** `/activity/available` - 获取可报名的活动
- **GET** `/activity/{id}` - 获取活动详情
- **POST** `/activity/register` - 报名参加活动
- **POST** `/activity/cancel` - 取消报名
- **GET** `/activity/registrations` - 获取用户的报名记录
- **GET** `/activity/registrations/list` - 获取活动的报名名单



## 系统配置

可在 `application.yml` 中修改以下配置：

```yaml
system:
  check-in-points: 10        # 每日打卡积分
  quiz-points: 5             # 答题积分
  ai-recognition-points: 2   # AI 识别积分
  max-upload-size: 5         # 最大上传大小 (MB)
```

## 开发说明

### 添加新功能

1. 在 `entity` 包创建实体类
2. 在 `repository` 包创建数据访问接口
3. 在 `service` 包实现业务逻辑
4. 在 `controller` 包创建 RESTful 接口

### 统一响应格式

所有接口返回统一的响应格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 异常处理

系统使用全局异常处理器 `GlobalExceptionHandler`，自动捕获并处理异常。

## 注意事项

1. 生产环境请修改 JWT 密钥
2. 及时更新百度 AI 的 API Key
3. 定期备份上传的文件
4. 建议开启 HTTPS 加密传输


