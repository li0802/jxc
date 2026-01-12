<template>
  <div class="topbar">
    <el-button
      class="icon-btn"
      circle
      text
      @click="onToggleSidebar"
    >
      <span class="menu-icon">
        <span></span>
        <span></span>
        <span></span>
      </span>
    </el-button>

    <el-button
      class="icon-btn"
      circle
      text
      @click="onRefresh"
    >
      <el-icon><Refresh /></el-icon>
    </el-button>

    <div
      class="search-trigger"
      @click="openSearch"
    >
      <el-icon class="search-icon">
        <Search />
      </el-icon>
      <span class="search-placeholder">搜索</span>
      <span class="search-hotkey">Ctrl K</span>
    </div>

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

    <el-dialog
      v-model="searchVisible"
      width="640px"
      top="10vh"
      :show-close="false"
      class="search-dialog"
    >
      <div class="search-dialog-body">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索功能 / 菜单"
          clearable
          @keydown.down.prevent="moveActive(1)"
          @keydown.up.prevent="moveActive(-1)"
          @keydown.enter.prevent="confirmActive"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <div class="search-result-list">
          <div
            v-for="(item, index) in filteredItems"
            :key="item.path"
            :class="['search-result-item', { active: index === activeIndex }]"
            @click="goto(item)"
          >
            <span>{{ item.label }}</span>
          </div>
          <div
            v-if="!filteredItems.length"
            class="search-empty"
          >
            暂无匹配结果
          </div>
        </div>

        <div class="search-footer">
          <span>↑/↓ 选择</span>
          <span>Enter 确认</span>
          <span>Esc 关闭</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { ArrowDown, Refresh, Search } from '@element-plus/icons-vue'

const emit = defineEmits(['toggle-sidebar', 'refresh'])

const auth = useAuthStore()
auth.restore()

const router = useRouter()

const searchVisible = ref(false)
const searchKeyword = ref('')
const activeIndex = ref(0)

const items = computed(() => [
  { label: '仪表盘', path: '/dashboard' },
  { label: '采购订单', path: '/purchase/orders' },
  { label: '供应商', path: '/purchase/suppliers' },
  { label: '销售订单', path: '/sales/orders' },
  { label: '库存管理', path: '/inventory' },
  { label: '应收 AR', path: '/finance/ar' },
  { label: '应付 AP', path: '/finance/ap' },
  { label: '报表中心 / 日清', path: '/reports/daily' },
  { label: '报表中心 / 月结', path: '/reports/monthly' },
  { label: '报表中心 / 库存透视', path: '/reports/pivot' },
  { label: '数据分析', path: '/analytics' },
  { label: '图书主数据', path: '/books' },
  { label: '用户管理', path: '/users' },
  { label: '系统监控 / 数据监控', path: '/monitor/data' },
  { label: '系统监控 / 系统接口', path: '/monitor/api' },
])

const filteredItems = computed(() => {
  const kw = searchKeyword.value.trim()
  if (!kw) return items.value
  return items.value.filter((i) => i.label.toLowerCase().includes(kw.toLowerCase()))
})

const onToggleSidebar = () => {
  emit('toggle-sidebar')
}

const onRefresh = () => {
  emit('refresh')
}

const openSearch = () => {
  searchVisible.value = true
  searchKeyword.value = ''
  activeIndex.value = 0
}

const closeSearch = () => {
  searchVisible.value = false
}

const moveActive = (delta) => {
  const len = filteredItems.value.length
  if (!len) return
  activeIndex.value = (activeIndex.value + delta + len) % len
}

const goto = (item) => {
  closeSearch()
  if (item?.path) {
    router.push(item.path)
  }
}

const confirmActive = () => {
  const item = filteredItems.value[activeIndex.value]
  if (item) goto(item)
}

const handleKeydown = (e) => {
  if (e.ctrlKey && e.key.toLowerCase() === 'k') {
    e.preventDefault()
    if (!searchVisible.value) {
      openSearch()
    }
  }
  if (e.key === 'Escape' && searchVisible.value) {
    e.preventDefault()
    closeSearch()
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeydown)
})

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
.menu-icon{
  display:flex;
  flex-direction:column;
  justify-content:center;
  gap:4px;
  width:16px;
}
.menu-icon span{
  display:block;
  height:2px;
  border-radius:999px;
  background:#7b8190;
}
.search-trigger{
  display:flex;
  align-items:center;
  margin-left:12px;
  padding:4px 10px;
  border-radius:999px;
  border:1px solid var(--line);
  color:#7b8190;
  cursor:pointer;
  font-size:13px;
}
.search-icon{
  margin-right:6px;
}
.search-placeholder{
  margin-right:10px;
}
.search-hotkey{
  padding:2px 6px;
  border-radius:6px;
  background:var(--primary-weak);
  color:var(--primary);
  font-size:12px;
}
.search-dialog :deep(.el-dialog__body){
  padding:0;
}
.search-dialog-body{
  padding:16px 16px 12px;
}
.icon-btn{ /* subtle hover glow for icon buttons */
  transition: box-shadow 180ms, transform 180ms;
}
.icon-btn:hover{ box-shadow: 0 6px 18px rgba(79,70,229,0.08); transform: translateY(-2px);} 
.search-result-list{
  margin-top:12px;
  max-height:260px;
  overflow:auto;
}
.search-result-item{
  padding:8px 10px;
  border-radius:6px;
  cursor:pointer;
}
.search-result-item.active{
  background:#4f8cff;
  color:#fff;
}
.search-empty{
  padding:12px 10px;
  color:#9ca3af;
  font-size:13px;
}
.search-footer{
  margin-top:10px;
  display:flex;
  gap:12px;
  font-size:12px;
  color:#9ca3af;
}
</style>
