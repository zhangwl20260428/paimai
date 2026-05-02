import { defineStore } from 'pinia'
import { login } from '@/api/h5'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('h5_token') || '',
    userInfo: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm)
      if (res.code === 200) {
        this.token = res.data.token
        this.userInfo = res.data.userInfo
        localStorage.setItem('h5_token', res.data.token)
      }
      return res
    },

    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('h5_token')
    },

    setUserInfo(info) {
      this.userInfo = info
    }
  }
})
