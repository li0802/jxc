<template>
  <div class="p-4">
    <div class="font-bold text-lg mb-6">CloudBook Admin</div>
    <el-menu :default-active="$route.path" router>
      <el-menu-item index="/">
        <span>Overview</span>
      </el-menu-item>
      <el-menu-item index="/purchase">
        <span>采购</span>
      </el-menu-item>
      <el-menu-item index="/sales">
        <span>销售</span>
      </el-menu-item>
      <el-menu-item index="/inventory">
        <span>库存</span>
      </el-menu-item>
      <el-menu-item index="/inventory/balance">
        <span>库存结存</span>
      </el-menu-item>
      <el-menu-item index="/ar">
        <span>应收</span>
      </el-menu-item>
      <el-menu-item index="/ap">
        <span>应付</span>
      </el-menu-item>
      <el-menu-item index="/books">
        <span>图书</span>
      </el-menu-item>
      <el-sub-menu index="reports">
        <template #title>报表</template>
        <el-menu-item index="/reports/daily">日清</el-menu-item>
        <el-menu-item index="/reports/monthly">月结</el-menu-item>
        <el-menu-item index="/reports/purchase">进货统计</el-menu-item>
        <el-menu-item index="/reports/sales">出货统计</el-menu-item>
        <el-menu-item index="/reports/inventory-pivot">库存透视</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="settings" v-if="isAdmin">
        <template #title>系统</template>
        <el-menu-item index="/settings/users">用户与角色</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>
<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
const user = useUserStore()
const isAdmin = computed(() => user.roles.includes('ROLE_ADMIN'))
</script>
