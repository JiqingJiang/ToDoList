# 待办事项管理系统（ToDoList）

## 项目简介

这是一个基于 **Spring Boot + Vue 3** 的前后端分离项目，实现了完整的待办事项管理功能。项目采用SSM框架（Spring + SpringMVC + MyBatis），麻雀虽小，五脏俱全，是学习前后端分离开发的最佳实践案例。

## 技术栈

### 后端技术
- **Spring Boot 3.5.6** - 快速开发框架
- **MyBatis 3.0.3** - ORM持久层框架
- **MySQL 8.0+** - 关系型数据库
- **Redis** - 缓存数据库（可选）
- **JWT** - Token认证
- **Lombok** - 简化Java代码
- **Maven** - 项目构建工具

### 前端技术
- **Vue 3** - 渐进式JavaScript框架
- **Element Plus** - Vue 3 UI组件库
- **Vite** - 前端构建工具
- **Axios** - HTTP请求库
- **Pinia** - 状态管理
- **Vue Router** - 路由管理

## 项目结构

```
ToDoList/
├── src/main/java/org/example/todolist/
│   ├── controller/          # 控制层
│   │   ├── UserController.java
│   │   └── TodoController.java
│   ├── service/            # 业务逻辑层
│   │   ├── UserService.java
│   │   └── TodoService.java
│   ├── mapper/             # 数据访问层
│   │   ├── UserMapper.java
│   │   └── TodoMapper.java
│   ├── entity/             # 实体类
│   │   ├── User.java
│   │   └── Todo.java
│   ├── dto/                # 数据传输对象
│   │   ├── LoginDTO.java
│   │   ├── RegisterDTO.java
│   │   └── TodoDTO.java
│   ├── common/             # 公共类
│   │   ├── Result.java            # 统一响应结果
│   │   ├── BusinessException.java  # 业务异常
│   │   └── GlobalExceptionHandler.java # 全局异常处理
│   ├── config/             # 配置类
│   │   └── WebConfig.java
│   ├── interceptor/        # 拦截器
│   │   └── AuthInterceptor.java
│   └── util/               # 工具类
│       └── JwtUtil.java
├── src/main/resources/
│   ├── mapper/             # MyBatis XML映射
│   │   ├── UserMapper.xml
│   │   └── TodoMapper.xml
│   ├── application.yml     # 应用配置
│   └── schema.sql          # 数据库脚本
├── frontend/               # Vue前端项目
│   ├── src/
│   │   ├── views/          # 页面组件
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   └── Home.vue
│   │   ├── stores/         # 状态管理
│   │   │   └── user.js
│   │   ├── router/         # 路由配置
│   │   │   └── index.js
│   │   ├── api/            # API接口
│   │   │   └── index.js
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
└── docs/                   # 文档目录
    ├── database.md         # 数据库设计文档
    └── api.md              # API接口文档
```

## 功能特性

### 用户功能
- ✅ 用户注册
- ✅ 用户登录
- ✅ JWT Token认证
- ✅ 获取用户信息

### 待办事项功能
- ✅ 创建待办事项
- ✅ 查看待办事项列表
- ✅ 根据状态筛选（全部/未完成/已完成）
- ✅ 编辑待办事项
- ✅ 删除待办事项
- ✅ 更新待办事项状态（完成/未完成）
- ✅ 待办事项优先级设置（普通/重要/紧急）
- ✅ 截止日期设置

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- Redis（可选）

### 后端启动

1. **克隆项目**
```bash
git clone <repository-url>
cd ToDoList
```

2. **创建数据库**
```bash
# 登录MySQL
mysql -u root -p

# 执行数据库初始化脚本
source src/main/resources/schema.sql
```

3. **修改配置**
编辑 `src/main/resources/application.yml`，修改数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/todolist?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

4. **启动后端**
```bash
# 使用Maven启动
mvn spring-boot:run

# 或者使用IDE运行 ToDoListApplication.java
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **启动开发服务器**
```bash
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

3. **构建生产版本**
```bash
npm run build
```

## 测试账号

系统已预置测试账号，可直接登录：

- **用户名**：admin
- **密码**：admin123

## 📚 学习文档（完整学习计划）

本项目提供了**系统化的学习文档**，采用苏格拉底式提问法引导学习：

### 🎯 快速开始
- **[开始学习](docs/00-开始学习.md)** - 学习导航和快速通道
- **[学习计划](docs/学习计划.md)** - 完整的7-10天学习计划

### 📖 核心学习文档
1. **[Day 1: 架构认知](docs/01-架构认知.md)** - 理解项目整体架构（必读⭐⭐⭐⭐⭐）
2. **[Day 2: 数据库与MyBatis](docs/02-数据库与MyBatis.md)** - 数据库设计和ORM原理（必读⭐⭐⭐⭐⭐）
3. **[Day 8-9: 面试题库](docs/08-面试题库.md)** - 50+高频面试题和答题技巧（必读⭐⭐⭐⭐⭐）

### 📄 参考文档
- **[数据库设计文档](docs/database.md)** - 详细的表结构和索引设计
- **[API接口文档](docs/api.md)** - 完整的API文档

### 🎓 学习时间
- **快速通道**（有经验）：约4小时
- **完整学习**（新手）：7-10天，每天2-3小时

### 💡 学习亮点
- ✅ 苏格拉底式提问引导主动思考
- ✅ 从架构到代码，由浅入深
- ✅ 面试官视角的高频题库
- ✅ 实战项目经验总结

## API接口

详细的API接口文档请查看：[docs/api.md](docs/api.md)

## 数据库设计

详细的数据库设计文档请查看：[docs/database.md](docs/database.md)

## 项目亮点

1. **完整的前后端分离架构** - 前后端通过RESTful API通信，职责清晰
2. **JWT Token认证** - 实现了完整的用户认证和授权机制
3. **统一异常处理** - 全局异常处理器，统一响应格式
4. **MyBatis XML映射** - 完整的MyBatis配置和SQL映射
5. **拦截器机制** - 实现Token验证拦截器
6. **跨域配置** - 解决前后端分离的跨域问题
7. **参数校验** - 使用Validation进行参数校验
8. **响应式UI** - 基于Element Plus的现代化界面
9. **状态管理** - 使用Pinia进行全局状态管理
10. **路由守卫** - 实现登录状态验证

## 学习要点

### 后端学习要点
- Spring Boot自动配置原理
- MyBatis的使用和配置
- RESTful API设计规范
- JWT Token的生成和验证
- 拦截器的使用
- 全局异常处理
- 统一响应结果封装
- 参数校验

### 前端学习要点
- Vue 3 Composition API
- Vite构建工具
- Vue Router路由配置
- Pinia状态管理
- Axios请求拦截器
- Element Plus组件库
- 前后端数据交互

## 后续优化建议

1. **安全性增强**
   - 使用BCrypt对密码进行加密
   - 添加登录失败次数限制
   - 实现Token刷新机制

2. **功能扩展**
   - 添加待办事项分类/标签
   - 实现待办事项搜索功能
   - 添加待办事项提醒功能
   - 支持文件附件上传

3. **性能优化**
   - 使用Redis缓存用户信息
   - 实现分页查询
   - 添加数据库索引优化

4. **代码质量**
   - 编写单元测试
   - 添加API文档（Swagger）
   - 添加日志系统

## 常见问题

### Q: 启动后端时报数据库连接错误？
A: 请检查 `application.yml` 中的数据库配置是否正确，确保MySQL服务已启动。

### Q: 前端请求后端接口404？
A: 检查后端是否正常启动，以及 `vite.config.js` 中的代理配置是否正确。

### Q: 登录后无法访问待办事项？
A: 检查浏览器控制台是否有Token相关错误，清除浏览器LocalStorage后重新登录。

## 开源协议

MIT License

## 效果展示

![](./docs/img/首页.png)
![](./docs/img/注册页.png)
![](./docs/img/编辑页.png)
![](./docs/img/登陆之后的主页.png)

---

**⭐ 如果这个项目对你有帮助，欢迎Star！**
