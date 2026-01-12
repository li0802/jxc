import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'

const instance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api'
})

instance.interceptors.request.use(config => {
  const auth = useAuthStore()
  if (!auth.token) auth.restore()
  if (auth.token) {
    config.headers.Authorization = 'Bearer ' + auth.token
  }
  return config
})

instance.interceptors.response.use(
  (res) => res,
  (err) => {
    const status = err.response?.status
    const url = err.config?.url || ''

    if (status === 401) {
      // 登录接口 401 只提示，不登出
      if (url.includes('/auth/login')) {
        ElMessage.error({
          message: err.response?.data?.message || '账号或密码错误',
          duration: 1500,
        })
        return Promise.reject(err)
      }

      const auth = useAuthStore()
      if (auth.isAuthed) {
        ElMessage.error({
          message: '登录已过期，请重新登录',
          duration: 1500,
        })
      }
      auth.logout()
    } else if (status === 403) {
      // 403 只提示无权限，不自动退出登录，避免误伤报表等页面
      ElMessage.error({
        message: err.response?.data?.message || '没有权限执行此操作',
        duration: 1500,
      })
    } else {
      ElMessage.error({
        message: err.response?.data?.message || '请求失败',
        duration: 1500,
      })
    }

    return Promise.reject(err)
  }
)

export default instance
