<template>
  <div>
    <div class="grid4">
      <StatCard title="本月采购额" :value="stats.purchaseMonthly" :delta="8.2" />
      <StatCard title="本月销售额" :value="stats.salesMonthly" :delta="12.5" />
      <StatCard title="库存总值" :value="stats.inventoryValue" :delta="-3.1" />
      <StatCard title="未收/未付" :value="stats.arap" :delta="1.4" />
    </div>

    <div class="charts-row">
      <div class="card charts-left">
        <div id="trendChart" class="chart"></div>
      </div>
      <div class="card charts-right">
        <div class="timeline-header">
          <div class="timeline-title">最近交易</div>
          <div class="timeline-subtitle">今日订单动态</div>
        </div>
        <div class="timeline-scroll">
          <ul class="timeline-list">
            <li
              v-for="item in timelineData"
              :key="item.id"
              class="timeline-item"
            >
              <div
                class="timeline-dot"
                :style="{ backgroundColor: item.color }"
              />
              <div class="timeline-content">
                <div class="timeline-time">{{ item.time }}</div>
                <div class="timeline-text">
                  {{ item.text }}
                </div>
              </div>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <div class="card shipment-card">
      <div class="shipment-header">
        <div class="shipment-title">出货统计</div>
        <div class="shipment-subtitle">本年出货趋势（按销售额）</div>
      </div>
      <div id="shipmentChart" class="chart shipment-chart"></div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, reactive, ref } from 'vue'
import axios from '@/utils/request'
import StatCard from '@/components/StatCard.vue'

const stats = reactive({
  purchaseMonthly: 0,
  salesMonthly: 0,
  inventoryValue: 0,
  arap: 0,
  todaySales: 0,
  salesDayRate: 0
})

const timelineData = ref([])

const formatTime = (iso) => {
  if (!iso) return ''
  const d = new Date(iso)
  const h = d.getHours()
  const m = d.getMinutes().toString().padStart(2, '0')
  const period = h < 12 ? '上午' : '下午'
  const hour12 = h % 12 === 0 ? 12 : h % 12
  return `${period} ${hour12.toString().padStart(2, '0')}:${m}`
}

onMounted(async () => {
  const [statsRes, trendRes, recentRes] = await Promise.all([
    axios.get('/dashboard/stats'),
    axios.get('/dashboard/trend'),
    axios.get('/dashboard/recent-transactions')
  ])

  const statsData = statsRes.data || {}
  stats.purchaseMonthly = Number(statsData.purchaseMonthly || 0)
  stats.salesMonthly = Number(statsData.salesMonthly || 0)
  stats.inventoryValue = Number(statsData.inventoryValue || 0)
  stats.arap = Number(statsData.arap || 0)
  stats.todaySales = Number(statsData.todaySales || 0)
  stats.salesDayRate = Number(statsData.salesDayRate || 0)

  const trendData = trendRes.data || {}
  const labels = trendData.labels || []
  const purchase = (trendData.purchase || []).map(Number)
  const sales = (trendData.sales || []).map(Number)

  const trendEl = document.getElementById('trendChart')
  if (trendEl) {
    const trend = echarts.init(trendEl)
    trend.setOption({
      tooltip: { 
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.8)',
        backdropFilter: 'blur(10px)',
        borderColor: 'rgba(255,255,255,0.5)',
        textStyle: { color: '#0f172a' }
      },
      legend: { 
        data: ['采购', '销售'],
        bottom: 0,
        itemWidth: 12,
        itemHeight: 12,
        textStyle: { color: '#64748b' }
      },
      grid: { left: 20, right: 20, top: 20, bottom: 40, containLabel: true },
      xAxis: { 
        type: 'category', 
        data: labels,
        axisLine: { show: true, lineStyle: { color: 'rgba(0,0,0,0.1)' } },
        axisTick: { show: true, alignWithLabel: true, lineStyle: { color: 'rgba(0,0,0,0.1)' } },
        axisLabel: { color: '#94a3b8' }
      },
      yAxis: { 
        type: 'value', 
        splitLine: { lineStyle: { type: 'dashed', color: 'rgba(0,0,0,0.1)' } },
        axisLabel: { color: '#94a3b8' }
      },
      series: [
        { 
          name: '采购', 
          type: 'line', 
          data: purchase, 
          smooth: true,
          showSymbol: false,
          itemStyle: { color: '#8b5cf6' },
          lineStyle: { width: 3, shadowColor: 'rgba(139,92,246,0.3)', shadowBlur: 10 }
        },
        { 
          name: '销售', 
          type: 'line', 
          data: sales, 
          smooth: true,
          showSymbol: false,
          itemStyle: { color: '#6366f1' },
          lineStyle: { width: 3, shadowColor: 'rgba(99,102,241,0.3)', shadowBlur: 10 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(99,102,241,0.2)' },
              { offset: 1, color: 'rgba(99,102,241,0)' }
            ])
          }
        }
      ]
    })
  }

  const shipmentEl = document.getElementById('shipmentChart')
  if (shipmentEl) {
    const shipment = echarts.init(shipmentEl)
    shipment.setOption({
      tooltip: { 
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.8)',
        backdropFilter: 'blur(10px)',
        borderColor: 'rgba(255,255,255,0.5)',
        textStyle: { color: '#0f172a' }
      },
      grid: { left: 20, right: 20, top: 20, bottom: 20, containLabel: true },
      xAxis: { 
        type: 'category', 
        data: labels,
        axisLine: { show: true, lineStyle: { color: 'rgba(0,0,0,0.1)' } },
        axisTick: { show: true, alignWithLabel: true, lineStyle: { color: 'rgba(0,0,0,0.1)' } },
        axisLabel: { color: '#94a3b8' }
      },
      yAxis: { 
        type: 'value', 
        splitLine: { lineStyle: { type: 'dashed', color: 'rgba(0,0,0,0.1)' } },
        axisLabel: { color: '#94a3b8' }
      },
      series: [
        {
          name: '出货金额',
          type: 'line',
          data: sales,
          smooth: true,
          showSymbol: false,
          itemStyle: { color: '#06b6d4' }, /* Cyan */
          lineStyle: { width: 3, color: '#06b6d4', shadowColor: 'rgba(6,182,212,0.3)', shadowBlur: 10 },
          areaStyle: { 
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(6,182,212,0.2)' },
              { offset: 1, color: 'rgba(6,182,212,0)' }
            ]) 
          }
        }
      ]
    })
  }

  const colors = ['#3b82f6', '#6366f1', '#22c55e', '#eab308', '#f97316', '#ec4899']
  const recentRaw = recentRes.data || []
  timelineData.value = recentRaw.map((item, idx) => ({
    id: `${item.type}-${item.code}-${idx}`,
    time: formatTime(item.time),
    text: `${item.type} ${item.code} ￥${Number(item.amount || 0).toFixed(2)}`,
    color: colors[idx % colors.length]
  }))
})
</script>

<style scoped>
.charts-row{
  margin-top:16px;
  display:grid;
  grid-template-columns:2fr 1fr;
  gap:16px;
}
.charts-left,
.charts-right{
  padding:10px;
}
.chart{
  height:320px;
}

/* 右侧最近交易卡片内部可以滚动 */
.charts-right{
  display:flex;
  flex-direction:column;
  max-height:320px;
}
.timeline-scroll{
  flex:1;
  overflow-y:auto;
  padding-right:4px;
  /* 默认隐藏滚动条（Firefox） */
  scrollbar-width:none;
}

.timeline-header{
  padding:4px 4px 8px 4px;
}
.timeline-title{
  font-size:16px;
  font-weight:600;
  margin-bottom:2px;
}
.timeline-subtitle{
  font-size:12px;
  color:var(--text-muted);
}
.timeline-list{
  list-style:none;
  margin:0;
  padding:0 0 4px 14px;
  border-left:1px solid var(--line);
}
.timeline-item{
  position:relative;
  display:flex;
  padding:10px 0 10px 6px;
}
.timeline-dot{
  position:absolute;
  left:-7px;
  top:16px;
  width:10px;
  height:10px;
  border-radius:999px;
  background:#3b82f6;
  box-shadow:0 0 0 3px #fff;
}
.timeline-content{
  flex:1;
}
.timeline-time{
  font-size:12px;
  color:var(--text-muted);
  margin-bottom:2px;
}
.timeline-text{
  font-size:13px;
}
.timeline-link{
  margin-left:4px;
  color:#2563eb;
  cursor:pointer;
}
/* WebKit 滚动条样式：默认宽度为 0，hover 时显示细灰条，并带 0.3s 过渡动画 */
.timeline-scroll::-webkit-scrollbar{
  width:0;
  transition:width 0.3s ease;
}
.timeline-scroll:hover::-webkit-scrollbar{
  width:6px;
}
.timeline-scroll::-webkit-scrollbar-track{
  background:transparent;
}
.timeline-scroll::-webkit-scrollbar-thumb{
  background:#d4d4d8;
  border-radius:999px;
}
.timeline-scroll:hover{
  /* Firefox 在 hover 时显示细滚动条 */
  scrollbar-width:thin;
  scrollbar-color:#d4d4d8 transparent;
}

.shipment-card{
  margin-top:16px;
  padding:12px 10px 18px;
}
.shipment-header{
  padding:4px 8px 0;
}
.shipment-title{
  font-size:16px;
  font-weight:600;
}
.shipment-subtitle{
  margin-top:2px;
  font-size:12px;
  color:var(--text-muted);
}
.shipment-chart{
  margin-top:8px;
  height:260px;
}

@media (max-width:1024px){
  .charts-row{
    grid-template-columns:1fr;
  }
}
</style>

