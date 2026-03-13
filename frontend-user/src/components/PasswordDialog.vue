<template>
  <Teleport to="body">
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      custom-class="private-password-dialog"
    >
      <div v-if="privateStore.isLocked && !isSetMode" class="text-center py-4">
        <div class="text-red-500 text-lg mb-2">
          <Lock class="w-12 h-12 mx-auto mb-2" />
          私密日记已被锁定
        </div>
        <p class="text-slate-400 text-sm">由于连续3次密码错误，所有私密日记已被清空。</p>
        <p class="text-slate-400 text-sm">请重新设置密码后使用。</p>
        <el-button type="primary" @click="switchToSetMode" class="mt-4">重新设置密码</el-button>
      </div>
      
      <div v-else>
        <el-form ref="formRef" :model="form" label-position="top">
          <el-form-item label="密码" prop="password" required>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              @keyup.enter="handleSubmit"
              autofocus
            />
          </el-form-item>
          <el-form-item v-if="isSetMode" label="确认密码" prop="confirmPassword" required>
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
              @keyup.enter="handleSubmit"
            />
          </el-form-item>
        </el-form>
        <p v-if="!isSetMode && privateStore.failedAttempts > 0" class="text-amber-500 text-sm mt-2">
          密码错误，还剩 {{ 3 - privateStore.failedAttempts }} 次机会
        </p>
      </div>
      
      <template #footer>
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          {{ buttonText }}
        </el-button>
      </template>
    </el-dialog>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Lock } from 'lucide-vue-next'
import { ElForm, ElMessage } from 'element-plus'
import { usePrivateStore } from '@/stores/private'
import { useRouter } from 'vue-router'

const privateStore = usePrivateStore()
const router = useRouter()

const loading = ref(false)
const form = ref({
  password: '',
  confirmPassword: ''
})
const formRef = ref()
const isSetMode = ref(false)

const dialogVisible = computed({
  get: () => privateStore.showPasswordDialog,
  set: (val) => {
    if (!val) {
      privateStore.closePasswordDialog()
    }
  }
})

const dialogTitle = computed(() => {
  if (privateStore.isLocked && !isSetMode.value) {
    return '私密日记已锁定'
  }
  return isSetMode.value ? '设置私密日记密码' : '请输入私密日记密码'
})

const buttonText = computed(() => {
  if (privateStore.isLocked && !isSetMode.value) {
    return '解锁'
  }
  return isSetMode.value ? '设置' : '验证'
})

watch(() => privateStore.passwordDialogMode, (mode) => {
  if (mode) {
    isSetMode.value = mode === 'set'
    form.value = { password: '', confirmPassword: '' }
    loading.value = false
  }
}, { immediate: true })

function handleCancel() {
  privateStore.closePasswordDialog()
  form.value = { password: '', confirmPassword: '' }
  isSetMode.value = false
}

function switchToSetMode() {
  isSetMode.value = true
  form.value = { password: '', confirmPassword: '' }
}

async function handleSubmit() {
  if (!form.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  
  if (isSetMode.value) {
    if (form.value.password !== form.value.confirmPassword) {
      ElMessage.error('两次输入的密码不一致')
      return
    }
    if (form.value.password.length < 4) {
      ElMessage.error('密码长度至少4位')
      return
    }
  }
  
  loading.value = true
  try {
    if (isSetMode.value) {
      const success = await privateStore.setPassword(form.value.password)
      if (success) {
        privateStore.closePasswordDialog()
        await privateStore.fetchPrivateNotes()
        router.push('/private')
      }
    } else {
      const result = await privateStore.verifyPassword(form.value.password)
      if (result.success) {
        privateStore.closePasswordDialog()
        await privateStore.fetchPrivateNotes()
        router.push('/private')
      }
    }
  } finally {
    loading.value = false
  }
}
</script>

<style>
.private-password-dialog {
  z-index: 3000 !important;
}

.private-password-dialog .el-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  background: rgba(0, 0, 0, 0.6) !important;
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  z-index: 3000 !important;
}

.private-password-dialog .el-dialog__wrapper {
  position: fixed !important;
  top: 0 !important;
  left: 256px !important;
  right: 0 !important;
  bottom: 0 !important;
  z-index: 3001 !important;
  display: flex;
  align-items: center;
  justify-content: center;
}

.private-password-dialog .el-dialog {
  margin: 0 !important;
  max-height: 90vh;
  overflow-y: auto;
}
</style>
