<template>
  <div class="chart-wrap card" ref="root" style="height:320px;">
    <div ref="chartEl" style="width:100%;height:100%;"></div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import * as echarts from 'echarts'

const chartEl = ref(null)
const root = ref(null)
let chart = null

onMounted(()=>{
  if(!chartEl.value) return
  chart = echarts.init(chartEl.value, null, { renderer: 'canvas' })
  const option = {
    tooltip: { trigger: 'axis' },
    toolbox: { feature: { saveAsImage: {} } },
    dataZoom: [{ type: 'slider', start: 20, end: 100 }, { type: 'inside' }],
    xAxis: { type: 'category', data: ['Mon','Tue','Wed','Thu','Fri','Sat','Sun'] },
    yAxis: { type: 'value' },
    series: [{ name: '销量', type: 'bar', data: [120, 200, 150, 80, 70, 110, 130], smooth: true }]
  }
  chart.setOption(option)
  const resize = () => chart && chart.resize()
  window.addEventListener('resize', resize)
  onBeforeUnmount(()=>{
    window.removeEventListener('resize', resize)
  })
})

onBeforeUnmount(()=>{
  if(chart) chart.dispose()
})
</script>

<style scoped>
.chart-wrap{ padding:12px; }
</style>
