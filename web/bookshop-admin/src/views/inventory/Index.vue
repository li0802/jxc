<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">库存台账</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="原因">
        <el-select v-model="q.reason" placeholder="全部" clearable style="width:140px">
          <el-option label="销售出库" value="SO" />
          <el-option label="收货入库" value="GRN" />
          <el-option label="调拨" value="TRANSFER" />
          <el-option label="盘点" value="ADJUSTMENT" />
        </el-select>
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker v-model="q.dates" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="仓库ID">
        <el-input v-model.number="q.locationId" placeholder="仓库ID" style="width:140px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="eventTime" label="时间" width="180">
        <template #default="{ row }">{{ formatDate(row.eventTime) }}</template>
      </el-table-column>
      <el-table-column prop="bookId" label="图书ID" width="100" />
      <el-table-column prop="locationId" label="仓库ID" width="100" />
      <el-table-column prop="reason" label="原因" width="120" />
      <el-table-column prop="qtyChange" label="数量" width="100" align="right" />
      <el-table-column prop="cost" label="单价" width="120" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatNumber(row.cost) }}</span></template>
      </el-table-column>
    </el-table>

    <div class="flex items-center" style="justify-content:flex-end;margin-top:12px;">
      <el-pagination
        background
        layout="prev, pager, next, jumper"
        :total="total"
        :page-size="page.size"
        :current-page="page.number + 1"
        @current-change="onPage"
      />
    </div>
    <div class="mb-2">
      <el-button @click="onExport">导出台账 CSV</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { getLedger, exportLedgerCsv } from '@/services/inventory'
import { formatDate, formatNumber } from '@/utils/format'

const q = reactive<{ reason: string; dates: any; locationId: any; page: number; size: number }>({ reason: '', dates: '', locationId: null, page: 0, size: 10 })
const page = reactive({ number: 0, size: 10 })
const total = ref(0)
const loading = ref(false)
const rows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    const params: any = { page: page.number, size: page.size, reason: q.reason || undefined }
    if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
    if (q.locationId) params.locationId = q.locationId
    const data: any = await getLedger(params)
    rows.value = data.content || []
    total.value = data.totalElements || 0
  } finally {
    loading.value = false
  }
}
const reset = () => { q.reason = ''; q.dates=''; q.locationId=null; page.number = 0; load() }
const onPage = (p: number) => { page.number = p - 1; load() }
onMounted(load)

const onExport = async () => {
  const params: any = { reason: q.reason || undefined }
  if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
  if (q.locationId) params.locationId = q.locationId
  await exportLedgerCsv(params)
}
</script>
