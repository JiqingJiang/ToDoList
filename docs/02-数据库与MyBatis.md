# Day 2: 数据库设计与MyBatis映射

> **学习目标**：理解数据库设计原则和MyBatis的ORM映射机制
>
> **学习时长**：2-3小时
>
> **核心能力**：能够独立设计表结构，理解MyBatis工作原理

---

## 🤔 苏格拉底式引导：从数据开始思考

---

## 第一层思考：为什么需要两张表？

### 问题1：为什么不能用一张表存储所有数据？

<details>
<summary>💭 思考：如果只有一张表会怎样？</summary>

**反面教材（单表设计）**：
```sql
CREATE TABLE all_data (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(100),
    email VARCHAR(100),
    todo_title VARCHAR(200),
    todo_description TEXT,
    todo_status TINYINT,
    ...
);
```

**问题**：
```
用户admin的数据：
┌────┬──────────┬─────────┬────────────────┬──────────────┐
│ id │ username │ password│ todo_title     │ todo_status  │
├────┼──────────┼─────────┼────────────────┼──────────────┤
│ 1  │ admin    │ xxx     │ 学习Spring     │ 0            │
│ 2  │ admin    │ xxx     │ 完成项目文档    │ 0            │
│ 3  │ admin    │ xxx     │ 代码评审        │ 1            │
└────┴──────────┴─────────┴────────────────┴──────────────┘
```

**致命缺陷**：
- ❌ **数据冗余**：admin的用户名和密码重复存储了3次
- ❌ **更新异常**：如果修改密码，需要更新3行数据
- ❌ **插入异常**：新注册用户没有待办事项时，todo字段为空
- ❌ **删除异常**：删除所有待办事项后，用户信息也丢失

**正确设计（分表）**：
```sql
-- 用户表（一个用户一条记录）
user表：
┌────┬──────────┬─────────┬────────────────┐
│ id │ username │ password│ email          │
├────┼──────────┼─────────┼────────────────┤
│ 1  │ admin    │ xxx     │ admin@test.com │
└────┴──────────┴─────────┴────────────────┘

-- 待办事项表（一个待办一条记录）
todo表：
┌────┬─────────┬────────────────┬────────┐
│ id │ user_id │ title          │ status │
├────┼─────────┼────────────────┼────────┤
│ 1  │ 1       │ 学习Spring     │ 0      │
│ 2  │ 1       │ 完成项目文档    │ 0      │
│ 3  │ 1       │ 代码评审        │ 1      │
└────┴─────────┴────────────────┴────────┘
```

**优势**：
- ✅ **无冗余**：用户信息只存储一次
- ✅ **易更新**：修改密码只需更新user表一条记录
- ✅ **易扩展**：新增用户不需要待办事项
- ✅ **符合范式**：满足数据库第三范式

**数据库范式（简单理解）**：
- **第一范式（1NF）**：每个字段都是原子性的，不可再分
- **第二范式（2NF）**：非主键字段完全依赖主键
- **第三范式（3NF）**：非主键字段不依赖其他非主键字段

**面试回答模板**：
> "我们使用两张表是为了避免数据冗余和异常。user表存储用户基本信息，todo表存储待办事项，
> 通过user_id外键关联。这样设计符合数据库第三范式，避免了更新异常、插入异常和删除异常。
> 比如修改用户密码时，只需要更新user表的一条记录，而不需要更新所有待办事项记录。"

</details>

---

### 问题2：为什么要建立外键约束？不建会怎样？

<details>
<summary>💭 思考：外键的作用是什么？</summary>

**外键定义**：
```sql
CREATE TABLE todo (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    ...
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);
```

**外键的三大作用**：

**1. 数据完整性保护**
```sql
-- ❌ 没有外键时，可以插入不存在的用户ID
INSERT INTO todo (user_id, title) VALUES (999, '测试');  -- 成功，但user_id=999不存在

-- ✅ 有外键时，会报错
ERROR: Cannot add or update a child row: a foreign key constraint fails
```

**2. 级联删除**
```sql
-- ON DELETE CASCADE 的作用：
DELETE FROM user WHERE id = 1;

-- 自动删除该用户的所有待办事项
-- 不需要手动：DELETE FROM todo WHERE user_id = 1;
```

**3. 级联更新**
```sql
-- ON UPDATE CASCADE 的作用：
UPDATE user SET id = 100 WHERE id = 1;

-- todo表中所有 user_id = 1 的记录自动更新为 user_id = 100
```

**实际项目中的权衡**：

| 场景 | 是否使用外键 | 原因 |
|------|-------------|------|
| 小型项目 | ✅ 推荐 | 数据库层面保证一致性 |
| 大型互联网项目 | ❌ 不用 | 影响性能，改用应用层控制 |
| 金融系统 | ✅ 必须 | 数据一致性要求极高 |

**我们项目的选择**：
```sql
FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
```
原因：
- 学习项目，数据一致性优先
- 用户删除时，自动清理其待办事项（符合业务逻辑）
- 防止脏数据（user_id指向不存在的用户）

**面试回答模板**：
> "外键约束的主要作用是保证数据完整性和一致性。在我们的项目中，todo表的user_id字段
> 引用user表的id字段，并设置了ON DELETE CASCADE。这样可以防止插入不存在的用户ID，
> 同时当用户被删除时，自动删除其所有待办事项，避免产生孤儿数据。
> 不过在大型互联网项目中，为了性能考虑，通常会去掉外键，改由应用层保证数据一致性。"

</details>

---

## 第二层思考：索引设计

### 问题3：为什么要在某些字段上建索引？

<details>
<summary>💭 思考：如果不建索引会怎样？</summary>

**索引的本质**：就像书的目录，帮助快速定位数据

**我们的索引设计**：
```sql
-- user表
CREATE TABLE user (
    id BIGINT PRIMARY KEY,           -- 主键索引（自动）
    username VARCHAR(50) UNIQUE,     -- 唯一索引
    ...
    INDEX idx_username (username)    -- 普通索引
);

-- todo表
CREATE TABLE todo (
    id BIGINT PRIMARY KEY,           -- 主键索引（自动）
    user_id BIGINT,
    status TINYINT,
    priority TINYINT,
    ...
    INDEX idx_user_id (user_id),     -- 普通索引
    INDEX idx_status (status),       -- 普通索引
    INDEX idx_priority (priority)    -- 普通索引
);
```

**性能对比**：

**场景1：根据username查询用户**
```sql
SELECT * FROM user WHERE username = 'admin';

-- 没有索引：全表扫描，时间复杂度 O(n)
-- 扫描 1,000,000 条记录 → 耗时 500ms

-- 有索引：B+树查找，时间复杂度 O(log n)
-- 只需 log(1,000,000) ≈ 20 次比较 → 耗时 5ms

-- 性能提升：100倍！
```

**场景2：查询某用户的所有待办事项**
```sql
SELECT * FROM todo WHERE user_id = 1;

-- 没有索引：全表扫描
-- 100,000 条待办 → 耗时 200ms

-- 有 idx_user_id 索引：
-- 直接定位到user_id=1的记录 → 耗时 2ms

-- 性能提升：100倍！
```

**索引的代价**：
- ❌ 占用额外存储空间
- ❌ 插入/更新/删除时需要维护索引（变慢）
- ❌ 索引过多会降低写入性能

**索引设计原则**：

1. **在WHERE条件字段上建索引**
```sql
-- 常用查询
SELECT * FROM todo WHERE user_id = 1;  -- ✅ 应该在user_id上建索引
SELECT * FROM todo WHERE status = 0;   -- ✅ 应该在status上建索引
```

2. **唯一性字段建唯一索引**
```sql
-- username必须唯一
username VARCHAR(50) UNIQUE  -- ✅ 唯一索引，保证唯一性
```

3. **不在频繁更新的字段上建索引**
```sql
-- update_time每次更新都会变
-- ⚠️ 不建议建索引，因为每次更新都要重新维护索引
```

**面试回答模板**：
> "索引的作用是加速查询，原理是通过B+树结构快速定位数据。
> 在我们的项目中，user表在username上建了索引，因为登录时需要根据用户名查询；
> todo表在user_id、status、priority上建了索引，因为这些字段经常出现在WHERE条件中。
> 但索引不是越多越好，每个索引都会占用空间，并且会降低写入性能。
> 索引设计的原则是：在频繁查询的字段上建索引，在频繁更新的字段上少建或不建索引。"

</details>

---

## 第三层思考：MyBatis工作原理

### 问题4：MyBatis是如何将接口方法映射到SQL的？

<details>
<summary>💭 思考：UserMapper是接口，没有实现类，为什么能执行SQL？</summary>

**神奇的现象**：
```java
// UserMapper.java - 这只是一个接口，没有实现类
@Mapper
public interface UserMapper {
    User findByUsername(@Param("username") String username);
}

// UserService.java - 但是可以直接调用
@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;  // Spring注入的是什么？

    public User login(String username) {
        User user = userMapper.findByUsername(username);  // 这怎么执行的？
        return user;
    }
}
```

**MyBatis的魔法：动态代理**

```
1. 启动时：
   @Mapper注解 → MyBatis扫描接口
   ↓
   为每个接口创建动态代理对象（Proxy）
   ↓
   将代理对象注册到Spring容器

2. 运行时：
   userMapper.findByUsername("admin")
   ↓
   调用的不是真正的实现类，而是代理对象
   ↓
   代理对象根据方法名去XML中找对应的SQL
   ↓
   执行SQL，封装结果，返回

3. 映射规则：
   接口全限定名 = XML的namespace
   org.example.todolist.mapper.UserMapper
   ↓
   方法名 = SQL的id
   findByUsername
   ↓
   参数 = SQL的参数
   @Param("username") → #{username}
```

**完整流程图**：
```
┌─────────────────────────────────────────────────────────┐
│  UserService.java                                       │
│  userMapper.findByUsername("admin")                     │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  MyBatis动态代理对象（MapperProxy）                      │
│  1. 拦截方法调用                                         │
│  2. 解析方法签名                                         │
│  3. 定位到XML的SQL语句                                   │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  UserMapper.xml                                         │
│  <select id="findByUsername" resultMap="UserResultMap">│
│      SELECT * FROM user WHERE username = #{username}    │
│  </select>                                              │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  MyBatis核心处理                                         │
│  1. 替换占位符：#{username} → 'admin'                    │
│  2. 预编译SQL：PreparedStatement                        │
│  3. 执行SQL                                              │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  MySQL数据库                                             │
│  执行：SELECT * FROM user WHERE username = 'admin'      │
│  返回：ResultSet (id=1, username=admin, password=xxx)   │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  ResultMap映射                                           │
│  ResultSet → User对象                                    │
│  row.getLong("id") → user.setId(...)                   │
│  row.getString("username") → user.setUsername(...)      │
└────────────────┬────────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────────────────────────┐
│  返回User对象                                            │
│  User(id=1, username=admin, password=xxx)               │
└─────────────────────────────────────────────────────────┘
```

**关键知识点**：

**1. @Mapper注解的作用**
```java
@Mapper  // 告诉MyBatis：这是一个Mapper接口，请为我创建代理对象
public interface UserMapper {
    ...
}
```

**2. namespace的作用**
```xml
<!-- namespace必须是接口的全限定名 -->
<mapper namespace="org.example.todolist.mapper.UserMapper">
    <!-- id必须是接口的方法名 -->
    <select id="findByUsername" ...>
        ...
    </select>
</mapper>
```

**3. 参数映射**
```java
// @Param注解指定参数名
User findByUsername(@Param("username") String username);
```
```xml
<!-- 使用 #{参数名} 引用参数 -->
WHERE username = #{username}
```

**4. 结果映射**
```xml
<!-- ResultMap定义如何将数据库字段映射到Java对象 -->
<resultMap id="UserResultMap" type="org.example.todolist.entity.User">
    <id property="id" column="id"/>
    <result property="username" column="username"/>
    <result property="createTime" column="create_time"/>  <!-- 驼峰转换 -->
</resultMap>
```

**面试回答模板**：
> "MyBatis使用动态代理机制为Mapper接口生成实现类。当Spring启动时，MyBatis扫描@Mapper注解，
> 为每个接口创建代理对象并注册到容器中。当调用接口方法时，代理对象会拦截调用，
> 根据namespace和方法名找到XML中对应的SQL语句，替换参数，执行SQL，然后通过ResultMap
> 将数据库返回的ResultSet映射为Java对象。这样做的好处是我们只需要定义接口和SQL，
> 不需要写重复的JDBC代码，大大提高了开发效率。"

</details>

---

### 问题5：#{} 和 ${} 有什么区别？什么时候用哪个？

<details>
<summary>💭 思考：两者有什么安全隐患？</summary>

**核心区别**：

| 特性 | #{} | ${} |
|------|-----|-----|
| 处理方式 | 预编译（PreparedStatement） | 字符串拼接 |
| SQL注入 | ✅ 防止 | ❌ 不防止 |
| 性能 | ✅ 可缓存预编译语句 | ⚠️ 每次都编译 |
| 使用场景 | 参数值 | 表名、列名（动态SQL） |

**#{} 的工作原理**：
```xml
<!-- XML中写 -->
SELECT * FROM user WHERE username = #{username}

<!-- 实际执行 -->
PreparedStatement ps = conn.prepareStatement(
    "SELECT * FROM user WHERE username = ?"  -- 先编译，问号是占位符
);
ps.setString(1, "admin");  -- 再设置参数
ps.executeQuery();
```

**${} 的工作原理**：
```xml
<!-- XML中写 -->
SELECT * FROM user WHERE username = '${username}'

<!-- 实际执行 -->
String sql = "SELECT * FROM user WHERE username = '" + "admin" + "'";
Statement stmt = conn.createStatement();
stmt.executeQuery(sql);  -- 直接拼接字符串执行
```

**SQL注入攻击示例**：

**使用 #{} - 安全**
```java
// 用户输入：admin' OR '1'='1
userMapper.findByUsername("admin' OR '1'='1");

// 实际执行的SQL（安全）
SELECT * FROM user WHERE username = ?
-- 参数值：'admin\' OR \'1\'=\'1'  （单引号被转义）
-- 结果：查不到数据（正常）
```

**使用 ${} - 危险**
```xml
<select id="findByUsername">
    SELECT * FROM user WHERE username = '${username}'
</select>
```
```java
// 用户输入：admin' OR '1'='1
userMapper.findByUsername("admin' OR '1'='1");

// 实际执行的SQL（危险！）
SELECT * FROM user WHERE username = 'admin' OR '1'='1'
-- 结果：返回所有用户！（被攻击）
```

**${} 的正确使用场景**：

**场景1：动态表名**
```xml
<!-- 根据不同条件查询不同的表 -->
<select id="selectFromTable">
    SELECT * FROM ${tableName} WHERE id = #{id}
</select>
```
```java
// tableName = "user" 或 "todo"
mapper.selectFromTable("user", 1);
```

**场景2：动态排序**
```xml
<select id="selectUsers">
    SELECT * FROM user ORDER BY ${orderColumn} ${orderType}
</select>
```
```java
// orderColumn = "create_time", orderType = "DESC"
mapper.selectUsers("create_time", "DESC");
```

**⚠️ 安全提示**：
```java
// 使用 ${} 时，必须在应用层做白名单校验
public List<User> selectUsers(String orderColumn) {
    // ✅ 白名单校验
    if (!"id".equals(orderColumn) && !"create_time".equals(orderColumn)) {
        throw new IllegalArgumentException("Invalid order column");
    }
    return userMapper.selectUsers(orderColumn);
}
```

**面试回答模板**：
> "#{} 和 ${} 的核心区别是：#{} 使用预编译的PreparedStatement，能防止SQL注入；
> ${} 是直接字符串拼接，有SQL注入风险。
> 一般情况下应该使用 #{}，只有在动态表名、动态列名、ORDER BY等场景下才使用 ${}，
> 并且必须在应用层做白名单校验。
> 比如我们的项目中，查询用户时使用 #{username}，这样即使用户输入恶意字符串，
> 也会被当作普通字符串处理，不会改变SQL结构。"

</details>

---

## 第四层思考：复杂查询

### 问题6：如何实现动态SQL？

<details>
<summary>💭 思考：更新待办事项时，如果某些字段为null，不应该更新，如何实现？</summary>

**问题场景**：
```java
// 用户只想更新title和priority，不想更新description
TodoDTO dto = new TodoDTO();
dto.setId(1L);
dto.setTitle("新标题");
dto.setPriority(2);
dto.setDescription(null);  // 不想更新这个字段
```

**错误的做法**：
```xml
<update id="update">
    UPDATE todo SET
        title = #{title},
        description = #{description},  <!-- 会把description设置为NULL！ -->
        priority = #{priority}
    WHERE id = #{id}
</update>
```

**正确的做法：使用 <if> 标签**
```xml
<update id="update">
    UPDATE todo
    <set>
        <if test="title != null">title = #{title},</if>
        <if test="description != null">description = #{description},</if>
        <if test="status != null">status = #{status},</if>
        <if test="priority != null">priority = #{priority},</if>
        <if test="dueDate != null">due_date = #{dueDate},</if>
    </set>
    WHERE id = #{id} AND user_id = #{userId}
</update>
```

**生成的SQL（根据参数动态变化）**：
```sql
-- 如果只有title和priority不为null
UPDATE todo SET title = ?, priority = ? WHERE id = ? AND user_id = ?

-- 如果所有字段都不为null
UPDATE todo SET title = ?, description = ?, status = ?, priority = ?, due_date = ?
WHERE id = ? AND user_id = ?
```

**MyBatis常用动态SQL标签**：

**1. <if> - 条件判断**
```xml
<select id="findTodos">
    SELECT * FROM todo WHERE user_id = #{userId}
    <if test="status != null">
        AND status = #{status}
    </if>
    <if test="priority != null">
        AND priority = #{priority}
    </if>
</select>
```

**2. <choose><when><otherwise> - 多条件分支（类似switch）**
```xml
<select id="findTodos">
    SELECT * FROM todo WHERE user_id = #{userId}
    <choose>
        <when test="status != null">
            AND status = #{status}
        </when>
        <when test="priority != null">
            AND priority = #{priority}
        </when>
        <otherwise>
            AND create_time > DATE_SUB(NOW(), INTERVAL 7 DAY)
        </otherwise>
    </choose>
</select>
```

**3. <where> - 智能添加WHERE关键字**
```xml
<select id="findTodos">
    SELECT * FROM todo
    <where>
        <if test="userId != null">user_id = #{userId}</if>
        <if test="status != null">AND status = #{status}</if>
    </where>
</select>

<!-- 如果userId为null，status不为null：-->
<!-- SELECT * FROM todo WHERE status = ? -->
<!-- 自动去掉开头的AND -->
```

**4. <foreach> - 批量操作**
```xml
<!-- 批量插入 -->
<insert id="batchInsert">
    INSERT INTO todo (user_id, title, status)
    VALUES
    <foreach collection="list" item="todo" separator=",">
        (#{todo.userId}, #{todo.title}, #{todo.status})
    </foreach>
</insert>

<!-- IN查询 -->
<select id="findByIds">
    SELECT * FROM todo WHERE id IN
    <foreach collection="ids" item="id" open="(" close=")" separator=",">
        #{id}
    </foreach>
</select>
```

**面试回答模板**：
> "MyBatis提供了丰富的动态SQL标签来实现灵活的查询。
> 最常用的是<if>标签，可以根据参数是否为空动态拼接SQL。比如我们的更新方法，
> 使用<if>标签只更新不为空的字段，避免把字段覆盖为NULL。
> 还有<where>标签可以智能添加WHERE关键字并去掉多余的AND，<foreach>标签可以实现批量操作。
> 这些动态SQL特性让我们不需要在Java代码中拼接SQL字符串，代码更加清晰和安全。"

</details>

---

## 📝 今日总结

### 你应该掌握的核心知识

1. ✅ **数据库设计**：为什么分表、为什么建外键、为什么建索引
2. ✅ **MyBatis原理**：动态代理、namespace映射、ResultMap
3. ✅ **参数映射**：#{} vs ${}、@Param注解
4. ✅ **动态SQL**：<if>、<where>、<set>、<foreach>

### 检验学习效果

1. 能画出user和todo表的ER关系图吗？
2. 能解释MyBatis如何从接口调用到SQL执行的完整流程吗？
3. 能说出#{} 和 ${} 的区别和使用场景吗？
4. 能写出一个带动态条件的查询SQL吗？

### 明日预告

**Day 3：分层架构与依赖关系**
- Controller、Service、Mapper的职责边界在哪里？
- 为什么要用@Autowired？依赖注入的原理是什么？
- 如何测试Service层？

---

> **学习建议**：
> - 打开项目，对照XML文件理解
> - 尝试写一个新的Mapper方法
> - 思考：如果要查询"本周创建的待办事项"，SQL怎么写？

**继续加油！** 💪
