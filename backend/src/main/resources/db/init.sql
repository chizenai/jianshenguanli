-- 创建数据库
CREATE DATABASE IF NOT EXISTS fitness_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE fitness_management;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(500),
    email VARCHAR(100),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 视频表
CREATE TABLE IF NOT EXISTS video (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    cover VARCHAR(500),
    bilibili_id VARCHAR(50) NOT NULL,
    category VARCHAR(50),
    views INT DEFAULT 0,
    sort INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category (category),
    INDEX idx_views (views)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 身体记录表
CREATE TABLE IF NOT EXISTS body_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    height DECIMAL(5,2),
    weight DECIMAL(5,2),
    bmi DECIMAL(5,2),
    record_date DATE NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 运动记录表
CREATE TABLE IF NOT EXISTS workout_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    duration INT,
    calories DECIMAL(10,2),
    notes TEXT,
    record_date DATE NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 饮食记录表
CREATE TABLE IF NOT EXISTS diet_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    meal_type VARCHAR(20),
    calories DECIMAL(10,2),
    protein DECIMAL(10,2),
    carbs DECIMAL(10,2),
    fat DECIMAL(10,2),
    notes TEXT,
    record_date DATE NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_record_date (record_date),
    INDEX idx_meal_type (meal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 运动预设表
CREATE TABLE IF NOT EXISTS workout_preset (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    duration INT DEFAULT 30,
    calories_per_minute DECIMAL(5,2),
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 饮食预设表
CREATE TABLE IF NOT EXISTS diet_preset (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    meal_type VARCHAR(20),
    calories DECIMAL(10,2),
    protein DECIMAL(10,2),
    carbs DECIMAL(10,2),
    fat DECIMAL(10,2),
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category (category),
    INDEX idx_meal_type (meal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入视频数据
INSERT INTO video (title, description, cover, bilibili_id, category, views, sort) VALUES
('帕梅拉 15分钟全身训练', '适合初学者的全身训练，有效燃烧脂肪', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fitness%20workout%20video%20thumbnail%20pamela%20reif&image_size=square', 'BV1wA41187dA', '有氧训练', 1500, 1),
('周六野 20分钟低冲击有氧', '无跳跃，适合膝盖不好的人群', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=low%20impact%20aerobics%20exercise%20workout&image_size=square', 'BV1jT4y1G7zX', '有氧训练', 1200, 2),
('海洋饼干 10分钟腹部训练', '快速有效练出马甲线', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=abdominal%20workout%20core%20exercise&image_size=square', 'BV1Np4y1W7K9', '力量训练', 900, 3),
('刘畊宏 30分钟燃脂操', '跟着刘畊宏一起跳，快乐燃脂', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aerobic%20dance%20workout%20fitness&image_size=square', 'BV1r3411H78K', '有氧训练', 2000, 4),
('韩小四 12分钟瘦腿训练', '针对大腿和小腿的塑形训练', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=leg%20workout%20slimming%20exercise&image_size=square', 'BV1VZ4y1M7F3', '力量训练', 800, 5),
('吉尼最强瘦背', '改善圆肩驼背，打造完美背部线条', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=back%20workout%20posture%20exercise&image_size=square', 'BV14Y4y1j7Q4', '力量训练', 1100, 6),
('帕梅拉 10分钟拉伸放松', '运动后的放松拉伸，缓解肌肉酸痛', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=yoga%20stretching%20relaxation%20exercise&image_size=square', 'BV17A41187vM', '拉伸放松', 600, 7),
('睡前15分钟瑜伽冥想', '放松身心，改善睡眠质量', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=night%20yoga%20meditation%20relaxation&image_size=square', 'BV1fK4y1L7Sj', '拉伸放松', 500, 8),
('HIIT 20分钟高强度间歇', '短时间高消耗，快速燃脂', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=HIIT%20high%20intensity%20interval%20training&image_size=square', 'BV1v5411G7dF', '有氧训练', 1300, 9),
('核心力量训练 20分钟', '强化核心肌群，提高身体稳定性', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=core%20strength%20training%20plank&image_size=square', 'BV1qY4y1j7L3', '力量训练', 700, 10);

-- 插入运动预设数据
INSERT INTO workout_preset (name, category, duration, calories_per_minute, description) VALUES
('快走', '有氧训练', 30, 5.0, '低强度有氧运动，适合热身或恢复训练'),
('慢跑', '有氧训练', 30, 8.0, '中等强度有氧运动，有效提高心肺功能'),
('快跑', '有氧训练', 20, 12.0, '高强度有氧运动，快速燃烧脂肪'),
('游泳', '有氧训练', 30, 7.0, '全身运动，对关节压力小'),
('骑自行车', '有氧训练', 45, 6.0, '下肢有氧运动，适合膝盖不好的人'),
('跳绳', '有氧训练', 20, 10.0, '高效燃脂运动，提高协调性'),
('俯卧撑', '力量训练', 15, 6.0, '锻炼胸肌、肩膀和核心'),
('深蹲', '力量训练', 20, 5.5, '锻炼下肢肌群，提高下肢力量'),
('平板支撑', '力量训练', 10, 4.0, '核心训练，提高身体稳定性'),
('卷腹', '力量训练', 15, 5.0, '腹部训练，塑造马甲线'),
('哑铃弯举', '力量训练', 20, 4.5, '锻炼肱二头肌'),
('引体向上', '力量训练', 15, 5.0, '锻炼背部和肱二头肌'),
('瑜伽', '拉伸放松', 45, 3.0, '身心放松，提高柔韧性'),
('拉伸', '拉伸放松', 15, 2.5, '运动前后的拉伸放松'),
('冥想', '拉伸放松', 20, 1.0, '心灵放松，减轻压力');

-- 插入饮食预设数据
INSERT INTO diet_preset (name, category, meal_type, calories, protein, carbs, fat, description) VALUES
('白煮蛋2个', '高蛋白', '早餐', 140, 12, 1, 10, '简单营养的早餐选择'),
('牛奶燕麦粥', '碳水', '早餐', 350, 15, 50, 8, '高纤维早餐，提供持久能量'),
('全麦面包2片', '碳水', '早餐', 240, 8, 40, 4, '健康碳水来源'),
('香蕉', '碳水', '早餐', 105, 1, 27, 0, '快速补充能量'),
('鸡胸肉沙拉', '高蛋白', '午餐', 350, 40, 15, 12, '低脂高蛋白午餐'),
('三文鱼寿司', '海鲜', '午餐', 420, 25, 45, 15, '健康脂肪来源'),
('糙米饭配蔬菜', '碳水', '午餐', 450, 12, 70, 8, '高纤维碳水'),
('牛肉西兰花', '高蛋白', '午餐', 400, 35, 15, 20, '增肌好选择'),
('水果沙拉', '碳水', '晚餐', 200, 2, 50, 1, '清淡晚餐'),
('蒸鱼配青菜', '海鲜', '晚餐', 280, 30, 8, 12, '低脂晚餐'),
('蔬菜汤', '低碳水', '晚餐', 150, 5, 20, 5, '低卡晚餐'),
('鸡胸肉炒蔬菜', '高蛋白', '晚餐', 300, 35, 10, 12, '增肌期晚餐'),
('苹果', '碳水', '加餐', 95, 0, 25, 0, '健康零食'),
('坚果一小把', '脂肪', '加餐', 170, 5, 6, 15, '健康脂肪来源'),
('希腊酸奶', '高蛋白', '加餐', 100, 15, 6, 3, '高蛋白零食'),
('蛋白棒', '高蛋白', '加餐', 180, 20, 25, 5, '运动后补充');
