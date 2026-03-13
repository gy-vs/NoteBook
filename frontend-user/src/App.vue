<template>
  <div class="min-h-screen bg-slate-900">
    <div v-if="loading" class="h-screen flex items-center justify-center">
      <div class="w-8 h-8 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
    </div>
    <router-view v-else />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const themeStore = useThemeStore()
const authStore = useAuthStore()

const loading = ref(true)

onMounted(async () => {
  themeStore.initTheme()
  
  const token = localStorage.getItem('token')
  if (token) {
    const isValid = await authStore.checkAuth()
    if (!isValid) {
      router.replace('/login')
    }
  } else {
    if (router.currentRoute.value.meta?.requiresAuth !== false) {
      router.replace('/login')
    }
  }
  
  loading.value = false
})
</script>
