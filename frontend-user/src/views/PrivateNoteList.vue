<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">私密日记</h1>
      <div class="flex items-center gap-3">
        <el-select v-model="sortBy" placeholder="排序" class="w-32" @change="fetchNotes">
          <el-option label="更新时间" value="updatedAt" />
          <el-option label="创建时间" value="createdAt" />
        </el-select>
        <el-select v-model="sortOrder" placeholder="顺序" class="w-24" @change="fetchNotes">
          <el-option label="降序" value="desc" />
          <el-option label="升序" value="asc" />
        </el-select>
      </div>
    </div>

    <div v-if="!isVerified" class="flex flex-col items-center justify-center py-20">
      <div class="w-24 h-24 rounded-full bg-slate-800 flex items-center justify-center mb-6">
        <Lock class="w-12 h-12 text-slate-600" />
      </div>
      <h3 class="text-xl font-semibold text-slate-400 mb-2">私密日记已加密</h3>
      <p class="text-slate-500 mb-6">请验证密码后查看私密日记</p>
      <el-button type="primary" size="large" @click="openPasswordDialog">
        <Key class="w-5 h-5 mr-2" />
        验证密码
      </el-button>
    </div>

    <div v-else-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <div v-for="i in 6" :key="i" class="glass-card p-5 animate-pulse">
        <div class="h-6 bg-slate-700 rounded w-3/4 mb-3"></div>
        <div class="h-4 bg-slate-700 rounded w-full mb-2"></div>
        <div class="h-4 bg-slate-700 rounded w-2/3 mb-4"></div>
        <div class="flex justify-between">
          <div class="h-5 bg-slate-700 rounded w-16"></div>
          <div class="h-5 bg-slate-700 rounded w-20"></div>
        </div>
      </div>
    </div>

    <div v-else-if="notes.length === 0" class="flex flex-col items-center justify-center py-20">
      <div class="w-24 h-24 rounded-full bg-slate-800 flex items-center justify-center mb-6">
        <FileText class="w-12 h-12 text-slate-600" />
      </div>
      <h3 class="text-xl font-semibold text-slate-400 mb-2">暂无私密日记</h3>
      <p class="text-slate-500 mb-6">在全部笔记列表中，点击笔记右上角更多图标选择"添加到私密日记"</p>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <NoteCard 
        v-for="note in notes" 
        :key="note.id"
        :note="note"
        @click="router.push(`/note/${note.id}`)"
        @toggleFavorite="handleToggleFavorite(note)"
        @togglePin="handleTogglePin(note)"
        @archive="handleArchive(note)"
        @delete="handleDelete(note)"
      />
    </div>

    <div v-if="total > pageSize" class="flex justify-center mt-8">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchNotes"
      />
    </div>

    <PrivatePasswordDialog ref="passwordDialogRef" @success="onVerifySuccess" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { noteApi, privateApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FileText, Lock, Key } from 'lucide-vue-next'
import NoteCard from '@/components/NoteCard.vue'
import PrivatePasswordDialog from '@/components/PrivatePasswordDialog.vue'

const router = useRouter()

const notes = ref([])
const total = ref(0)
const loading = ref(false)
const isVerified = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const sortBy = ref('updatedAt')
const sortOrder = ref('desc')

const passwordDialogRef = ref(null)

onMounted(() => {
  const verified = sessionStorage.getItem('privateVerified')
  if (verified === 'true') {
    isVerified.value = true
    fetchNotes()
  }
})

function openPasswordDialog() {
  passwordDialogRef.value?.open()
}

function onVerifySuccess() {
  isVerified.value = true
  sessionStorage.setItem('privateVerified', 'true')
  fetchNotes()
}

async function fetchNotes() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      sortBy: sortBy.value,
      sortOrder: sortOrder.value
    }
    
    const res = await privateApi.listNotes(params)
    notes.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleToggleFavorite(note) {
  await noteApi.toggleFavorite(note.id)
  note.isFavorited = !note.isFavorited
  ElMessage.success(note.isFavorited ? '已收藏' : '已取消收藏')
}

async function handleTogglePin(note) {
  await noteApi.togglePin(note.id)
  note.isPinned = !note.isPinned
  ElMessage.success(note.isPinned ? '已置顶' : '已取消置顶')
  fetchNotes()
}

async function handleArchive(note) {
  await noteApi.toggleArchive(note.id)
  ElMessage.success(note.isArchived ? '已取消归档' : '已归档')
  fetchNotes()
}

async function handleDelete(note) {
  try {
    await ElMessageBox.confirm('确定要删除这篇笔记吗？删除后可在回收站恢复。', '提示', {
      type: 'warning'
    })
    await noteApi.delete(note.id)
    ElMessage.success('已移至回收站')
    fetchNotes()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}
</script>
