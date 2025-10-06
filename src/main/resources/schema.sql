-- 创建数据库
CREATE DATABASE IF NOT EXISTS todolist DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE todolist;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    `email` VARCHAR(100) COMMENT '邮箱',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 待办事项表
CREATE TABLE IF NOT EXISTS `todo` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '待办事项ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '待办事项标题',
    `description` TEXT COMMENT '详细描述',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未完成，1-已完成',
    `priority` TINYINT DEFAULT 0 COMMENT '优先级：0-普通，1-重要，2-紧急',
    `due_date` DATETIME COMMENT '截止日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`),
    INDEX idx_status (`status`),
    INDEX idx_priority (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办事项表';

-- 插入测试数据
-- 注意：首次运行时，请先删除这行注释并手动插入，或者通过注册功能创建用户
-- 下面的密码已经是BCrypt加密后的值，对应明文密码: admin123
INSERT INTO `user` (`username`, `password`, `email`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@example.com')
ON DUPLICATE KEY UPDATE username=username;

INSERT INTO `todo` (`user_id`, `title`, `description`, `status`, `priority`, `due_date`) VALUES
(1, '学习Spring Boot', '完成Spring Boot基础教程', 0, 1, '2025-10-15 18:00:00'),
(1, '完成项目文档', '编写项目的README和API文档', 0, 2, '2025-10-10 12:00:00'),
(1, '代码评审', '对上周的代码进行评审', 1, 0, '2025-10-05 17:00:00');