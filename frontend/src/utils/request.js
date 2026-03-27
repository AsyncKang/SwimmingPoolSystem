import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      // 401 未授权，需要登录，自动显示错误并跳转
      if (res.code === 401) {
        ElMessage.error(res.message || '未授权，请重新登录')
        localStorage.removeItem('token')
        router.push('/login')
        return Promise.reject(new Error(res.message || '未授权，请重新登录'))
      }
      // 其他错误（包括业务错误400），不在这里自动显示，让组件自己处理
      // 这样组件可以根据需要自定义错误提示
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    // 网络错误或服务器错误（500），自动显示
    // 业务错误（400）已经在 response.data 中处理，不会到这里
    if (error.response && error.response.status >= 500) {
      ElMessage.error(error.response.data?.message || error.message || '服务器错误')
    } else if (!error.response) {
      // 网络错误
      ElMessage.error('网络错误，请检查网络连接')
    }
    // 业务错误（400）不在这里显示，让组件处理
    return Promise.reject(error)
  }
)

export default service

