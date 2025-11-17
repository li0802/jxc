<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">出货统计</h2>

    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
      <span>日期</span>
      <el-date-picker
        v-model="range"
        type="daterange"
        range-separator="-"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
      />
      <span>粒度</span>
      <el-select v-model="granularity" style="width:120px;">
        <el-option label="按日" value="day" />
        <el-option label="按月" value="month" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="card" style="padding:12px;margin-bottom:10px;">
      <h3 style="margin:0 0 8px;">出货金额</h3>
      <div id="salesStatsChart" style="height:280px;"></div>
    </div>

    <el-table :data="rows" stripe class="card">
      <el-table-column prop="date" label="日期/月" width="140" />
      <el-table-column prop="qty" label="数量" width="120" />
      <el-table-column prop="amount" label="金额">
        <template #default="{ row }">
          ￥{{ Number(row.amount || 0).toFixed(2) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, ref } from 'vue'
import axios from '@/utils/request'

const today = new Date()
const sevenAgo = new Date(today)
sevenAgo.setDate(today.getDate() - 6)

const formatDate = (d) => d.toISOString().slice(0, 10)

const range = ref([formatDate(sevenAgo), formatDate(today)])
const granularity = ref('day')
const rows = ref([])

const buildChart = () => {
  const el = document.getElementById('salesStatsChart')
  if (!el) return
  const chart = echarts.init(el)
  const labels = rows.value.map(r => r.date)
  const amounts = rows.value.map(r => Number(r.amount || 0))

  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: labels },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#e5e7eb' } } },
    series: [
      {
        name: '出货金额',
        type: 'line',
        data: amounts,
        smooth: true,
        areaStyle: { color: 'rgba(59,130,246,0.16)' },
        lineStyle: { width: 3, color: '#3b82f6' },
        showSymbol: false
      }
    ]
  })
}

const load = async () => {
  if (!range.value || range.value.length !== 2) return
  const [from, to] = range.value
  const { data } = await axios.get('/reports/sales-stats', {
    params: { from, to, granularity: granularity.value }
  })
  rows.value = data || []
  buildChart()
}

const reset = () => {
  range.value = [formatDate(sevenAgo), formatDate(today)]
  granularity.value = 'day'
  load()
}

onMounted(load)
</script>

