import axios from 'axios'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const user = useUserStore()
  config.headers = config.headers || {}
  ;(config.headers as any).Accept = 'application/json'
  if (user.token) (config.headers as any).Authorization = `Bearer ${user.token}`
  return config
})

http.interceptors.response.use(
  (res) => {
    if ((res.data as any)?.code && (res.data as any).code !== 'OK') {
      const msg = (res.data as any).message || 'Request Error'
      ElMessage.error(msg)
      return Promise.reject(new Error(msg))
    }
    return (res.data as any)?.data ?? res.data
  },
  (err) => {
    const status = err?.response?.status
    const msg = err?.response?.data?.message || err.message || 'Network Error'
    if (status === 401) {
      try {
        // 清理登录态并引导到登录页
        const user = useUserStore()
        user.logout()
        if (typeof window !== 'undefined') {
          const redirect = encodeURIComponent(window.location.pathname + window.location.search)
          window.location.href = `/login?redirect=${redirect}`
        }
      } catch {}
    }
    ElMessage.error(msg)
    return Promise.reject(err)
  },
)

export default http
