<template>
  <div class="flex items-center justify-between h-full">
    <el-input v-model="q" placeholder="Search here" class="w-96" clearable />
    <div class="flex items-center" style="gap:12px">
      <el-badge :value="13"><el-button text>消息</el-button></el-badge>
      <el-dropdown>
        <span class="el-dropdown-link">{{ username }}</span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
const q = ref('')
const user = useUserStore()
const username = computed(() => user.username || '未登录')
const router = useRouter()
const logout = () => {
  user.logout()
  router.replace({ name: 'login' })
}
</script>
