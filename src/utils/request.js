import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'

const instance = axios.create({
  baseURL: 'http://localhost:8080/api'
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

    if (status === 401 || status === 403) {
      // 登录接口的 401 只提示，不登出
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

