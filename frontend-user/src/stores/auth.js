import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  async function login(credentials) {
    const res = await authApi.login(credentials)
    if (res.code !== 200) {
      throw new Error(res.message)
    }
    
    token.value = res.data.token
    user.value = res.data.user
    
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data.user))
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch (e) {
      console.error(e)
    }
    
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function checkAuth() {
    if (!token.value) return false
    
    try {
      const res = await authApi.me()
      if (res.code === 200) {
        user.value = res.data
        return true
      }
    } catch (e) {
      console.error(e)
    }
    
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    return false
  }

  return {
    token,
    user,
    isLoggedIn,
    login,
    logout,
    checkAuth
  }
})
