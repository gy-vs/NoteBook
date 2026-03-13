<template>
  <el-dialog 
    v-model="visible" 
    title="私密日记验证" 
    width="400px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <div class="text-center mb-4">
      <Lock class="w-16 h-16 text-indigo-400 mx-auto mb-3" />
      <p class="text-slate-300">请输入私密日记密码以继续</p>
    </div>
    
    <el-form ref="formRef" :model="form" @submit.prevent="handleVerify">
      <el-form-item>
        <el-input
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          show-password
          size="large"
          autofocus
          @keyup.enter="handleVerify"
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <div class="flex justify-between items-center">
        <span v-if="failedAttempts > 0" class="text-sm text-amber-400">
          已错误 {{ failedAttempts }} 次，连续错误3次将清空所有私密日记
        </span>
        <span v-else class="text-sm text-slate-500">
          默认密码: 123456
        </span>
        <div class="flex gap-2">
          <el-button @click="visible = false">取消</el-button>
          <el-button type="primary" @click="handleVerify" :loading="loading">
            验证
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Lock } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { privateApi } from '@/api'

const emit = defineEmits(['success', 'closed'])

const visible = ref(false)
const loading = ref(false)
const failedAttempts = ref(0)

const form = reactive({
  password: ''
})

function open() {
  visible.value = true
  form.password = ''
  failedAttempts.value = 0
}

async function handleVerify() {
  if (!form.password) {
    ElMessage.warning('请输入密码')
    return
  }
  
  loading.value = true
  try {
    await privateApi.verifyPassword(form.password)
    ElMessage.success('验证成功')
    visible.value = false
    emit('success')
  } catch (err) {
    failedAttempts.value++
    if (err.response?.status === 403) {
      ElMessage.error(err.response.data.message)
      visible.value = false
      emit('closed')
    }
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>
