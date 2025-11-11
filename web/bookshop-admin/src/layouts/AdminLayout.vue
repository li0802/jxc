<template>
  <el-container class="h-screen">
    <el-aside width="240px" class="border-r">
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header class="border-b"><Topbar /></el-header>
      <el-main style="background:#f7f8fa">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>
<script setup lang="ts">
import Sidebar from '@/components/Sidebar.vue'
import Topbar from '@/components/Topbar.vue'
</script>
<style scoped>
.border-r{border-right:1px solid #e5e7eb}
.border-b{border-bottom:1px solid #e5e7eb}
</style>

