import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '../utils/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body.data
    }
    ElMessage.error(body?.msg || '请求失败')
    return Promise.reject(new Error(body?.msg || '请求失败'))
  },
  (error) => {
    const body = error.response?.data
    if (body?.code === 401) {
      clearAuth()
      ElMessage.error(body.msg || '登录已失效，请重新登录')
      window.location.href = '/login'
      return Promise.reject(error)
    }
    ElMessage.error(body?.msg || error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
