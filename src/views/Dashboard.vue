<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">仪表盘</h2>
    <div class="grid4">
      <StatCard title="本月采购额" :value="stats.purchaseMonthly" :delta="8.2" />
      <StatCard title="本月销售额" :value="stats.salesMonthly" :delta="12.5" />
      <StatCard title="库存总值" :value="stats.inventoryValue" :delta="-3.1" />
      <StatCard title="未收/未付" :value="stats.arap" :delta="1.4" />
    </div>
    <div style="margin-top:16px;display:grid;grid-template-columns:2fr 1fr;gap:16px;">
      <div class="card" style="padding:10px;">
        <div id="trendChart" style="height:320px;"></div>
      </div>
      <div class="card" style="padding:10px;">
        <div id="ringChart" style="height:320px;"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, reactive } from 'vue'
import axios from '@/utils/request'
import StatCard from '@/components/StatCard.vue'

const stats = reactive({
  purchaseMonthly: 0,
  salesMonthly: 0,
  inventoryValue: 0,
  arap: 0
})

onMounted(async () => {
  const { data } = await axios.get('/dashboard/stats')
  stats.purchaseMonthly = Number(data.purchaseMonthly || 0)
  stats.salesMonthly = Number(data.salesMonthly || 0)
  stats.inventoryValue = Number(data.inventoryValue || 0)
  stats.arap = Number(data.arap || 0)

  const trendEl = document.getElementById('trendChart')
  const ringEl = document.getElementById('ringChart')
  const trend = echarts.init(trendEl)
  const ring = echarts.init(ringEl)

  const months = ['1月','2月','3月','4月','5月','6月']
  const purchase = [12000,13000,9000,15000,11000,12500]
  const sales = [14000,16000,12000,17000,15000,18600]

  trend.setOption({
    tooltip:{ trigger:'axis' },
    legend:{ data:['采购','销售'] },
    grid:{ left:30,right:20,top:40,bottom:30 },
    xAxis:{ type:'category', data:months },
    yAxis:{ type:'value', splitLine:{ lineStyle:{ color:'#e5e7eb' } } },
    series:[
      { name:'采购', type:'line', data:purchase, smooth:true },
      { name:'销售', type:'line', data:sales, smooth:true }
    ]
  })

  ring.setOption({
    tooltip:{ trigger:'item' },
    legend:{ top:'bottom' },
    series:[{
      type:'pie',
      radius:['50%','80%'],
      avoidLabelOverlap:false,
      label:{ formatter:'{b}\n{d}%' },
      data:[
        { name:'图书类A', value:252 },
        { name:'图书类B', value:166 },
        { name:'图书类C', value:31 }
      ]
    }]
  })
})
</script>
