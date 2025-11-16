<template>
  <div class="layout">
    <div
      :class="[
        'sidebar-wrapper transition-all duration-300',
        { collapsed }
      ]"
    >
      <Sidebar :collapsed="collapsed" />
    </div>
    <div class="main">
      <Topbar
        @toggle-sidebar="toggleSidebar"
        @refresh="refreshPage"
      />
      <div class="page-wrap">
        <div class="page-card card">
          <router-view v-slot="{ Component }">
            <transition name="page-fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import Sidebar from '@/components/Sidebar.vue'
import Topbar from '@/components/Topbar.vue'

const collapsed = ref(false)
const router = useRouter()

const toggleSidebar = () => {
  collapsed.value = !collapsed.value
}

const refreshPage = () => {
  router.go(0)
}
</script>

<style scoped>
.layout{
  position:fixed;
  inset:0;
  display:flex;
}
.sidebar-wrapper{
  width:236px;
  border-right:1px solid var(--line);
  background:var(--panel);
  transition:width 0.3s ease;
}
.sidebar-wrapper.collapsed{
  width:64px;
}
.main{
  flex:1;
  display:flex;
  flex-direction:column;
  min-width:0;
}
</style>
