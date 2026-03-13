<template>
  <div class="h-full flex flex-col">
    <header class="flex items-center justify-between px-6 py-4 border-b border-white/10">
      <div class="flex items-center gap-4">
        <button @click="goBack" class="btn-ghost flex items-center gap-2 whitespace-nowrap">
          <ArrowLeft class="w-5 h-5 flex-shrink-0" />
          <span>返回</span>
        </button>
        <span class="text-slate-500">|</span>
        <span class="text-sm text-slate-500">{{ isEdit ? '编辑笔记' : '新建笔记' }}</span>
      </div>
      <div class="flex items-center gap-2 flex-nowrap">
        <span class="text-sm text-slate-500 mr-2">{{ charCount }} 字</span>
        <button 
          v-if="isEdit"
          @click="handleToggleFavorite"
          class="btn-icon"
          :class="{ 'text-amber-400': form.isFavorited }"
          title="收藏"
        >
          <Star class="w-5 h-5" :fill="form.isFavorited ? 'currentColor' : 'none'" />
        </button>
        <button 
          v-if="isEdit"
          @click="handleTogglePin"
          class="btn-icon"
          :class="{ 'text-indigo-400': form.isPinned }"
          title="置顶"
        >
          <Pin class="w-5 h-5" />
        </button>
        <button 
          v-if="isEdit"
          @click="handleToggleArchive"
          class="btn-icon"
          :class="{ 'text-purple-400': form.isArchived }"
          title="归档"
        >
          <Archive class="w-5 h-5" />
        </button>
        <button 
          v-if="isEdit"
          @click="handleDelete"
          class="btn-icon text-slate-500 hover:text-red-400"
          title="删除"
        >
          <Trash2 class="w-5 h-5" />
        </button>
        <button @click="handleSave" class="btn-primary flex items-center whitespace-nowrap ml-2" :disabled="saving">
          <Save class="w-4 h-4 mr-2 flex-shrink-0" />
          <span>{{ saving ? '保存中...' : '保存' }}</span>
        </button>
      </div>
    </header>

    <div class="flex-1 overflow-auto p-6">
      <div class="max-w-4xl mx-auto">
        <input 
          v-model="form.title"
          type="text"
          placeholder="请输入标题..."
          class="w-full text-3xl font-bold bg-transparent border-none outline-none text-slate-100 placeholder-slate-600 mb-6"
        />

        <div class="flex items-center gap-6 mb-6">
          <!-- 分类选择器 -->
          <div class="relative" ref="categoryDropdownRef">
            <button 
              @click="showCategoryDropdown = !showCategoryDropdown"
              class="flex items-center gap-2 px-3 py-1.5 rounded-lg bg-slate-800/50 border border-white/10 hover:border-white/20 transition-all group"
            >
              <div 
                v-if="currentCategory" 
                class="w-3 h-3 rounded-full" 
                :style="{ backgroundColor: currentCategory.color }"
              ></div>
              <Folder v-else class="w-4 h-4 text-slate-500" />
              <span class="text-sm text-slate-300">{{ currentCategory?.name || '选择分类' }}</span>
              <ChevronDown class="w-4 h-4 text-slate-500 group-hover:text-slate-400 transition-colors" />
            </button>
            
            <!-- 分类下拉菜单 -->
            <Transition name="dropdown">
              <div 
                v-if="showCategoryDropdown" 
                class="absolute top-full left-0 mt-2 w-48 py-1 rounded-xl bg-slate-800/95 backdrop-blur-xl border border-white/10 shadow-xl z-50"
              >
                <button 
                  @click="selectCategory(null)"
                  class="w-full flex items-center gap-3 px-4 py-2 text-sm text-slate-400 hover:bg-white/5 transition-colors"
                >
                  <div class="w-3 h-3 rounded-full border border-slate-500"></div>
                  <span>无分类</span>
                </button>
                <button 
                  v-for="cat in noteStore.categories" 
                  :key="cat.id"
                  @click="selectCategory(cat.id)"
                  class="w-full flex items-center gap-3 px-4 py-2 text-sm hover:bg-white/5 transition-colors"
                  :class="form.categoryId === cat.id ? 'text-indigo-400' : 'text-slate-300'"
                >
                  <div class="w-3 h-3 rounded-full" :style="{ backgroundColor: cat.color }"></div>
                  <span>{{ cat.name }}</span>
                  <Check v-if="form.categoryId === cat.id" class="w-4 h-4 ml-auto" />
                </button>
              </div>
            </Transition>
          </div>

          <!-- 标签选择器 -->
          <div class="flex items-center gap-2 flex-wrap">
            <TagIcon class="w-4 h-4 text-slate-500" />
            
            <!-- 已选标签 -->
            <span 
              v-for="tagId in form.tagIds" 
              :key="tagId"
              class="tag-item group"
              :style="{ 
                backgroundColor: getTagById(tagId)?.color + '25', 
                color: getTagById(tagId)?.color,
                borderColor: getTagById(tagId)?.color + '40'
              }"
            >
              {{ getTagById(tagId)?.name }}
              <button 
                @click="removeTag(tagId)"
                class="ml-1 opacity-0 group-hover:opacity-100 hover:text-red-400 transition-all"
              >
                <X class="w-3 h-3" />
              </button>
            </span>
            
            <!-- 添加标签按钮 -->
            <div class="relative" ref="tagDropdownRef">
              <button 
                @click="showTagDropdown = !showTagDropdown"
                class="flex items-center justify-center w-6 h-6 rounded-md bg-slate-700/50 border border-white/10 hover:border-indigo-500/50 hover:bg-indigo-500/10 text-slate-500 hover:text-indigo-400 transition-all"
                title="添加标签"
              >
                <Plus class="w-4 h-4" />
              </button>
              
              <!-- 标签下拉菜单 -->
              <Transition name="dropdown">
                <div 
                  v-if="showTagDropdown" 
                  class="absolute top-full left-0 mt-2 w-48 py-1 rounded-xl bg-slate-800/95 backdrop-blur-xl border border-white/10 shadow-xl z-50"
                >
                  <div v-if="availableTags.length === 0" class="px-4 py-3 text-sm text-slate-500 text-center">
                    没有更多标签
                  </div>
                  <button 
                    v-for="tag in availableTags" 
                    :key="tag.id"
                    @click="addTag(tag.id)"
                    class="w-full flex items-center gap-3 px-4 py-2 text-sm hover:bg-white/5 transition-colors"
                  >
                    <span 
                      class="px-2 py-0.5 rounded text-xs"
                      :style="{ backgroundColor: tag.color + '25', color: tag.color }"
                    >
                      {{ tag.name }}
                    </span>
                  </button>
                </div>
              </Transition>
            </div>
          </div>
        </div>

        <textarea
          v-model="form.content"
          placeholder="开始写作..."
          class="w-full h-[calc(100vh-300px)] bg-transparent border-none outline-none text-slate-300 placeholder-slate-600 resize-none text-lg leading-relaxed"
        ></textarea>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useNoteStore } from '@/stores/note'
import { noteApi } from '@/api'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, Star, Pin, Archive, Trash2, Save, Folder, 
  Tag as TagIcon, ChevronDown, Check, Plus, X 
} from 'lucide-vue-next'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const noteStore = useNoteStore()

const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const showCategoryDropdown = ref(false)
const showTagDropdown = ref(false)
const categoryDropdownRef = ref(null)
const tagDropdownRef = ref(null)

const form = ref({
  title: '',
  content: '',
  categoryId: null,
  tagIds: [],
  isFavorited: false,
  isPinned: false,
  isArchived: false
})

const charCount = computed(() => {
  return (form.value.content || '').replace(/\s/g, '').length
})

const currentCategory = computed(() => {
  return noteStore.categories.find(c => c.id === form.value.categoryId)
})

const availableTags = computed(() => {
  return noteStore.tags.filter(t => !form.value.tagIds.includes(t.id))
})

function getTagById(id) {
  return noteStore.tags.find(t => t.id === id)
}

function selectCategory(id) {
  form.value.categoryId = id
  showCategoryDropdown.value = false
}

function addTag(id) {
  if (!form.value.tagIds.includes(id)) {
    form.value.tagIds.push(id)
  }
  showTagDropdown.value = false
}

function removeTag(id) {
  form.value.tagIds = form.value.tagIds.filter(t => t !== id)
}

function handleClickOutside(e) {
  if (categoryDropdownRef.value && !categoryDropdownRef.value.contains(e.target)) {
    showCategoryDropdown.value = false
  }
  if (tagDropdownRef.value && !tagDropdownRef.value.contains(e.target)) {
    showTagDropdown.value = false
  }
}

onMounted(async () => {
  document.addEventListener('click', handleClickOutside)
  
  await Promise.all([
    noteStore.fetchCategories(),
    noteStore.fetchTags()
  ])
  
  if (isEdit.value) {
    const res = await noteApi.get(route.params.id)
    const note = res.data
    form.value = {
      title: note.title,
      content: note.content,
      categoryId: note.categoryId,
      tagIds: (note.tags || []).map(t => t.id),
      isFavorited: note.isFavorited,
      isPinned: note.isPinned,
      isArchived: note.isArchived
    }
  }
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

function goBack() {
  router.back()
}

async function handleSave() {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  
  saving.value = true
  try {
    const data = {
      title: form.value.title,
      content: form.value.content,
      categoryId: form.value.categoryId,
      tagIds: form.value.tagIds
    }
    
    if (isEdit.value) {
      await noteApi.update(route.params.id, data)
      ElMessage.success('保存成功')
      noteStore.fetchStats()
      noteStore.fetchCategories()
    } else {
      await noteApi.create(data)
      ElMessage.success('创建成功')
      noteStore.fetchStats()
      noteStore.fetchCategories()
      router.replace('/notes')
    }
  } finally {
    saving.value = false
  }
}

async function handleToggleFavorite() {
  await noteApi.toggleFavorite(route.params.id)
  form.value.isFavorited = !form.value.isFavorited
  ElMessage.success(form.value.isFavorited ? '已收藏' : '已取消收藏')
  noteStore.fetchStats()
}

async function handleTogglePin() {
  await noteApi.togglePin(route.params.id)
  form.value.isPinned = !form.value.isPinned
  ElMessage.success(form.value.isPinned ? '已置顶' : '已取消置顶')
}

async function handleToggleArchive() {
  await noteApi.toggleArchive(route.params.id)
  form.value.isArchived = !form.value.isArchived
  ElMessage.success(form.value.isArchived ? '已归档' : '已取消归档')
  noteStore.fetchStats()
  noteStore.fetchCategories()
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('确定要删除这篇笔记吗？删除后可在回收站恢复。', '提示', {
      type: 'warning'
    })
    await noteApi.delete(route.params.id)
    ElMessage.success('已移至回收站')
    noteStore.fetchStats()
    noteStore.fetchCategories()
    router.replace('/notes')
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}
</script>
