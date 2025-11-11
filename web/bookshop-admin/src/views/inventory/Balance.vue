<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">库存结存</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="日期">
        <el-date-picker v-model="q.dates" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="仓库ID">
        <el-input v-model.number="q.locationId" placeholder="仓库ID" style="width:140px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button @click="onExport">导出 CSV</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="bookId" label="图书ID" width="120" />
      <el-table-column prop="title" label="书名" min-width="220" />
      <el-table-column prop="qty" label="在库数量" width="140" />
      <el-table-column prop="estCost" label="估算成本单价" width="160" />
      <el-table-column prop="estValue" label="估算库存价值" width="180" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { inventoryBalance } from '@/services/reports'
import { getBook } from '@/services/books'
import { exportCSV } from '@/utils/csv'

const q = reactive<{ dates: any; locationId: any }>({ dates: '', locationId: null })
const rows = ref<any[]>([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
    if (q.locationId) params.locationId = q.locationId
    const data = await inventoryBalance(params)
    // 取唯一书籍ID，批量查询详情（逐个 GET /books/{id}）
    const uniq = Array.from(new Set(data.map((x:any) => x.bookId).filter(Boolean)))
    const info: Record<string, any> = {}
    await Promise.all(uniq.map(async (id:any) => {
      try { info[id] = await getBook(id) } catch {}
    }))
    rows.value = data.map((x:any) => ({ ...x, title: info[x.bookId]?.title }))
  } finally { loading.value = false }
}
const reset = () => { q.dates=''; q.locationId=null; rows.value=[] }

const onExport = () => {
  const headers = ['图书ID','书名','在库数量','估算成本单价','估算库存价值']
  const data = rows.value.map((r:any) => [r.bookId, r.title || '', r.qty, r.estCost, r.estValue])
  exportCSV('inventory_balance.csv', headers, data)
}
</script>
