import { defineStore } from 'pinia'
import http from '@/api/http'

type Role = 'ROLE_ADMIN' | 'ROLE_USER' | string

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '' as string,
    username: '' as string,
    userId: '' as string,
    roles: [] as Role[],
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    isAdmin: (s) => s.roles.includes('ROLE_ADMIN'),
  },
  actions: {
    async login(username: string, password: string) {
      const data = await http.post('/auth/login', { username, password })
      this.token = (data as any).token
      this.username = username
      this.roles = ['ROLE_USER']
    },
    logout() {
      this.$reset()
    },
  },
  persist: true,
})
