<template>
  <el-card>
    <template #header>
      <div class="flex items-center justify-between">
        <div class="font-medium">最新交易</div>
      </div>
    </template>
    <el-table :data="items" size="small" v-loading="loading">
      <el-table-column prop="date" label="日期" width="160">
        <template #default="{ row }">{{ formatDate(row.date) }}</template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="100" />
      <el-table-column prop="partner" label="往来方" min-width="160" />
      <el-table-column prop="amount" label="金额" width="140" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatCNY(row.amount) }}</span></template>
      </el-table-column>
    </el-table>
  </el-card>
  </template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { formatCNY, formatDate } from '@/utils/format'
import { getLatestTransactions } from '@/services/dashboard'

type Tx = { id: string; date: string | number; type: string; partner: string; amount: number }
const loading = ref(false)
const items = ref<Tx[]>([])

onMounted(async () => {
  loading.value = true
  try {
    items.value = await getLatestTransactions()
  } finally {
    loading.value = false
  }
})
</script>

