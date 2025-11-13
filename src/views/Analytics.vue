<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">数据分析</h2>
    <div class="grid2">
      <div class="card" style="padding:10px;">
        <div id="ring" style="height:320px;"></div>
      </div>
      <div class="card" style="padding:10px;">
        <div id="stack" style="height:320px;"></div>
      </div>
    </div>
    <div class="card" style="margin-top:12px;padding:10px;">
      <div id="funnel" style="height:320px;"></div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted } from 'vue'
import axios from '@/utils/request'

onMounted(async () => {
  const booksRes = await axios.get('/books', { params:{ page:0, size:200 } })
  const books = (booksRes.data.content || booksRes.data)

  const ring = echarts.init(document.getElementById('ring'))
  ring.setOption({
    tooltip:{ trigger:'item' },
    legend:{ top:'bottom' },
    series:[{
      type:'pie',
      radius:['45%','80%'],
      data: books.map(b => ({ name:b.title, value:b.stock * b.price })),
      label:{ formatter:'{b}\n{d}%' }
    }]
  })

  const stack = echarts.init(document.getElementById('stack'))
  stack.setOption({
    tooltip:{ trigger:'axis' },
    legend:{ data:['采购','销售'] },
    grid:{ left:40,right:20,top:40,bottom:30 },
    xAxis:{ type:'category', data:['1月','2月','3月','4月','5月','6月'] },
    yAxis:{ type:'value' },
    series:[
      { name:'采购', type:'bar', stack:'总量', data:[12000,13000,9000,15000,11000,12500] },
      { name:'销售', type:'bar', stack:'总量', data:[14000,16000,12000,17000,15000,18600] }
    ]
  })

  const funnel = echarts.init(document.getElementById('funnel'))
  funnel.setOption({
    title:{ text:'订单转化(示意)' },
    tooltip:{},
    series:[{
      type:'funnel',
      data:[
        { value: 100, name:'创建' },
        { value: 80, name:'草稿编辑' },
        { value: 60, name:'确认' },
        { value: 45, name:'完成' }
      ],
      label:{ position:'inside' }
    }]
  })
})
</script>

<style scoped>
.grid2{
  display:grid;
  grid-template-columns:1fr 1fr;
  gap:12px;
}
@media (max-width:1200px){
  .grid2{ grid-template-columns:1fr; }
}
</style>
