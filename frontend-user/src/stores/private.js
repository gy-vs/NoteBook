import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { privateApi } from '@/api'
import { ElMessage } from 'element-plus'

export const usePrivateStore = defineStore('private', () => {
  const isVerified = ref(false)
  const privateNotes = ref([])
  const loading = ref(false)
  const hasPassword = ref(false)
  const failedAttempts = ref(0)
  const isLocked = ref(false)
  const showPasswordDialog = ref(false)
  const passwordDialogMode = ref(null) // 'set' | 'verify' | null

  async function checkHasPassword() {
    try {
      const res = await privateApi.hasPassword()
      hasPassword.value = res.data
    } catch (e) {
      console.error(e)
    }
  }

  async function verifyPassword(password) {
    try {
      const res = await privateApi.verifyPassword(password)
      isVerified.value = true
      failedAttempts.value = 0
      ElMessage.success('验证成功')
      return { success: true }
    } catch (e) {
      const msg = e.response?.data?.message || '验证失败'
      if (msg.includes('3次')) {
        isLocked.value = true
        isVerified.value = false
        privateNotes.value = []
      } else if (msg.includes('还剩')) {
        const match = msg.match(/还剩 (\d) 次机会/)
        if (match) {
          failedAttempts.value = 3 - parseInt(match[1])
        }
      }
      ElMessage.error(msg)
      return { success: false, message: msg }
    }
  }

  async function setPassword(password) {
    try {
      await privateApi.setPassword(password)
      hasPassword.value = true
      isVerified.value = true
      ElMessage.success('密码设置成功')
      return true
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '设置失败')
      return false
    }
  }

  async function fetchPrivateNotes() {
    if (!isVerified.value) return
    
    loading.value = true
    try {
      const res = await privateApi.getPrivateNotes()
      privateNotes.value = res.data
    } catch (e) {
      ElMessage.error('获取私密笔记失败')
    } finally {
      loading.value = false
    }
  }

  async function addToPrivate(noteId) {
    try {
      await privateApi.addToPrivate(noteId)
      ElMessage.success('已添加到私密日记')
      if (isVerified.value) {
        await fetchPrivateNotes()
      }
      return true
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '添加失败')
      return false
    }
  }

  async function removeFromPrivate(noteId) {
    try {
      await privateApi.removeFromPrivate(noteId)
      ElMessage.success('已从私密日记移出')
      await fetchPrivateNotes()
      return true
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '移出失败')
      return false
    }
  }

  function logout() {
    isVerified.value = false
    privateNotes.value = []
  }

  function openPasswordDialog(mode) {
    passwordDialogMode.value = mode
    showPasswordDialog.value = true
  }

  function closePasswordDialog() {
    showPasswordDialog.value = false
    passwordDialogMode.value = null
  }

  const privateCount = computed(() => privateNotes.value.length)

  return {
    isVerified,
    privateNotes,
    loading,
    hasPassword,
    failedAttempts,
    isLocked,
    showPasswordDialog,
    passwordDialogMode,
    privateCount,
    checkHasPassword,
    verifyPassword,
    setPassword,
    fetchPrivateNotes,
    addToPrivate,
    removeFromPrivate,
    logout,
    openPasswordDialog,
    closePasswordDialog
  }
})
