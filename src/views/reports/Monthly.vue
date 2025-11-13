<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">月结报表</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;align-items:center;gap:8px;">
      <el-date-picker v-model="month" type="month" value-format="YYYY-MM" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <div class="card" style="padding:12px;">
      <p>月份：{{ data.month }}</p>
      <p>进货合计：￥{{ Number(data.inbound||0).toFixed(2) }}</p>
      <p>销售合计：￥{{ Number(data.outbound||0).toFixed(2) }}</p>
      <p>毛利估算：￥{{ Number(data.profit||0).toFixed(2) }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from '@/utils/request'

const month = ref(new Date().toISOString().slice(0,7))
const data = ref({})

const load = async () => {
  const res = await axios.get('/reports/monthly', { params:{ month:month.value } })
  data.value = res.data
}
load()
</script>
