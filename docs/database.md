# 数据库设计文档

## 数据库概述

- **数据库名称**：todolist
- **字符集**：utf8mb4
- **排序规则**：utf8mb4_unicode_ci
- **数据库引擎**：InnoDB

## 数据表设计

### 1. 用户表（user）

存储系统用户的基本信息。

#### 表结构

| 字段名 | 数据类型 | 长度 | 是否为空 | 默认值 | 说明 | 索引 |
|--------|---------|------|---------|--------|------|------|
| id | BIGINT | - | NOT NULL | AUTO_INCREMENT | 用户ID，主键 | PRIMARY KEY |
| username | VARCHAR | 50 | NOT NULL | - | 用户名，唯一 | UNIQUE, INDEX |
| password | VARCHAR | 100 | NOT NULL | - | 密码（加密存储） | - |
| email | VARCHAR | 100 | NULL | - | 邮箱地址 | - |
| create_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 创建时间 | - |

#### SQL创建语句

```sql
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    `email` VARCHAR(100) COMMENT '邮箱',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

#### 字段说明

- **id**：自增主键，唯一标识用户
- **username**：用户登录名，必须唯一，长度3-50字符
- **password**：用户密码，建议使用BCrypt加密后存储
- **email**：用户邮箱，可选字段，用于找回密码等功能
- **create_time**：用户注册时间，自动记录

#### 索引说明

- **PRIMARY KEY (id)**：主键索引，提高ID查询效率
- **UNIQUE (username)**：唯一索引，保证用户名唯一性
- **INDEX idx_username**：普通索引，优化用户名查询

---

### 2. 待办事项表（todo）

存储用户的待办事项信息。

#### 表结构

| 字段名 | 数据类型 | 长度 | 是否为空 | 默认值 | 说明 | 索引 |
|--------|---------|------|---------|--------|------|------|
| id | BIGINT | - | NOT NULL | AUTO_INCREMENT | 待办事项ID，主键 | PRIMARY KEY |
| user_id | BIGINT | - | NOT NULL | - | 用户ID，外键 | INDEX, FOREIGN KEY |
| title | VARCHAR | 200 | NOT NULL | - | 待办事项标题 | - |
| description | TEXT | - | NULL | - | 待办事项详细描述 | - |
| status | TINYINT | - | NULL | 0 | 状态：0-未完成，1-已完成 | INDEX |
| priority | TINYINT | - | NULL | 0 | 优先级：0-普通，1-重要，2-紧急 | INDEX |
| due_date | DATETIME | - | NULL | - | 截止日期 | - |
| create_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 创建时间 | - |
| update_time | DATETIME | - | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | - |

#### SQL创建语句

```sql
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
```

#### 字段说明

- **id**：自增主键，唯一标识待办事项
- **user_id**：所属用户ID，外键关联user表
- **title**：待办事项标题，必填，最长200字符
- **description**：待办事项详细描述，可选，支持长文本
- **status**：完成状态
  - 0：未完成
  - 1：已完成
- **priority**：优先级
  - 0：普通
  - 1：重要
  - 2：紧急
- **due_date**：截止日期时间，可选
- **create_time**：创建时间，自动记录
- **update_time**：最后更新时间，自动更新

#### 索引说明

- **PRIMARY KEY (id)**：主键索引
- **FOREIGN KEY (user_id)**：外键约束，关联user表，级联删除
- **INDEX idx_user_id**：优化按用户查询
- **INDEX idx_status**：优化按状态查询
- **INDEX idx_priority**：优化按优先级查询

---

## 表关系说明

### ER关系图

```
┌─────────────┐          ┌──────────────┐
│    user     │          │     todo     │
├─────────────┤          ├──────────────┤
│ id (PK)     │─────────<│ id (PK)      │
│ username    │    1:N   │ user_id (FK) │
│ password    │          │ title        │
│ email       │          │ description  │
│ create_time │          │ status       │
└─────────────┘          │ priority     │
                         │ due_date     │
                         │ create_time  │
                         │ update_time  │
                         └──────────────┘
```

### 关系说明

- **user : todo = 1 : N**（一对多）
  - 一个用户可以拥有多个待办事项
  - 一个待办事项只能属于一个用户
  - 删除用户时，级联删除该用户的所有待办事项

---

## 测试数据

### 用户测试数据

```sql
INSERT INTO `user` (`username`, `password`, `email`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@example.com');
-- 密码明文: admin123
```

### 待办事项测试数据

```sql
INSERT INTO `todo` (`user_id`, `title`, `description`, `status`, `priority`, `due_date`) VALUES
(1, '学习Spring Boot', '完成Spring Boot基础教程', 0, 1, '2025-10-15 18:00:00'),
(1, '完成项目文档', '编写项目的README和API文档', 0, 2, '2025-10-10 12:00:00'),
(1, '代码评审', '对上周的代码进行评审', 1, 0, '2025-10-05 17:00:00');
```

---

## 查询优化建议

### 常用查询场景

1. **按用户查询所有待办事项**
```sql
SELECT * FROM todo WHERE user_id = ? ORDER BY priority DESC, due_date ASC;
```
- 已建立 `idx_user_id` 索引，查询高效

2. **按用户和状态查询**
```sql
SELECT * FROM todo WHERE user_id = ? AND status = ? ORDER BY priority DESC;
```
- 可以考虑建立复合索引 `(user_id, status)` 进一步优化

3. **按优先级查询未完成事项**
```sql
SELECT * FROM todo WHERE user_id = ? AND status = 0 ORDER BY priority DESC, due_date ASC;
```
- 可以考虑建立复合索引 `(user_id, status, priority)` 优化

### 复合索引建议（可选）

如果查询量大，可以添加以下复合索引：

```sql
-- 优化按用户和状态查询
ALTER TABLE todo ADD INDEX idx_user_status (user_id, status);

-- 优化按用户、状态和优先级查询
ALTER TABLE todo ADD INDEX idx_user_status_priority (user_id, status, priority);
```

---

## 数据库维护

### 备份建议

```bash
# 备份数据库
mysqldump -u root -p todolist > todolist_backup.sql

# 恢复数据库
mysql -u root -p todolist < todolist_backup.sql
```

### 数据清理

定期清理已完成且过期的待办事项：

```sql
-- 删除30天前已完成的待办事项
DELETE FROM todo
WHERE status = 1
AND update_time < DATE_SUB(NOW(), INTERVAL 30 DAY);
```

---

## 扩展建议

### 可能的扩展字段

1. **待办事项表扩展**
   - `tags`：标签（JSON格式）
   - `attachment_url`：附件地址
   - `reminder_time`：提醒时间
   - `is_deleted`：软删除标记
   - `category_id`：分类ID

2. **新增分类表**
```sql
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `color` VARCHAR(20),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);
```

3. **新增标签表**
```sql
CREATE TABLE IF NOT EXISTS `tag` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `color` VARCHAR(20),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);

CREATE TABLE IF NOT EXISTS `todo_tag` (
    `todo_id` BIGINT NOT NULL,
    `tag_id` BIGINT NOT NULL,
    PRIMARY KEY (`todo_id`, `tag_id`),
    FOREIGN KEY (`todo_id`) REFERENCES `todo`(`id`),
    FOREIGN KEY (`tag_id`) REFERENCES `tag`(`id`)
);
```

---

## 总结

本数据库设计遵循以下原则：

1. **简洁性**：仅包含核心必要字段，易于理解和维护
2. **扩展性**：预留扩展空间，便于后续功能添加
3. **规范性**：遵循数据库设计三范式
4. **性能**：合理使用索引，优化常用查询
5. **安全性**：密码加密存储，外键约束保证数据完整性

该设计完全满足待办事项管理系统的需求，同时为未来扩展预留了空间。
