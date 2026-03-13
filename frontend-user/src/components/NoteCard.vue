<template>
  <div 
    class="group glass-card-hover p-5"
    @click="$emit('click')"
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
          @click.stop="$emit('toggleFavorite')"
          class="p-1.5 rounded-lg hover:bg-slate-700/50 transition-colors"
          :class="note.isFavorited ? 'text-amber-400' : 'text-slate-500 hover:text-amber-400'"
        >
          <Star class="w-4 h-4" :fill="note.isFavorited ? 'currentColor' : 'none'" />
        </button>
        <button 
          @click.stop="$emit('togglePin')"
          class="p-1.5 rounded-lg hover:bg-slate-700/50 transition-colors"
          :class="note.isPinned ? 'text-indigo-400' : 'text-slate-500 hover:text-indigo-400'"
        >
          <Pin class="w-4 h-4" />
        </button>
        <el-dropdown trigger="click" @command="handleCommand">
          <button 
            @click.stop
            class="p-1.5 rounded-lg text-slate-500 hover:text-slate-300 hover:bg-slate-700/50 transition-colors"
          >
            <MoreHorizontal class="w-4 h-4" />
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="!note.isPrivate && !isPrivateView" command="addPrivate">
                <LockKeyhole class="w-4 h-4 mr-2" />
                添加到私密日记
              </el-dropdown-item>
              <el-dropdown-item v-if="isPrivateView" command="removePrivate">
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
</template>

<script setup>
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import { Star, Pin, MoreHorizontal, Archive, Trash2, LockKeyhole, Unlock } from 'lucide-vue-next'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

defineProps({
  note: {
    type: Object,
    required: true
  },
  isPrivateView: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click', 'toggleFavorite', 'togglePin', 'archive', 'delete', 'addPrivate', 'removePrivate'])

function formatTime(time) {
  return dayjs(time).fromNow()
}

function handleCommand(command) {
  emit(command)
}
</script>
