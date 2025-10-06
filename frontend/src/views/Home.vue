<template>
  <div class="home-container">
    <el-container>
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-content">
          <h2>待办事项管理系统</h2>
          <div class="user-info">
            <span>欢迎，{{ userStore.userInfo.username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>

      <!-- 主体内容 -->
      <el-main>
        <div class="main-content">
          <!-- 操作栏 -->
          <div class="action-bar">
            <el-button type="primary" @click="showAddDialog">新增待办</el-button>
            <el-radio-group v-model="filterStatus" @change="loadTodos">
              <el-radio-button :label="null">全部</el-radio-button>
              <el-radio-button :label="0">未完成</el-radio-button>
              <el-radio-button :label="1">已完成</el-radio-button>
            </el-radio-group>
          </div>

          <!-- 待办列表 -->
          <div class="todo-list" v-loading="loading">
            <el-empty v-if="todos.length === 0" description="暂无待办事项"></el-empty>

            <div v-for="todo in todos" :key="todo.id" class="todo-item">
              <el-card>
                <div class="todo-content">
                  <div class="todo-left">
                    <el-checkbox
                      :model-value="todo.status === 1"
                      @change="handleStatusChange(todo)"
                      size="large"
                    ></el-checkbox>
                    <div class="todo-info">
                      <h3 :class="{ completed: todo.status === 1 }">{{ todo.title }}</h3>
                      <p>{{ todo.description }}</p>
                      <div class="todo-meta">
                        <el-tag v-if="todo.priority === 2" type="danger" size="small">紧急</el-tag>
                        <el-tag v-else-if="todo.priority === 1" type="warning" size="small">重要</el-tag>
                        <el-tag v-else type="info" size="small">普通</el-tag>
                        <span v-if="todo.dueDate" class="due-date">
                          截止: {{ formatDate(todo.dueDate) }}
                        </span>
                      </div>
                    </div>
                  </div>

                  <div class="todo-actions">
                    <el-button size="small" @click="showEditDialog(todo)">编辑</el-button>
                    <el-button size="small" type="danger" @click="handleDelete(todo.id)">删除</el-button>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form :model="todoForm" :rules="todoRules" ref="todoFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="todoForm.title" placeholder="请输入标题"></el-input>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="todoForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          ></el-input>
        </el-form-item>

        <el-form-item label="优先级" prop="priority">
          <el-select v-model="todoForm.priority" style="width: 100%">
            <el-option label="普通" :value="0"></el-option>
            <el-option label="重要" :value="1"></el-option>
            <el-option label="紧急" :value="2"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="截止日期" prop="dueDate">
          <el-date-picker
            v-model="todoForm.dueDate"
            type="datetime"
            placeholder="选择截止日期"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          ></el-date-picker>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { todoApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

// 状态
const loading = ref(false)
const submitLoading = ref(false)
const filterStatus = ref(null)
const todos = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const todoFormRef = ref(null)

// 待办表单
const todoForm = ref({
  id: null,
  title: '',
  description: '',
  priority: 0,
  dueDate: null
})

// 表单验证规则
const todoRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

// 对话框标题
const dialogTitle = computed(() => isEdit.value ? '编辑待办' : '新增待办')

// 加载待办事项
const loadTodos = async () => {
  loading.value = true
  try {
    let res
    if (filterStatus.value === null) {
      res = await todoApi.getAllTodos()
    } else {
      res = await todoApi.getTodosByStatus(filterStatus.value)
    }
    todos.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 显示新增对话框
const showAddDialog = () => {
  isEdit.value = false
  todoForm.value = {
    id: null,
    title: '',
    description: '',
    priority: 0,
    dueDate: null
  }
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (todo) => {
  isEdit.value = true
  todoForm.value = {
    id: todo.id,
    title: todo.title,
    description: todo.description,
    priority: todo.priority,
    dueDate: todo.dueDate
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  await todoFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await todoApi.updateTodo(todoForm.value)
          ElMessage.success('更新成功')
        } else {
          await todoApi.createTodo(todoForm.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadTodos()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 状态改变
const handleStatusChange = async (todo) => {
  const newStatus = todo.status === 1 ? 0 : 1
  try {
    await todoApi.updateStatus(todo.id, newStatus)
    ElMessage.success('状态更新成功')
    loadTodos()
  } catch (error) {
    console.error(error)
  }
}

// 删除待办
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条待办事项吗？', '提示', {
      type: 'warning'
    })

    await todoApi.deleteTodo(id)
    ElMessage.success('删除成功')
    loadTodos()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 16)
}

// 页面加载时获取数据
onMounted(() => {
  loadTodos()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.header-content h2 {
  margin: 0;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.todo-list {
  min-height: 400px;
}

.todo-item {
  margin-bottom: 15px;
}

.todo-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.todo-left {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  flex: 1;
}

.todo-info {
  flex: 1;
}

.todo-info h3 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
}

.todo-info h3.completed {
  text-decoration: line-through;
  color: #999;
}

.todo-info p {
  margin: 0 0 8px 0;
  color: #666;
  font-size: 14px;
}

.todo-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.due-date {
  font-size: 12px;
  color: #999;
}

.todo-actions {
  display: flex;
  gap: 8px;
}
</style>
