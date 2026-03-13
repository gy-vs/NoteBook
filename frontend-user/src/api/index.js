import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  me: () => request.get('/auth/me')
}

export const categoryApi = {
  list: () => request.get('/categories'),
  create: (data) => request.post('/categories', data),
  update: (id, data) => request.put(`/categories/${id}`, data),
  delete: (id) => request.delete(`/categories/${id}`),
  sort: (ids) => request.put('/categories/sort', ids)
}

export const tagApi = {
  list: () => request.get('/tags'),
  create: (data) => request.post('/tags', data),
  update: (id, data) => request.put(`/tags/${id}`, data),
  delete: (id) => request.delete(`/tags/${id}`)
}

export const noteApi = {
  list: (params) => request.get('/notes', { params }),
  get: (id) => request.get(`/notes/${id}`),
  create: (data) => request.post('/notes', data),
  update: (id, data) => request.put(`/notes/${id}`, data),
  delete: (id) => request.delete(`/notes/${id}`),
  batchDelete: (ids) => request.post('/notes/batch/delete', ids),
  togglePin: (id) => request.put(`/notes/${id}/pin`),
  toggleFavorite: (id) => request.put(`/notes/${id}/favorite`),
  toggleArchive: (id) => request.put(`/notes/${id}/archive`),
  moveCategory: (id, categoryId) => request.put(`/notes/${id}/category`, { categoryId }),
  batchMove: (ids, categoryId) => request.post('/notes/batch/move', { ids, categoryId }),
  batchArchive: (ids) => request.post('/notes/batch/archive', ids)
}

export const trashApi = {
  list: () => request.get('/trash'),
  restore: (id) => request.put(`/trash/${id}/restore`),
  delete: (id) => request.delete(`/trash/${id}`),
  clear: () => request.delete('/trash')
}

export const statsApi = {
  overview: () => request.get('/stats/overview'),
  category: () => request.get('/stats/category'),
  tag: () => request.get('/stats/tag'),
  trend: (days = 7) => request.get('/stats/trend', { params: { days } })
}

export const privateApi = {
  hasPassword: () => request.get('/private/has-password'),
  verifyPassword: (password) => request.post('/private/verify', { password }),
  setPassword: (password) => request.post('/private/password', { password }),
  resetAttempts: () => request.put('/private/reset-attempts'),
  addToPrivate: (id) => request.put(`/private/notes/${id}/add`),
  removeFromPrivate: (id) => request.put(`/private/notes/${id}/remove`),
  getPrivateNotes: () => request.get('/private/notes')
}
