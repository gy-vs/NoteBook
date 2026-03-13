<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">回收站</h1>
      <button 
        v-if="notes.length > 0"
        @click="handleClear" 
        class="btn-ghost text-red-400 hover:text-red-300 hover:bg-red-500/10 flex items-center whitespace-nowrap"
      >
        <Trash2 class="w-4 h-4 mr-2 flex-shrink-0" />
        <span>清空回收站</span>
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-20">
      <div class="w-8 h-8 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
    </div>

    <div v-else-if="notes.length === 0" class="flex flex-col items-center justify-center py-20">
      <div class="w-24 h-24 rounded-full bg-slate-800 flex items-center justify-center mb-6">
        <Trash2 class="w-12 h-12 text-slate-600" />
      </div>
      <h3 class="text-xl font-semibold text-slate-400 mb-2">回收站为空</h3>
      <p class="text-slate-500">删除的笔记会在这里显示</p>
    </div>

    <div v-else class="space-y-3">
      <div 
        v-for="note in notes" 
        :key="note.id"
        class="glass-card p-5 flex items-center justify-between group"
      >
        <div class="flex-1 min-w-0">
          <h3 class="text-lg font-medium text-slate-200 truncate mb-1">{{ note.title }}</h3>
          <p class="text-sm text-slate-500">删除于 {{ formatTime(note.deletedAt) }}</p>
        </div>
        <div class="flex items-center gap-2 opacity-0 group-hover:opacity-100 transition-opacity flex-nowrap">
          <button @click="handleRestore(note)" class="btn-secondary py-2 flex items-center whitespace-nowrap">
            <RotateCcw class="w-4 h-4 mr-1 flex-shrink-0" />
            <span>恢复</span>
          </button>
          <button @click="handlePermanentDelete(note)" class="btn-ghost text-red-400 hover:text-red-300 hover:bg-red-500/10 py-2 flex items-center whitespace-nowrap">
            <Trash2 class="w-4 h-4 mr-1 flex-shrink-0" />
            <span>彻底删除</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useNoteStore } from '@/stores/note'
import { trashApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { Trash2, RotateCcw } from 'lucide-vue-next'

const noteStore = useNoteStore()

const notes = ref([])
const loading = ref(false)

onMounted(() => {
  fetchTrash()
})

async function fetchTrash() {
  loading.value = true
  try {
    const res = await trashApi.list()
    notes.value = res.data
  } finally {
    loading.value = false
  }
}

function formatTime(time) {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

async function handleRestore(note) {
  await trashApi.restore(note.id)
  ElMessage.success('恢复成功')
  fetchTrash()
  noteStore.fetchStats()
  noteStore.fetchCategories()
}

async function handlePermanentDelete(note) {
  try {
    await ElMessageBox.confirm('彻底删除后将无法恢复，确定要删除吗？', '警告', {
      type: 'warning',
      confirmButtonText: '彻底删除',
      confirmButtonClass: 'el-button--danger'
    })
    await trashApi.delete(note.id)
    ElMessage.success('已彻底删除')
    fetchTrash()
    noteStore.fetchStats()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确定要清空回收站吗？所有笔记将被永久删除。', '警告', {
      type: 'warning',
      confirmButtonText: '清空',
      confirmButtonClass: 'el-button--danger'
    })
    await trashApi.clear()
    ElMessage.success('回收站已清空')
    fetchTrash()
    noteStore.fetchStats()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}
</script>
