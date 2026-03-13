import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/stats',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'notes',
        name: 'Notes',
        component: () => import('@/views/NoteList.vue')
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/NoteList.vue'),
        meta: { filter: 'favorited' }
      },
      {
        path: 'archived',
        name: 'Archived',
        component: () => import('@/views/NoteList.vue'),
        meta: { filter: 'archived' }
      },
      {
        path: 'trash',
        name: 'Trash',
        component: () => import('@/views/TrashList.vue')
      },
      {
        path: 'stats',
        name: 'Stats',
        component: () => import('@/views/StatsView.vue')
      },
      {
        path: 'note/new',
        name: 'NewNote',
        component: () => import('@/views/NoteEdit.vue')
      },
      {
        path: 'note/:id',
        name: 'EditNote',
        component: () => import('@/views/NoteEdit.vue')
      },
      {
        path: 'private',
        name: 'Private',
        component: () => import('@/views/PrivateNotes.vue'),
        meta: { private: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.guest && token) {
    next('/stats')
  } else {
    next()
  }
})

export default router
