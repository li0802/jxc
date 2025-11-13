<template>
  <div class="layout">
    <Sidebar class="sidebar" />
    <div class="main">
      <Topbar />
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
import Sidebar from '@/components/Sidebar.vue'
import Topbar from '@/components/Topbar.vue'
</script>

<style scoped>
.layout{
  position:fixed;   /* 关键：固定在视口，不随 body 滚动 */
  inset:0;          /* 等价于 top/right/bottom/left = 0 */
  display:flex;
}
.sidebar{
  width:236px;
  border-right:1px solid var(--line);
  background:var(--panel);
}
.main{
  flex:1;
  display:flex;
  flex-direction:column;
  min-width:0;
}
</style>
