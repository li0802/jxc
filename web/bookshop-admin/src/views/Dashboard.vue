<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import ChartCard from '@/components/ChartCard.vue'
import LatestTransactions from '@/components/LatestTransactions.vue'
import { getDashboardSummary, getMonthlySeries } from '@/services/dashboard'
import { formatCNY } from '@/utils/format'

const summary = reactive({
  earnings: 0, spendings: 0, savings: 0, inventoryValue: 0,
  savingsBreakdown: { dream: 0, edu: 0, health: 0 } as any,
})
const barOption = reactive({} as any)
const pieOption = reactive({} as any)

onMounted(async () => {
  const s = await getDashboardSummary()
  Object.assign(summary, s)

  const { months, earnings, spendings } = await getMonthlySeries()
  Object.assign(barOption, {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出'] },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [
      { name: '收入', type: 'bar', data: earnings, barMaxWidth: 28 },
      { name: '支出', type: 'bar', data: spendings, barMaxWidth: 28 },
    ],
  })

  Object.assign(pieOption, {
    tooltip: { trigger: 'item' },
    legend: { top: 0 },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { name: '梦想储蓄', value: s.savingsBreakdown?.dream ?? 0 },
          { name: '教育资金', value: s.savingsBreakdown?.edu ?? 0 },
          { name: '医疗健康', value: s.savingsBreakdown?.health ?? 0 },
        ],
      },
    ],
  })
})
</script>

<template>
  <div class="space-y-6 cn-body">
    <div class="grid" style="grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px;">
      <el-card><div>📈 收入<br/><b class="number-font">{{ formatCNY(summary.earnings) }}</b></div></el-card>
      <el-card><div>💳 支出<br/><b class="number-font">{{ formatCNY(summary.spendings) }}</b></div></el-card>
      <el-card><div>💰 储蓄<br/><b class="number-font">{{ formatCNY(summary.savings) }}</b></div></el-card>
      <el-card><div>📦 库存价值<br/><b class="number-font">{{ formatCNY(summary.inventoryValue) }}</b></div></el-card>
    </div>

    <ChartCard title="统计概览" :option="barOption" height="320px" />
    <ChartCard title="储蓄占比" :option="pieOption" height="280px" />

    <LatestTransactions />
  </div>
  </template>
