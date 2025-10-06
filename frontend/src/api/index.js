import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import router from '../router'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data

    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')

      // 401: 未登录或token过期
      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        router.push('/login')
      }

      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// API接口
export const userApi = {
  // 用户登录
  login(data) {
    return request.post('/user/login', data)
  },

  // 用户注册
  register(data) {
    return request.post('/user/register', data)
  },

  // 获取用户信息
  getUserInfo() {
    return request.get('/user/info')
  }
}

export const todoApi = {
  // 获取所有待办事项
  getAllTodos() {
    return request.get('/todo/list')
  },

  // 根据状态获取待办事项
  getTodosByStatus(status) {
    return request.get(`/todo/list/${status}`)
  },

  // 获取待办事项详情
  getTodoById(id) {
    return request.get(`/todo/${id}`)
  },

  // 创建待办事项
  createTodo(data) {
    return request.post('/todo', data)
  },

  // 更新待办事项
  updateTodo(data) {
    return request.put('/todo', data)
  },

  // 删除待办事项
  deleteTodo(id) {
    return request.delete(`/todo/${id}`)
  },

  // 更新待办事项状态
  updateStatus(id, status) {
    return request.put(`/todo/${id}/status/${status}`)
  }
}

export default request
