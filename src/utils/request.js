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

    if (status === 401 || status === 403) {
      const auth = useAuthStore()
      if (auth.isAuthed) {
        ElMessage.error('登录已过期，请重新登录')
      }
      auth.logout()
    } else {
      ElMessage.error(err.response?.data?.message || '请求失败')
    }

    return Promise.reject(err)
  }
)


export default instance
