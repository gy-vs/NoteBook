<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">私密日记</h1>
      <div class="flex items-center gap-3">
        <el-button @click="handleLogout" size="small">
          <LogOut class="w-4 h-4 mr-1" />
          退出私密
        </el-button>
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

    <div v-else-if="privateStore.privateNotes.length === 0" class="flex flex-col items-center justify-center py-20">
      <div class="w-24 h-24 rounded-full bg-slate-800 flex items-center justify-center mb-6">
        <LockKeyhole class="w-12 h-12 text-slate-600" />
      </div>
      <h3 class="text-xl font-semibold text-slate-400 mb-2">暂无私密日记</h3>
      <p class="text-slate-500 mb-6">在全部笔记中点击笔记右上角更多图标，选择"添加到私密日记"</p>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <div 
        v-for="note in privateStore.privateNotes" 
        :key="note.id"
        class="group glass-card-hover p-5"
        @click="router.push(`/note/${note.id}`)"
      >
        <div class="flex items-start justify-between mb-3">
          <div class="flex items-center gap-2">
            <Pin v-if="note.isPinned" class="w-4 h-4 text-indigo-400" />
            <h3 class="text-lg font-semibold text-slate-100 line-clamp-1">
              {{ note.title }}
            </h3>
          </div>
          <div class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity flex-nowrap">
            <button 
              @click.stop="handleToggleFavorite(note)"
              class="p-1.5 rounded-lg hover:bg-slate-700/50 transition-colors"
              :class="note.isFavorited ? 'text-amber-400' : 'text-slate-500 hover:text-amber-400'"
            >
              <Star class="w-4 h-4" :fill="note.isFavorited ? 'currentColor' : 'none'" />
            </button>
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, note)">
              <button 
                @click.stop
                class="p-1.5 rounded-lg text-slate-500 hover:text-slate-300 hover:bg-slate-700/50 transition-colors"
              >
                <MoreHorizontal class="w-4 h-4" />
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="removePrivate">
                    <Unlock class="w-4 h-4 mr-2" />
                    移出私密日记
                  </el-dropdown-item>
                  <el-dropdown-item command="archive">
                    <Archive class="w-4 h-4 mr-2" />
                    {{ note.isArchived ? '取消归档' : '归档' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <Trash2 class="w-4 h-4 mr-2 text-red-400" />
                    <span class="text-red-400">删除</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <p class="text-sm text-slate-400 line-clamp-2 mb-4 min-h-[40px]">
          {{ note.content || '暂无内容' }}
        </p>

        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <span 
              v-if="note.category"
              class="inline-flex items-center px-2 py-0.5 rounded-md text-xs"
              :style="{ backgroundColor: (note.category.color || '#6366F1') + '30', color: note.category.color || '#6366F1' }"
            >
              {{ note.category.name }}
            </span>
            <span 
              v-for="tag in (note.tags || []).slice(0, 2)" 
              :key="tag.id"
              class="inline-flex items-center px-2 py-0.5 rounded-md text-xs"
              :style="{ backgroundColor: tag.color + '30', color: tag.color }"
            >
              {{ tag.name }}
            </span>
            <span v-if="(note.tags || []).length > 2" class="text-xs text-slate-500">
              +{{ note.tags.length - 2 }}
            </span>
          </div>
          <span class="text-xs text-slate-500">{{ formatTime(note.updatedAt) }}</span>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { usePrivateStore } from '@/stores/private'
import { useNoteStore } from '@/stores/note'
import { noteApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  LockKeyhole, Star, Pin, MoreHorizontal, Archive, Trash2, 
  Unlock, LogOut 
} from 'lucide-vue-next'

import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const privateStore = usePrivateStore()
const noteStore = useNoteStore()

const loading = ref(false)

onMounted(async () => {
  await privateStore.checkHasPassword()
  
  if (!privateStore.hasPassword) {
    privateStore.openPasswordDialog('set')
  } else if (!privateStore.isVerified) {
    privateStore.openPasswordDialog('verify')
  } else {
    await privateStore.fetchPrivateNotes()
  }
})

watch(() => privateStore.isVerified, async (newVal) => {
  if (newVal) {
    await privateStore.fetchPrivateNotes()
  }
})

function formatTime(time) {
  return dayjs(time).fromNow()
}

function handleLogout() {
  privateStore.logout()
  router.push('/notes')
}

async function handleToggleFavorite(note) {
  await noteApi.toggleFavorite(note.id)
  note.isFavorited = !note.isFavorited
  ElMessage.success(note.isFavorited ? '已收藏' : '已取消收藏')
}

async function handleCommand(command, note) {
  switch (command) {
    case 'removePrivate':
      await handleRemovePrivate(note)
      break
    case 'archive':
      await handleArchive(note)
      break
    case 'delete':
      await handleDelete(note)
      break
  }
}

async function handleRemovePrivate(note) {
  try {
    await ElMessageBox.confirm('确定要将这篇笔记移出私密日记吗？', '提示', {
      type: 'warning'
    })
    await privateStore.removeFromPrivate(note.id)
    note.isPrivate = false
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handleArchive(note) {
  await noteApi.toggleArchive(note.id)
  ElMessage.success(note.isArchived ? '已取消归档' : '已归档')
  await privateStore.fetchPrivateNotes()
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
    await privateStore.fetchPrivateNotes()
    noteStore.fetchStats()
    noteStore.fetchCategories()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}
</script>
