<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">月结</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="日期范围">
        <el-date-picker v-model="q.dates" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="仓库ID">
        <el-input v-model.number="q.locationId" placeholder="仓库ID" style="width:140px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
      <el-form-item>
        <el-button @click="onExport">导出 CSV</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="month" label="月份" width="120" />
      <el-table-column prop="inQty" label="入库数量" width="120" />
      <el-table-column prop="inVal" label="入库金额" width="140" />
      <el-table-column prop="outQty" label="出库数量" width="120" />
      <el-table-column prop="outVal" label="出库金额" width="140" />
      <el-table-column prop="netQty" label="净变动数量" width="140" />
      <el-table-column prop="closeQty" label="累计数量" width="140" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { monthlyClose } from '@/services/reports'

const q = reactive<{ dates: any; locationId: any }>({ dates: '', locationId: null })
const rows = ref<any[]>([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
    if (q.locationId) params.locationId = q.locationId
    rows.value = await monthlyClose(params)
  } finally { loading.value = false }
}
const reset = () => { q.dates=''; q.locationId=null; rows.value=[] }

import { exportCSV } from '@/utils/csv'
const onExport = () => {
  const headers = ['月份','入库数量','入库金额','出库数量','出库金额','净变动数量','累计数量']
  const data = rows.value.map((r:any) => [r.month, r.inQty, r.inVal, r.outQty, r.outVal, r.netQty, r.closeQty])
  exportCSV('monthly_close.csv', headers, data)
}
</script>
