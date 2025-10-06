# API接口文档

## 基本信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: JWT Token (Bearer Token)
- **数据格式**: JSON
- **字符编码**: UTF-8

## 统一响应格式

### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 失败响应

```json
{
  "code": 500,
  "message": "错误信息",
  "data": null
}
```

### 状态码说明

| 状态码 | 说明 |
|-------|------|
| 200 | 请求成功 |
| 400 | 参数错误 |
| 401 | 未登录或Token过期 |
| 403 | 无权限访问 |
| 500 | 服务器错误 |

---

## 用户相关接口

### 1. 用户注册

**接口地址**: `/user/register`

**请求方式**: `POST`

**是否需要认证**: 否

#### 请求参数

```json
{
  "username": "testuser",
  "password": "123456",
  "email": "test@example.com"
}
```

| 参数名 | 类型 | 必填 | 说明 | 校验规则 |
|--------|------|------|------|----------|
| username | String | 是 | 用户名 | 3-50个字符 |
| password | String | 是 | 密码 | 6-20个字符 |
| email | String | 否 | 邮箱 | 符合邮箱格式 |

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败**
```json
{
  "code": 500,
  "message": "用户名已存在",
  "data": null
}
```

---

### 2. 用户登录

**接口地址**: `/user/login`

**请求方式**: `POST`

**是否需要认证**: 否

#### 请求参数

```json
{
  "username": "admin",
  "password": "admin123"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "userId": 1,
    "username": "admin",
    "email": "admin@example.com"
  }
}
```

**失败**
```json
{
  "code": 500,
  "message": "用户名或密码错误",
  "data": null
}
```

---

### 3. 获取当前用户信息

**接口地址**: `/user/info`

**请求方式**: `GET`

**是否需要认证**: 是

#### 请求头

```
Authorization: Bearer {token}
```

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "createTime": "2025-10-01T10:00:00"
  }
}
```

---

## 待办事项相关接口

> 注意：以下所有接口都需要在请求头中携带Token进行认证

### 4. 获取所有待办事项

**接口地址**: `/todo/list`

**请求方式**: `GET`

**是否需要认证**: 是

#### 请求头

```
Authorization: Bearer {token}
```

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "title": "学习Spring Boot",
      "description": "完成Spring Boot基础教程",
      "status": 0,
      "priority": 1,
      "dueDate": "2025-10-15T18:00:00",
      "createTime": "2025-10-01T10:00:00",
      "updateTime": "2025-10-01T10:00:00"
    },
    {
      "id": 2,
      "userId": 1,
      "title": "完成项目文档",
      "description": "编写项目的README和API文档",
      "status": 0,
      "priority": 2,
      "dueDate": "2025-10-10T12:00:00",
      "createTime": "2025-10-01T11:00:00",
      "updateTime": "2025-10-01T11:00:00"
    }
  ]
}
```

#### 数据字段说明

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 待办事项ID |
| userId | Long | 用户ID |
| title | String | 标题 |
| description | String | 描述 |
| status | Integer | 状态：0-未完成，1-已完成 |
| priority | Integer | 优先级：0-普通，1-重要，2-紧急 |
| dueDate | DateTime | 截止日期 |
| createTime | DateTime | 创建时间 |
| updateTime | DateTime | 更新时间 |

---

### 5. 根据状态获取待办事项

**接口地址**: `/todo/list/{status}`

**请求方式**: `GET`

**是否需要认证**: 是

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 状态：0-未完成，1-已完成 |

#### 请求示例

```
GET /todo/list/0
Authorization: Bearer {token}
```

#### 响应示例

同"获取所有待办事项"，返回符合状态条件的待办事项列表

---

### 6. 根据ID获取待办事项详情

**接口地址**: `/todo/{id}`

**请求方式**: `GET`

**是否需要认证**: 是

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 待办事项ID |

#### 请求示例

```
GET /todo/1
Authorization: Bearer {token}
```

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "userId": 1,
    "title": "学习Spring Boot",
    "description": "完成Spring Boot基础教程",
    "status": 0,
    "priority": 1,
    "dueDate": "2025-10-15T18:00:00",
    "createTime": "2025-10-01T10:00:00",
    "updateTime": "2025-10-01T10:00:00"
  }
}
```

**失败**
```json
{
  "code": 403,
  "message": "无权访问此待办事项",
  "data": null
}
```

---

### 7. 创建待办事项

**接口地址**: `/todo`

**请求方式**: `POST`

**是否需要认证**: 是

#### 请求头

```
Authorization: Bearer {token}
Content-Type: application/json
```

#### 请求参数

```json
{
  "title": "新的待办事项",
  "description": "这是一个新的待办事项",
  "priority": 1,
  "dueDate": "2025-10-20 18:00:00"
}
```

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| title | String | 是 | 标题 | - |
| description | String | 否 | 描述 | null |
| priority | Integer | 否 | 优先级：0-普通，1-重要，2-紧急 | 0 |
| dueDate | DateTime | 否 | 截止日期（格式：yyyy-MM-dd HH:mm:ss） | null |

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 3,
    "userId": 1,
    "title": "新的待办事项",
    "description": "这是一个新的待办事项",
    "status": 0,
    "priority": 1,
    "dueDate": "2025-10-20T18:00:00",
    "createTime": "2025-10-06T15:30:00",
    "updateTime": "2025-10-06T15:30:00"
  }
}
```

---

### 8. 更新待办事项

**接口地址**: `/todo`

**请求方式**: `PUT`

**是否需要认证**: 是

#### 请求头

```
Authorization: Bearer {token}
Content-Type: application/json
```

#### 请求参数

```json
{
  "id": 1,
  "title": "更新后的标题",
  "description": "更新后的描述",
  "status": 1,
  "priority": 2,
  "dueDate": "2025-10-25 18:00:00"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 待办事项ID |
| title | String | 是 | 标题 |
| description | String | 否 | 描述 |
| status | Integer | 否 | 状态 |
| priority | Integer | 否 | 优先级 |
| dueDate | DateTime | 否 | 截止日期 |

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败**
```json
{
  "code": 500,
  "message": "更新失败",
  "data": null
}
```

---

### 9. 删除待办事项

**接口地址**: `/todo/{id}`

**请求方式**: `DELETE`

**是否需要认证**: 是

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 待办事项ID |

#### 请求示例

```
DELETE /todo/1
Authorization: Bearer {token}
```

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败**
```json
{
  "code": 500,
  "message": "删除失败或无权删除",
  "data": null
}
```

---

### 10. 更新待办事项状态

**接口地址**: `/todo/{id}/status/{status}`

**请求方式**: `PUT`

**是否需要认证**: 是

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 待办事项ID |
| status | Integer | 是 | 新状态：0-未完成，1-已完成 |

#### 请求示例

```
PUT /todo/1/status/1
Authorization: Bearer {token}
```

#### 响应示例

**成功**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败**
```json
{
  "code": 500,
  "message": "更新状态失败或无权操作",
  "data": null
}
```

---

## 错误码说明

### 业务错误码

| 错误码 | 说明 | 解决方案 |
|--------|------|---------|
| 400 | 参数校验失败 | 检查请求参数是否符合要求 |
| 401 | 未登录或Token过期 | 重新登录获取新Token |
| 403 | 无权限访问 | 检查是否有权限访问该资源 |
| 500 | 服务器内部错误 | 联系管理员或查看服务器日志 |

### 常见错误信息

| 错误信息 | 原因 | 解决方案 |
|---------|------|---------|
| "用户名已存在" | 注册时用户名重复 | 更换其他用户名 |
| "用户名或密码错误" | 登录凭证不正确 | 检查用户名和密码 |
| "未登录" | 请求头未携带Token | 添加Authorization请求头 |
| "Token无效或已过期" | Token验证失败 | 重新登录获取新Token |
| "待办事项不存在" | 查询的ID不存在 | 检查ID是否正确 |
| "无权访问此待办事项" | 访问其他用户的待办事项 | 只能访问自己的待办事项 |

---

## 接口调用示例

### 使用cURL

#### 1. 用户登录
```bash
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### 2. 获取待办事项列表
```bash
curl -X GET http://localhost:8080/api/todo/list \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

#### 3. 创建待办事项
```bash
curl -X POST http://localhost:8080/api/todo \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "title": "新任务",
    "description": "任务描述",
    "priority": 1
  }'
```

### 使用JavaScript (Axios)

```javascript
// 登录
const loginResponse = await axios.post('/api/user/login', {
  username: 'admin',
  password: 'admin123'
});

const token = loginResponse.data.data.token;

// 设置全局请求头
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

// 获取待办事项
const todosResponse = await axios.get('/api/todo/list');

// 创建待办事项
const createResponse = await axios.post('/api/todo', {
  title: '新任务',
  description: '任务描述',
  priority: 1,
  dueDate: '2025-10-20 18:00:00'
});
```

---

## 注意事项

1. **Token有效期**：Token默认有效期为7天，过期后需要重新登录
2. **时间格式**：所有时间字段统一使用ISO 8601格式（`yyyy-MM-ddTHH:mm:ss`）
3. **权限控制**：用户只能操作自己创建的待办事项
4. **参数校验**：所有必填参数都会进行校验，不符合规则会返回400错误
5. **跨域配置**：后端已配置CORS，允许跨域请求

---

## 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| v1.0 | 2025-10-06 | 初始版本，包含用户和待办事项的基本功能 |

---

## 联系方式

如有问题或建议，请提交Issue或Pull Request。
