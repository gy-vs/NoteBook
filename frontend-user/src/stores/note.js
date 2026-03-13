import { defineStore } from 'pinia'
import { ref } from 'vue'
import { noteApi, categoryApi, tagApi, statsApi } from '@/api'

export const useNoteStore = defineStore('note', () => {
  const notes = ref([])
  const categories = ref([])
  const tags = ref([])
  const stats = ref({})
  const total = ref(0)
  const loading = ref(false)
  const currentPage = ref(1)
  const pageSize = ref(20)

  async function fetchStats() {
    const res = await statsApi.overview()
    stats.value = res.data
  }

  async function fetchCategories() {
    const res = await categoryApi.list()
    categories.value = res.data
  }

  async function fetchTags() {
    const res = await tagApi.list()
    tags.value = res.data
  }

  async function fetchNotes(params = {}) {
    loading.value = true
    try {
      const res = await noteApi.list({
        page: currentPage.value,
        size: pageSize.value,
        ...params
      })
      notes.value = res.data.records
      total.value = res.data.total
    } finally {
      loading.value = false
    }
  }

  async function createCategory(data) {
    await categoryApi.create(data)
    await fetchCategories()
  }

  async function updateCategory(id, data) {
    await categoryApi.update(id, data)
    await fetchCategories()
  }

  async function deleteCategory(id) {
    await categoryApi.delete(id)
    await fetchCategories()
  }

  async function createTag(data) {
    await tagApi.create(data)
    await fetchTags()
  }

  async function updateTag(id, data) {
    await tagApi.update(id, data)
    await fetchTags()
  }

  async function deleteTag(id) {
    await tagApi.delete(id)
    await fetchTags()
  }

  return {
    notes,
    categories,
    tags,
    stats,
    total,
    loading,
    currentPage,
    pageSize,
    fetchStats,
    fetchCategories,
    fetchTags,
    fetchNotes,
    createCategory,
    updateCategory,
    deleteCategory,
    createTag,
    updateTag,
    deleteTag
  }
})
