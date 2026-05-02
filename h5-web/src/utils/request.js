import axios from 'axios'
import { showToast, showDialog } from 'vant'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('h5_token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      showToast(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    console.error('Response error:', error)
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        showDialog({
          title: '提示',
          message: '登录已过期，请重新登录'
        }).then(() => {
          localStorage.removeItem('h5_token')
          router.push('/login')
        })
      } else {
        showToast(error.response.data?.message || '请求失败')
      }
    } else {
      showToast('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request
