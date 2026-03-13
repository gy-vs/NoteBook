<template>
  <aside class="w-64 h-screen bg-slate-800/50 backdrop-blur-xl border-r border-white/10 flex flex-col">
    <div class="p-5 border-b border-white/10">
      <div class="flex items-center gap-3">
        <div class="w-10 h-10 rounded-xl bg-indigo-500/20 flex items-center justify-center">
          <BookOpen class="w-5 h-5 text-indigo-400" />
        </div>
        <span class="text-xl font-bold text-slate-100">NoteBook</span>
      </div>
    </div>

    <div class="p-4">
      <div class="relative">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-500" />
        <input 
          v-model="keyword"
          type="text" 
          placeholder="搜索笔记..."
          class="input-glass pl-10 py-2.5 text-sm"
          @keyup.enter="handleSearch"
        />
      </div>
    </div>

    <div class="px-4 pb-4">
      <router-link to="/note/new" class="btn-primary w-full flex items-center justify-center gap-2 whitespace-nowrap">
        <Plus class="w-5 h-5 flex-shrink-0" />
        <span>新建笔记</span>
      </router-link>
    </div>

    <nav class="flex-1 overflow-auto px-3 space-y-1">
      <router-link to="/notes" class="sidebar-item" :class="{ active: route.path === '/notes' }">
        <FileText class="w-5 h-5" />
        <span class="flex-1">全部笔记</span>
        <span class="text-xs text-slate-500">{{ stats.total || 0 }}</span>
      </router-link>
      
      <router-link to="/favorites" class="sidebar-item" :class="{ active: route.path === '/favorites' }">
        <Star class="w-5 h-5" />
        <span class="flex-1">收藏夹</span>
        <span class="text-xs text-slate-500">{{ stats.favorited || 0 }}</span>
      </router-link>
      
      <router-link to="/archived" class="sidebar-item" :class="{ active: route.path === '/archived' }">
        <Archive class="w-5 h-5" />
        <span class="flex-1">归档</span>
        <span class="text-xs text-slate-500">{{ stats.archived || 0 }}</span>
      </router-link>
      
      <router-link to="/trash" class="sidebar-item" :class="{ active: route.path === '/trash' }">
        <Trash2 class="w-5 h-5" />
        <span class="flex-1">回收站</span>
        <span class="text-xs text-slate-500">{{ stats.deleted || 0 }}</span>
      </router-link>
      
      <div @click="handlePrivateClick" class="sidebar-item cursor-pointer" :class="{ active: route.path === '/private' }">
        <LockKeyhole class="w-5 h-5" />
        <span class="flex-1">私密日记</span>
        <span v-if="privateStore.isVerified" class="text-xs text-slate-500">{{ privateStore.privateCount }}</span>
        <span v-else class="text-xs text-amber-500">🔒</span>
      </div>

      <div class="pt-4 pb-2">
        <div class="flex items-center justify-between px-2">
          <span class="text-xs font-medium text-slate-500 uppercase tracking-wider">分类</span>
          <button @click="showCategoryDialog = true" class="p-1 text-slate-500 hover:text-indigo-400 transition-colors">
            <Plus class="w-4 h-4" />
          </button>
        </div>
      </div>

      <div 
        v-for="cat in noteStore.categories" 
        :key="cat.id"
        @click="filterByCategory(cat.id)"
        class="sidebar-item group"
        :class="{ active: currentCategoryId === cat.id }"
      >
        <div class="w-3 h-3 rounded-full flex-shrink-0" :style="{ backgroundColor: cat.color }"></div>
        <span class="flex-1 truncate">{{ cat.name }}</span>
        <span class="text-xs text-slate-500 w-6 text-right">{{ cat.noteCount || 0 }}</span>
        <div class="w-6 flex justify-center">
          <button 
            v-if="cat.id !== 1"
            @click.stop="editCategory(cat)"
            class="p-1 opacity-0 group-hover:opacity-100 text-slate-500 hover:text-slate-300 transition-all"
          >
            <Pencil class="w-3.5 h-3.5" />
          </button>
        </div>
      </div>

      <div class="pt-4 pb-2">
        <div class="flex items-center justify-between px-2">
          <span class="text-xs font-medium text-slate-500 uppercase tracking-wider">标签</span>
          <button @click="showTagDialog = true" class="p-1 text-slate-500 hover:text-indigo-400 transition-colors">
            <Plus class="w-4 h-4" />
          </button>
        </div>
      </div>

      <div class="flex flex-wrap gap-2 px-2">
        <span 
          v-for="tag in noteStore.tags" 
          :key="tag.id"
          @click="filterByTag(tag.id)"
          class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-xs font-medium cursor-pointer transition-all"
          :class="currentTagId === tag.id ? 'ring-2 ring-indigo-500' : 'hover:ring-1 hover:ring-white/20'"
          :style="{ backgroundColor: tag.color + '30', color: tag.color }"
        >
          {{ tag.name }}
        </span>
      </div>
    </nav>

    <div class="p-4 border-t border-white/10 space-y-3">
      <router-link to="/stats" class="btn-ghost flex items-center gap-2 whitespace-nowrap">
        <BarChart3 class="w-4 h-4 flex-shrink-0" />
        <span class="text-sm">统计</span>
      </router-link>
      
      <div class="flex items-center justify-between pt-3 border-t border-white/5">
        <div class="flex items-center gap-2">
          <div class="w-8 h-8 rounded-full bg-indigo-500/20 flex items-center justify-center">
            <UserIcon class="w-4 h-4 text-indigo-400" />
          </div>
          <span class="text-sm text-slate-300">{{ authStore.user?.nickname || '用户' }}</span>
        </div>
        <button 
          @click="handleLogout" 
          class="p-2 text-slate-500 hover:text-red-400 hover:bg-red-500/10 rounded-lg transition-all"
          title="退出登录"
        >
          <LogOut class="w-4 h-4" />
        </button>
      </div>
    </div>

    <CategoryDialog 
      v-model="showCategoryDialog" 
      :category="editingCategory"
      @close="editingCategory = null"
    />
    <TagDialog 
      v-model="showTagDialog" 
      :tag="editingTag"
      @close="editingTag = null"
    />
  </aside>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useNoteStore } from '@/stores/note'
import { useAuthStore } from '@/stores/auth'
import { usePrivateStore } from '@/stores/private'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  BookOpen, Search, Plus, FileText, Star, Archive, Trash2, 
  Pencil, BarChart3, User as UserIcon, LogOut, LockKeyhole
} from 'lucide-vue-next'
import CategoryDialog from './CategoryDialog.vue'
import TagDialog from './TagDialog.vue'

const route = useRoute()
const router = useRouter()
const noteStore = useNoteStore()
const authStore = useAuthStore()
const privateStore = usePrivateStore()

const keyword = ref('')
const showCategoryDialog = ref(false)
const showTagDialog = ref(false)
const editingCategory = ref(null)
const editingTag = ref(null)
const currentCategoryId = ref(null)
const currentTagId = ref(null)

const stats = computed(() => noteStore.stats)

function handleSearch() {
  router.push({ path: '/notes', query: { keyword: keyword.value } })
}

function filterByCategory(id) {
  currentCategoryId.value = currentCategoryId.value === id ? null : id
  currentTagId.value = null
  router.push({ 
    path: '/notes', 
    query: currentCategoryId.value ? { categoryId: id } : {} 
  })
}

function filterByTag(id) {
  currentTagId.value = currentTagId.value === id ? null : id
  currentCategoryId.value = null
  router.push({ 
    path: '/notes', 
    query: currentTagId.value ? { tagId: id } : {} 
  })
}

function editCategory(cat) {
  editingCategory.value = cat
  showCategoryDialog.value = true
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await authStore.logout()
    ElMessage.success('已退出登录')
    router.replace('/login')
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handlePrivateClick() {
  await privateStore.checkHasPassword()
  
  if (privateStore.isLocked) {
    privateStore.openPasswordDialog('verify')
    return
  }
  
  if (!privateStore.hasPassword) {
    privateStore.openPasswordDialog('set')
  } else if (!privateStore.isVerified) {
    privateStore.openPasswordDialog('verify')
  } else {
    router.push('/private')
  }
}

onMounted(async () => {
  await Promise.all([
    noteStore.fetchCategories(),
    noteStore.fetchTags(),
    noteStore.fetchStats(),
    privateStore.checkHasPassword()
  ])
})
</script>
