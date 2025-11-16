<template>
  <div class="topbar">
    <el-button
      class="icon-btn"
      circle
      text
      @click="onToggleSidebar"
    >
      <el-icon><Menu /></el-icon>
    </el-button>

    <el-button
      class="icon-btn"
      circle
      text
      @click="onRefresh"
    >
      <el-icon><Refresh /></el-icon>
    </el-button>

    <div class="spacer" />

    <el-dropdown>
      <span class="el-dropdown-link">
        {{ (auth.user && auth.user.name) || '未登录' }} ({{ auth.role || '-' }})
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
import { useAuthStore } from '@/store/auth'
import { ArrowDown, Menu, Refresh } from '@element-plus/icons-vue'

const emit = defineEmits(['toggle-sidebar', 'refresh'])

const auth = useAuthStore()
auth.restore()

const onToggleSidebar = () => {
  emit('toggle-sidebar')
}

const onRefresh = () => {
  emit('refresh')
}

const logout = () => {
  auth.logout()
}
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
.icon-btn :deep(.el-icon){
  font-size:18px;
}
</style>
