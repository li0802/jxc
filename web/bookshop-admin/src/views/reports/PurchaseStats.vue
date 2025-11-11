<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">进货统计</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="日期">
        <el-date-picker v-model="q.dates" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="粒度">
        <el-select v-model="q.granularity" style="width:120px">
          <el-option label="按日" value="day" />
          <el-option label="按月" value="month" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
      <el-form-item label="仓库ID">
        <el-input v-model.number="q.locationId" placeholder="仓库ID" style="width:140px" />
      </el-form-item>
      <el-form-item>
        <el-button @click="onExport">导出 CSV</el-button>
      </el-form-item>
    </el-form>
    <ChartCard title="进货金额" :option="chartOption" height="320px" />
    <el-table :data="rows" class="mt-4">
      <el-table-column prop="key" label="日期/月份" width="140" />
      <el-table-column prop="qty" label="数量" width="140" />
      <el-table-column prop="value" label="金额" width="160" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { purchaseStats } from '@/services/reports'
import ChartCard from '@/components/ChartCard.vue'

const q = reactive<{ dates: any; granularity: 'day'|'month'; locationId: any }>({ dates: '', granularity: 'day', locationId: null })
const rows = ref<any[]>([])
const chartOption = ref<any>({})

const load = async () => {
  const params: any = { granularity: q.granularity }
  if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
  if (q.locationId) params.locationId = q.locationId
  rows.value = await purchaseStats(params)
  const x = rows.value.map((r:any) => r.key)
  const y = rows.value.map((r:any) => r.value)
  chartOption.value = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: x },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: y, barMaxWidth: 28 }],
  }
}

import { exportCSV } from '@/utils/csv'
const onExport = () => {
  const headers = ['日期/月份','数量','金额']
  const data = rows.value.map((r:any) => [r.key, r.qty, r.value])
  exportCSV('purchase_stats.csv', headers, data)
}
</script>
