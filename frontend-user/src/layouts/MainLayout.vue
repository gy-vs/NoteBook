<template>
  <div class="flex h-screen overflow-hidden">
    <Sidebar />
    <main class="flex-1 overflow-auto">
      <router-view />
    </main>
    <PasswordDialog />
  </div>
</template>

<script setup>
import Sidebar from '@/components/Sidebar.vue'
import PasswordDialog from '@/components/PasswordDialog.vue'
</script>
