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
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Sidebar from '@/components/Sidebar.vue'
import Topbar from '@/components/Topbar.vue'

const COLLAPSED_KEY = 'app.sidebar.collapsed'
const collapsed = ref(false)
onMounted(()=>{
  try{
    const v = localStorage.getItem(COLLAPSED_KEY)
    if(v !== null) collapsed.value = v === '1'
  }catch(e){}
})

watch(collapsed, (val)=>{
  try{ localStorage.setItem(COLLAPSED_KEY, val ? '1' : '0') }catch(e){}
})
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
  transition: width 0.35s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.3s;
  /* apply glass look */
  backdrop-filter: blur(6px) saturate(110%);
  -webkit-backdrop-filter: blur(6px) saturate(110%);
  box-shadow: 0 6px 24px rgba(2,6,23,0.06);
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
.page-card.card{ /* stronger glass for content card */
  padding:18px;
  border-radius:16px;
}
</style>
