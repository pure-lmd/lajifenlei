-- 校园智能垃圾分类平台数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS waste_classification 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE waste_classification;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    password VARCHAR(200) NOT NULL COMMENT '密码 (加密存储)',
    class_name VARCHAR(50) COMMENT '班级',
    points INT NOT NULL DEFAULT 0 COMMENT '积分',
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT-学生，ADMIN-管理员',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '账号状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    last_login_time DATETIME COMMENT '最后登录时间',
    INDEX idx_student_id (student_id),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 垃圾识别记录表
CREATE TABLE IF NOT EXISTS recognition_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片 URL',
    waste_type VARCHAR(50) NOT NULL COMMENT '垃圾类型',
    suggestion VARCHAR(500) COMMENT '投放建议',
    note VARCHAR(1000) COMMENT '注意事项',
    success BOOLEAN NOT NULL DEFAULT TRUE COMMENT '识别是否成功',
    recognition_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '识别时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_recognition_time (recognition_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='垃圾识别记录表';

-- 积分记录表
CREATE TABLE IF NOT EXISTS points_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    points INT NOT NULL COMMENT '积分变动数量',
    type VARCHAR(50) NOT NULL COMMENT '类型：CHECK_IN-打卡，QUIZ-答题，RECOGNITION-识别，EXCHANGE-兑换',
    description VARCHAR(200) COMMENT '描述',
    balance INT NOT NULL COMMENT '变动后余额',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 积分商品表
CREATE TABLE IF NOT EXISTS points_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    required_points INT NOT NULL COMMENT '所需积分',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    image_url VARCHAR(500) COMMENT '商品图片 URL',
    description VARCHAR(1000) COMMENT '商品描述',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否上架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';

-- 兑换订单表
CREATE TABLE IF NOT EXISTS exchange_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(100) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    product_id BIGINT NOT NULL COMMENT '商品 ID',
    points INT NOT NULL COMMENT '使用积分',
    status VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，DELIVERED-已发放，CANCELLED-已取消',
    remark VARCHAR(500) COMMENT '审核意见/拒绝原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '兑换时间',
    audit_time DATETIME COMMENT '审核时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES points_product(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换订单表';

-- 知识内容表
CREATE TABLE IF NOT EXISTS knowledge_content (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    content_type VARCHAR(20) NOT NULL COMMENT '类型：ARTICLE-文章，VIDEO-视频',
    content TEXT COMMENT '内容详情或视频链接',
    cover_image VARCHAR(500) COMMENT '封面图片 URL',
    summary VARCHAR(500) COMMENT '简介',
    view_count INT NOT NULL DEFAULT 0 COMMENT '阅读量/播放量',
    published BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否发布',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_published (published),
    INDEX idx_view_count (view_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识内容表';

-- 活动表
CREATE TABLE IF NOT EXISTS activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '活动标题',
    activity_time DATETIME NOT NULL COMMENT '活动时间',
    location VARCHAR(200) COMMENT '活动地点',
    content TEXT NOT NULL COMMENT '活动内容',
    poster_image VARCHAR(500) COMMENT '海报图片 URL',
    registration_deadline DATETIME NOT NULL COMMENT '报名截止时间',
    max_participants INT NOT NULL DEFAULT 0 COMMENT '参与人数限制（0 表示无限制）',
    status VARCHAR(20) NOT NULL COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_registration_deadline (registration_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    activity_id BIGINT NOT NULL COMMENT '活动 ID',
    status VARCHAR(20) NOT NULL COMMENT '状态：REGISTERED-已报名，CANCELLED-已取消',
    registration_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (activity_id) REFERENCES activity(id),
    INDEX idx_user_id (user_id),
    INDEX idx_activity_id (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- 插入默认管理员账号（密码为 admin123，BCrypt 加密）
INSERT INTO users (student_id, name, password, role, enabled) 
VALUES ('admin', '系统管理员', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6z5EHsM8lqkkO9QS3TzCjH3rS', 'ADMIN', TRUE);
