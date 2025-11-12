<template>
  <div class="cn-body">
    <el-page-header @back="$router.back()" content="收货单详情" />
    <el-card class="mb-4" style="margin-top:12px;">
      <div>GRN 编号：{{ grn.grnNo }}</div>
      <div>供应商：{{ grn.vendorName || '-' }}</div>
      <div v-if="grn.vendorContact">联系人：{{ grn.vendorContact }}</div>
      <div v-if="grn.vendorPhone">电话：{{ grn.vendorPhone }}</div>
      <div>收货时间：{{ grn.receivedTime ? formatDate(grn.receivedTime) : '-' }}</div>
      <div>入库总数量：<b class="number-font">{{ sums.totalQty }}</b></div>
      <div>总成本：<b class="number-font">{{ formatCNY(grn.totalCost) }}</b></div>
      <div style="margin-top:8px;">
        <el-button size="small" @click="$router.push({ name: 'ap', query: { grnId: String(id) } })">查看关联应付</el-button>
      </div>
    </el-card>

    <el-card class="mb-4">
      <template #header>明细（台账记录）</template>
      <el-table :data="items" v-loading="loading">
      <el-table-column prop="eventTime" label="时间" width="180">
        <template #default="{ row }">{{ formatDate(row.eventTime) }}</template>
      </el-table-column>
      <el-table-column prop="bookId" label="图书ID" width="120" />
      <el-table-column prop="qtyChange" label="数量变化" width="120" />
      <el-table-column prop="cost" label="单价" width="120" />
      <el-table-column label="金额" width="140" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatCNY(Math.abs(Number(row.qtyChange)*Number(row.cost))) }}</span></template>
      </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>按图书汇总</template>
      <el-table :data="byBook">
        <el-table-column prop="bookId" label="图书ID" width="120" />
        <el-table-column prop="qty" label="数量（入库）" width="140" />
        <el-table-column prop="amount" label="成本合计" width="160" align="right">
          <template #default="{ row }"><span class="number-font">{{ formatCNY(row.amount) }}</span></template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '@/api/http'
import { getGrnDetail } from '@/services/purchase'
import { formatCNY, formatDate } from '@/utils/format'

const route = useRoute()
const id = route.params.id
const loading = ref(false)
const items = ref<any[]>([])
const grn = ref<any>({ grnNo: id, receivedTime: null, totalCost: 0, vendorName: '-' })
const sums = ref<{ totalQty: number }>({ totalQty: 0 })
const byBook = ref<Array<{ bookId: any; qty: number; amount: number }>>([])

onMounted(async () => {
  loading.value = true
  try {
    const detail = await getGrnDetail(id as string)
    if (detail) {
      Object.assign(grn.value, detail)
    }
    const data: any = await http.get('/reports/ledger', { params: { page: 0, size: 200, reason: 'GRN' } })
    const list: any[] = data?.content ?? []
    const rows = list.filter((x) => String(x.refId ?? x.refNo ?? x.id) === String(id))
    items.value = rows
    if (!grn.value.totalCost) {
      grn.value.totalCost = rows.reduce((s, r) => s + Math.abs(Number(r.qtyChange ?? 0) * Number(r.cost ?? 0)), 0)
    }
    if (!grn.value.grnNo) grn.value.grnNo = rows[0]?.refNo ?? String(id)
    if (!grn.value.vendorName) grn.value.vendorName = rows[0]?.vendorName ?? rows[0]?.vendor?.name ?? rows[0]?.supplierName ?? rows[0]?.partnerName ?? '-'
    if (!grn.value.receivedTime) {
      grn.value.receivedTime = rows.reduce((t, r) => {
        const ts = new Date(r.eventTime).getTime();
        return t === null || ts < t ? ts : t
      }, null as any)
    }

    const totalQty = rows.reduce((s, r) => s + (Number(r.qtyChange ?? 0) > 0 ? Number(r.qtyChange) : 0), 0)
    sums.value.totalQty = totalQty

    const map: Record<string, { bookId: any; qty: number; amount: number }> = {}
    for (const r of rows) {
      const bid = String(r.bookId)
      const m = (map[bid] ||= { bookId: r.bookId, qty: 0, amount: 0 })
      const qty = Number(r.qtyChange ?? 0)
      const val = Math.abs(qty * Number(r.cost ?? 0))
      if (qty > 0) m.qty += qty
      m.amount += val
    }
    byBook.value = Object.values(map)
  } finally { loading.value = false }
})
</script>
