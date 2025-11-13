<template>
  <div class="topbar">
    <el-input
      v-model="keyword"
      placeholder="搜索（占位）"
      :prefix-icon="Search"
      style="max-width:360px"
    />
    <div class="spacer" />
    <el-switch v-model="dark" active-text="深色" @change="toggleDark" />
    <el-dropdown>
      <span class="el-dropdown-link">
        {{ auth.user?.name || '未登录' }} ({{ auth.role || '-' }})
        <el-icon class="el-icon--right"><ArrowDown /></el-icon>
      </span>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/store/auth'
import { Search, ArrowDown } from '@element-plus/icons-vue'

const auth = useAuthStore()
auth.restore()
const keyword = ref('')
const dark = ref(false)

const toggleDark = () => {
  document.documentElement.classList.toggle('dark', dark.value)
}

const logout = () => {
  auth.logout()
}

onMounted(() => {
  dark.value = document.documentElement.classList.contains('dark')
})
</script>

<style scoped>
.topbar{
  display:flex;
  align-items:center;
  padding:10px 16px;
  background:var(--panel);
  border-bottom:1px solid var(--line);
}
.spacer{
  flex:1;
}
</style>
