<template>
  <el-menu
    class="menu"
    :default-active="$route.path"
    router
    :collapse="collapsed"
  >
    <div class="logo">
      📚
      <transition name="fade" mode="out-in">
        <span v-if="!collapsed">书店进销存</span>
      </transition>
    </div>

    <el-menu-item index="/dashboard">
      <el-icon><Grid /></el-icon>
      <span>仪表盘</span>
    </el-menu-item>

    <el-sub-menu index="purchase">
      <template #title>
        <el-icon><ShoppingCart /></el-icon>
        <span>采购管理</span>
      </template>
      <el-menu-item index="/purchase/orders">采购订单</el-menu-item>
      <el-menu-item index="/purchase/suppliers">供应商</el-menu-item>
    </el-sub-menu>

    <el-sub-menu index="sales">
      <template #title>
        <el-icon><Tickets /></el-icon>
        <span>销售管理</span>
      </template>
      <el-menu-item index="/sales/orders">销售订单</el-menu-item>
    </el-sub-menu>

    <el-menu-item index="/inventory">
      <el-icon><Box /></el-icon>
      <span>库存管理</span>
    </el-menu-item>

    <el-sub-menu index="finance">
      <template #title>
        <el-icon><Coin /></el-icon>
        <span>应收应付</span>
      </template>
      <el-menu-item index="/finance/ar">应收 AR</el-menu-item>
      <el-menu-item index="/finance/ap">应付 AP</el-menu-item>
    </el-sub-menu>

    <el-sub-menu index="reports">
      <template #title>
        <el-icon><PieChart /></el-icon>
        <span>报表中心</span>
      </template>
      <el-menu-item index="/reports/daily">日清</el-menu-item>
      <el-menu-item index="/reports/monthly">月结</el-menu-item>
      <el-menu-item index="/reports/stock-counts">盘点</el-menu-item>
      <el-menu-item index="/reports/purchase-stats">进货统计</el-menu-item>
      <el-menu-item index="/reports/sales-stats">出货统计</el-menu-item>
      <el-menu-item index="/reports/pivot">库存透视</el-menu-item>
      <el-menu-item index="/analytics">数据分析</el-menu-item>
    </el-sub-menu>

    <el-sub-menu index="monitor">
      <template #title>
        <el-icon><Monitor /></el-icon>
        <span>系统监控</span>
      </template>
      <el-menu-item index="/monitor/data">数据监控</el-menu-item>
      <el-menu-item index="/monitor/api">系统接口</el-menu-item>
    </el-sub-menu>

    <el-menu-item index="/books">
      <el-icon><Notebook /></el-icon>
      <span>图书主数据</span>
    </el-menu-item>

    <el-menu-item v-if="role === 'admin'" index="/users">
      <el-icon><User /></el-icon>
      <span>用户管理</span>
    </el-menu-item>

    <el-menu-item index="/change-password">
      <el-icon><User /></el-icon>
      <span>修改密码</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '@/store/auth'
import { Grid, ShoppingCart, Tickets, Box, Coin, PieChart, Notebook, User, Monitor } from '@element-plus/icons-vue'

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: false,
  },
})

const auth = useAuthStore()
auth.restore()
const role = computed(() => auth.role)
const collapsed = computed(() => props.collapsed)
</script>

<style scoped>
.menu{
  height:100%;
  border:none;
  overflow-y:auto;
  scrollbar-width:thin;
  scrollbar-color:rgba(148,163,184,0.8) transparent;
}
.logo{
  padding:14px 14px 10px;
  font-weight:800;
  font-size:18px;
  display:flex;
  align-items:center;
  justify-content:flex-start;
  gap:8px;
  /* glassish background for logo */
  -webkit-backdrop-filter: blur(6px) saturate(110%);
  backdrop-filter: blur(6px) saturate(110%);
}
.logo span{
  margin-left:4px;
  white-space: nowrap;
  overflow: hidden;
}
.menu::-webkit-scrollbar{
  width:6px;
}
.menu::-webkit-scrollbar-track{
  background:transparent;
}
.menu::-webkit-scrollbar-thumb{
  background:linear-gradient(to bottom, rgba(148,163,184,0.6), rgba(148,163,184,0));
  border-radius:999px;
}
.menu:hover::-webkit-scrollbar-thumb{
  background:rgba(148,163,184,0.9);
}

/* small fade transition used for logo text */
.fade-enter-active, .fade-leave-active{
  transition: opacity 0.3s cubic-bezier(0.4, 0, 0.2, 1), transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.fade-enter-from, .fade-leave-to{
  opacity:0;
  transform: translateX(-10px);
}
.fade-enter-to, .fade-leave-from{
  opacity:1;
  transform: translateX(0);
}

/* icon slight scale when collapsing */
:deep(.el-menu--collapse) .el-icon{
  transform: scale(0.92);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* transparent background to allow global glass to show */
:deep(.el-menu){
  background: transparent;
  border-right: none;
}

/* Prevent text wrapping during collapse animation */
:deep(.el-menu-item), :deep(.el-sub-menu__title) {
  white-space: nowrap;
  overflow: hidden;
}
:deep(.el-menu-item .el-icon), :deep(.el-sub-menu__title .el-icon) {
  transition: transform 0.3s;
}
</style>
