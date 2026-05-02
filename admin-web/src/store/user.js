import { defineStore } from 'pinia'
import { login, logout, getInfo } from '@/api/admin'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null,
    menus: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm)
      if (res.code === 200) {
        this.token = res.data.token
        this.userInfo = res.data.adminInfo
        this.menus = res.data.menus
        localStorage.setItem('token', res.data.token)
      }
      return res
    },

    async getInfo() {
      const res = await getInfo()
      if (res.code === 200) {
        this.userInfo = res.data
      }
      return res
    },

    async logout() {
      const res = await logout()
      this.token = ''
      this.userInfo = null
      this.menus = []
      localStorage.removeItem('token')
      return res
    },

    resetToken() {
      this.token = ''
      this.userInfo = null
      this.menus = []
      localStorage.removeItem('token')
    }
  }
})
