<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">日清报表</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;align-items:center;gap:8px;">
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <div class="card" style="padding:12px;">
      <p>日期：{{ data.date }}</p>
      <p>当日进货：￥{{ Number(data.inbound||0).toFixed(2) }}</p>
      <p>当日出货：￥{{ Number(data.outbound||0).toFixed(2) }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from '@/utils/request'

const today = new Date().toISOString().slice(0,10)
const date = ref(today)
const data = ref({})

const load = async () => {
  const res = await axios.get('/reports/daily', { params:{ date:date.value } })
  data.value = res.data
}
load()
</script>
