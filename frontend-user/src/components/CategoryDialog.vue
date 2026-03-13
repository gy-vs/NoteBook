<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="category ? '编辑分类' : '新建分类'"
    width="400px"
    class="!rounded-2xl"
    align-center
    append-to-body
    @closed="handleClosed"
  >
    <el-form :model="form" label-position="top">
      <el-form-item label="分类名称">
        <el-input v-model="form.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="颜色">
        <div class="flex gap-2 flex-wrap">
          <div 
            v-for="color in colors" 
            :key="color"
            @click="form.color = color"
            class="w-8 h-8 rounded-lg cursor-pointer transition-transform hover:scale-110"
            :class="{ 'ring-2 ring-white ring-offset-2 ring-offset-slate-800': form.color === color }"
            :style="{ backgroundColor: color }"
          ></div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="flex gap-3">
        <el-button 
          v-if="category && category.id !== 1" 
          type="danger" 
          @click="handleDelete"
        >
          删除
        </el-button>
        <div class="flex-1"></div>
        <el-button @click="$emit('update:modelValue', false)">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useNoteStore } from '@/stores/note'
import { ElMessage, ElMessageBox } from 'element-plus'

const props = defineProps({
  modelValue: Boolean,
  category: Object
})

const emit = defineEmits(['update:modelValue', 'close'])

const noteStore = useNoteStore()

const colors = [
  '#3B82F6', '#10B981', '#F59E0B', '#F43F5E', 
  '#8B5CF6', '#06B6D4', '#F97316', '#84CC16'
]

const form = ref({
  name: '',
  color: '#6366F1'
})

watch(() => props.category, (val) => {
  if (val) {
    form.value = { ...val }
  } else {
    form.value = { name: '', color: '#6366F1' }
  }
}, { immediate: true })

async function handleSubmit() {
  if (!form.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (props.category) {
      await noteStore.updateCategory(props.category.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await noteStore.createCategory(form.value)
      ElMessage.success('创建成功')
    }
    emit('update:modelValue', false)
  } catch (e) {
    console.error(e)
  }
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      type: 'warning'
    })
    await noteStore.deleteCategory(props.category.id)
    ElMessage.success('删除成功')
    emit('update:modelValue', false)
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

function handleClosed() {
  emit('close')
  form.value = { name: '', color: '#6366F1' }
}
</script>
