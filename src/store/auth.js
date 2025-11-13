// src/store/auth.js
import { defineStore } from 'pinia'
import axios from '@/utils/request'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    role: null,
    token: null,
    scopes: [] // 按钮级权限点
  }),

  getters: {
    isAuthed: (s) => !!s.token
  },

  actions: {
    // 登录：调用后端 /api/auth/login
    async login(payload) {
      try {
        const { data } = await axios.post('/auth/login', payload)
        // 后端建议返回：token / username / name / role / (可选)permissions
        this.token = data.token
        this.user = { name: data.name, username: data.username }
        this.role = data.role

        // 如果后端已经返回 permissions，就直接用后端的
        if (Array.isArray(data.permissions) && data.permissions.length) {
          this.scopes = data.permissions
        } else {
          // 否则在前端先简单根据角色赋权（开发阶段可以放开，后面再收紧）
          if (this.role === 'admin') {
            this.scopes = ['*'] // 管理员全部放开
          } else {
            // 员工角色：也允许创建采购/销售订单，避免你现在的 403
            this.scopes = [
              'purchase.order.read',
              'purchase.order.create',
              'purchase.order.delete',
              'sales.order.read',
              'sales.order.create',
              'inventory.read'
            ]
          }
        }

        // 本地持久化
        localStorage.setItem('token', this.token)
        localStorage.setItem('role', this.role)
        localStorage.setItem('user', JSON.stringify(this.user))
        localStorage.setItem('scopes', JSON.stringify(this.scopes))

        return true
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '登录失败')
        return false
      }
    },

    // 刷新页面时从 localStorage 恢复
    restore() {
      const t = localStorage.getItem('token')
      if (!t) return
      this.token = t
      this.role = localStorage.getItem('role')
      const u = localStorage.getItem('user')
      this.user = u ? JSON.parse(u) : null
      const s = localStorage.getItem('scopes')
      if (s) {
        this.scopes = JSON.parse(s)
      } else {
        // 如果以前没保存过 scopes，就按角色重新给一次
        this.scopes = this.role === 'admin'
          ? ['*']
          : [
              'purchase.order.read',
              'purchase.order.create',
              'purchase.order.delete',
              'sales.order.read',
              'sales.order.create',
              'inventory.read'
            ]
      }
    },

    // 退出登录
    logout() {
      this.user = null
      this.role = null
      this.token = null
      this.scopes = []
      localStorage.clear()
      window.location.href = '/login'
    },

    // 判断是否有某个权限点（v-perm 用）
    has(scope) {
      return this.scopes.includes('*') || this.scopes.includes(scope)
    }
  }
})
