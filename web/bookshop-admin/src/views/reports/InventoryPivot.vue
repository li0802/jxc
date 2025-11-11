<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">库存透视</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="维度">
        <el-select v-model="q.dim" style="width:160px">
          <el-option label="按图书" value="book" />
          <el-option label="按仓库" value="location" />
        </el-select>
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker v-model="q.dates" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column v-if="q.dim==='book'" prop="bookId" label="图书ID" width="140" />
      <el-table-column v-if="q.dim==='location'" prop="locationId" label="仓库ID" width="140" />
      <el-table-column prop="inQty" label="入库数量" width="140" />
      <el-table-column prop="inVal" label="入库金额" width="160" />
      <el-table-column prop="outQty" label="出库数量" width="140" />
      <el-table-column prop="outVal" label="出库金额" width="160" />
      <el-table-column prop="netQty" label="净变动数量" width="160" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import http from '@/api/http'

const q = reactive<{ dim: 'book'|'location'; dates: any }>({ dim: 'book', dates: '' })
const rows = ref<any[]>([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const params: any = { page: 0, size: 5000 }
    if (q.dates && q.dates.length === 2) { params.from = q.dates[0]; params.to = q.dates[1] }
    const data: any = await http.get('/reports/ledger', { params })
    const list: any[] = data?.content ?? []
    const map: Record<string, { inQty: number; inVal: number; outQty: number; outVal: number } & any> = {}
    for (const r of list) {
      const key = q.dim === 'book' ? String(r.bookId) : String(r.locationId)
      const g = (map[key] ||= { inQty: 0, inVal: 0, outQty: 0, outVal: 0 })
      const qty = Number(r.qtyChange ?? 0)
      const val = Math.abs(qty * Number(r.cost ?? 0))
      if (qty > 0) { g.inQty += qty; g.inVal += val } else if (qty < 0) { g.outQty += Math.abs(qty); g.outVal += val }
      if (q.dim === 'book') g.bookId = r.bookId; else g.locationId = r.locationId
    }
    rows.value = Object.values(map).map((g:any) => ({ ...g, netQty: Number((g.inQty - g.outQty).toFixed(2)) }))
  } finally { loading.value = false }
}
</script>

