<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">{{ pageTitle }}</h1>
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

    <div v-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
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
      <h3 class="text-xl font-semibold text-slate-400 mb-2">暂无笔记</h3>
      <p class="text-slate-500 mb-6">点击左侧"新建笔记"开始创作</p>
      <router-link to="/note/new" class="btn-primary flex items-center whitespace-nowrap">
        <Plus class="w-5 h-5 mr-2 flex-shrink-0" />
        <span>新建笔记</span>
      </router-link>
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
        @addPrivate="handleAddPrivate(note)"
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useNoteStore } from '@/stores/note'
import { usePrivateStore } from '@/stores/private'
import { noteApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FileText, Plus } from 'lucide-vue-next'
import NoteCard from '@/components/NoteCard.vue'

const noteStore = useNoteStore()
const privateStore = usePrivateStore()

const route = useRoute()
const router = useRouter()

const notes = ref([])
const total = ref(0)
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const sortBy = ref('updatedAt')
const sortOrder = ref('desc')

const pageTitle = computed(() => {
  if (route.meta.filter === 'favorited') return '收藏夹'
  if (route.meta.filter === 'archived') return '归档'
  if (route.query.keyword) return `搜索: ${route.query.keyword}`
  return '全部笔记'
})

onMounted(() => {
  fetchNotes()
})

watch(() => [route.path, route.query], () => {
  currentPage.value = 1
  fetchNotes()
})

async function fetchNotes() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      sortBy: sortBy.value,
      sortOrder: sortOrder.value
    }
    
    if (route.meta.filter === 'favorited') {
      params.isFavorited = true
    } else if (route.meta.filter === 'archived') {
      params.isArchived = true
    } else {
      params.isArchived = false
    }
    
    if (route.query.categoryId) {
      params.categoryId = route.query.categoryId
    }
    if (route.query.tagId) {
      params.tagId = route.query.tagId
    }
    if (route.query.keyword) {
      params.keyword = route.query.keyword
    }
    
    const res = await noteApi.list(params)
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
  noteStore.fetchStats()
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
  noteStore.fetchStats()
  noteStore.fetchCategories()
}

async function handleDelete(note) {
  try {
    await ElMessageBox.confirm('确定要删除这篇笔记吗？删除后可在回收站恢复。', '提示', {
      type: 'warning'
    })
    await noteApi.delete(note.id)
    ElMessage.success('已移至回收站')
    fetchNotes()
    noteStore.fetchStats()
    noteStore.fetchCategories()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handleAddPrivate(note) {
  try {
    await ElMessageBox.confirm('确定要将这篇笔记添加到私密日记吗？', '提示', {
      type: 'warning'
    })
    
    // 检查是否已设置密码
    await privateStore.checkHasPassword()
    
    if (!privateStore.hasPassword) {
      // 没有密码，先让用户设置密码
      privateStore.openPasswordDialog('set')
      // 可以考虑在密码设置成功后自动添加，但这里简化处理
      ElMessage.warning('请先设置私密日记密码')
      return
    }
    
    if (!privateStore.isVerified) {
      privateStore.openPasswordDialog('verify')
      ElMessage.warning('请先验证私密日记密码')
      return
    }
    
    const success = await privateStore.addToPrivate(note.id)
    if (success) {
      note.isPrivate = true
      fetchNotes() // 刷新列表，私密笔记将不显示在全部笔记中
    }
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}
</script>
