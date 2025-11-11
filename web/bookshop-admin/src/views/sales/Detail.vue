<template>
  <div class="cn-body">
    <el-page-header @back="$router.back()" content="销售订单详情" />
    <el-card class="mb-4" style="margin-top:12px;">
      <div>订单号：{{ so.soNo }}</div>
      <div>客户：{{ so.customerName || '-' }}</div>
      <div>创建时间：{{ so.createdTime ? formatDate(so.createdTime) : '-' }}</div>
      <div>状态：已确认</div>
      <div>出库总数量：<b class="number-font">{{ sums.totalQty }}</b></div>
      <div>出库成本合计：<b class="number-font">{{ formatCNY(sums.totalCost) }}</b></div>
      <div style="margin-top:8px;">
        <el-button size="small" @click="$router.push({ name: 'ar', query: { soId: String(id) } })">查看关联应收</el-button>
        <el-button size="small" type="primary" v-perm="'ROLE_ADMIN'" :loading="invLoading" @click="genInvoice">生成发票</el-button>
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
      <el-table-column prop="cost" label="成本" width="120" />
      <el-table-column label="金额" width="140" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatCNY(Math.abs(Number(row.qtyChange)*Number(row.cost))) }}</span></template>
      </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>按图书汇总</template>
      <el-table :data="byBook">
        <el-table-column prop="bookId" label="图书ID" width="120" />
        <el-table-column prop="qty" label="数量（出库）" width="140" />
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
import { formatCNY, formatDate } from '@/utils/format'
import { ElMessage } from 'element-plus'

const route = useRoute()
const id = route.params.id
const loading = ref(false)
const items = ref<any[]>([])
const so = ref<any>({ soNo: id, createdTime: null, totalAmount: 0, customerName: '-' })
const byBook = ref<Array<{ bookId: any; qty: number; amount: number }>>([])
const sums = ref<{ totalQty: number; totalCost: number }>({ totalQty: 0, totalCost: 0 })

onMounted(async () => {
  loading.value = true
  try {
    const data: any = await http.get('/reports/ledger', { params: { page: 0, size: 200, reason: 'SO' } })
    const list: any[] = data?.content ?? []
    const rows = list.filter((x) => String(x.refId ?? x.refNo ?? x.id) === String(id))
    items.value = rows
    // 汇总
    const total = rows.reduce((s, r) => s + Math.abs(Number(r.qtyChange ?? 0) * Number(r.cost ?? 0)), 0)
    const totalQty = rows.reduce((s, r) => s + (Number(r.qtyChange ?? 0) < 0 ? Math.abs(Number(r.qtyChange)) : 0), 0)
    so.value.totalAmount = total
    so.value.soNo = rows[0]?.refNo ?? String(id)
    so.value.customerName = rows[0]?.customerName ?? '-'
    so.value.createdTime = rows.reduce((t, r) => {
      const ts = new Date(r.eventTime).getTime();
      return t === null || ts < t ? ts : t
    }, null as any)
    sums.value = { totalQty, totalCost: total }

    // 按 bookId 汇总
    const map: Record<string, { bookId: any; qty: number; amount: number }> = {}
    for (const r of rows) {
      const bid = String(r.bookId)
      const m = (map[bid] ||= { bookId: r.bookId, qty: 0, amount: 0 })
      const qty = Number(r.qtyChange ?? 0)
      const val = Math.abs(qty * Number(r.cost ?? 0))
      if (qty < 0) m.qty += Math.abs(qty)
      m.amount += val
    }
    byBook.value = Object.values(map)
  } finally { loading.value = false }
})

const invLoading = ref(false)
const genInvoice = async () => {
  invLoading.value = true
  try {
    await http.post('/invoices', { soId: so.value.soNo || id })
    ElMessage.success('已触发生成发票')
  } finally { invLoading.value = false }
}
</script>
