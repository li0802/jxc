<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">盘点明细</h2>

    <div class="card" style="padding:12px;margin-bottom:10px;">
      <div style="display:flex;flex-wrap:wrap;gap:12px 32px;">
        <div>盘点单号：{{ data.code }}</div>
        <div>状态：{{ statusText(data.status) }}</div>
        <div>创建时间：{{ data.createdAt }}</div>
        <div v-if="data.createdBy">创建人：{{ data.createdBy }}</div>
      </div>
      <div v-if="data.note" style="margin-top:8px;">备注：{{ data.note }}</div>
    </div>

    <div
      class="card"
      style="padding:12px;margin-bottom:10px;display:flex;align-items:center;gap:8px;flex-wrap:wrap;"
    >
      <el-input
        v-model="scan"
        placeholder="条码扫描（ISBN / SKU）回车定位"
        style="max-width:260px;"
        @keyup.enter="onScan"
      />
      <el-input
        v-model="kw"
        placeholder="搜索书名 / ISBN / SKU"
        style="max-width:260px;"
      />
      <el-button @click="clearFilter">清空筛选</el-button>
    </div>

    <div class="card" style="padding:0;">
      <el-table
        ref="tableRef"
        :data="filtered"
        height="520"
        stripe
      >
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="book.isbn" label="ISBN" width="150" />
        <el-table-column prop="book.sku" label="SKU" width="120" />
        <el-table-column prop="book.title" label="书名" />
        <el-table-column prop="snapshotQty" label="系统库存" width="100" />
        <el-table-column label="实盘" width="150">
          <template #default="{ row }">
            <el-input-number
              v-model="row.countedQty"
              :min="0"
              controls-position="right"
              style="width:140px;"
              @change="(val) => onQtyChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="差异" width="100">
          <template #default="{ row }">
            <span :style="diffStyle(rowDiff(row))">
              {{ rowDiff(row) }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div
      class="card"
      style="margin-top:10px;padding:12px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;row-gap:8px;"
    >
      <div>
        总品种：{{ stats.totalItems }}；
        总差异数量：
        <span :style="diffStyle(stats.totalDiffQty)">
          {{ stats.totalDiffQty }}
        </span>
        ；差异金额估算：
        ￥{{ stats.totalDiffAmount.toFixed(2) }}
      </div>
      <div>
        <el-button @click="load">刷新</el-button>
        <el-button
          type="primary"
          :disabled="data.status === 'FINISHED'"
          @click="confirm"
        >
          提交盘点结果
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from '@/utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const code = route.params.code

const data = reactive({})
const items = ref([])
const kw = ref('')
const scan = ref('')
const tableRef = ref(null)

const statusText = (s) => {
  if (s === 'FINISHED') return '已完成'
  if (s === 'COUNTING') return '盘点中'
  if (s === 'PENDING_CONFIRM') return '待确认'
  if (s === 'DRAFT') return '草稿'
  return s || ''
}

const load = async () => {
  if (!code) return
  const { data: res } = await axios.get(`/stock-counts/${code}`)
  Object.assign(data, res || {})
  items.value = (res?.items || []).map((it) => ({
    ...it,
    countedQty:
      typeof it.countedQty === 'number' ? it.countedQty : it.snapshotQty || 0,
  }))
}

onMounted(load)

const rowDiff = (row) => {
  const c = Number(row.countedQty || 0)
  const s = Number(row.snapshotQty || 0)
  return c - s
}

const diffStyle = (v) => {
  if (v > 0) return { color: '#16a34a' }
  if (v < 0) return { color: '#dc2626' }
  return { color: '#374151' }
}

const filtered = computed(() => {
  const q = kw.value.toLowerCase()
  return (items.value || []).filter((it) => {
    const b = it.book || {}
    const text = `${b.title || ''}${b.isbn || ''}${b.sku || ''}`.toLowerCase()
    return !q || text.includes(q)
  })
})

const stats = computed(() => {
  let totalItems = items.value.length
  let totalDiffQty = 0
  let totalDiffAmount = 0
  ;(items.value || []).forEach((it) => {
    const diff = rowDiff(it)
    const price = Number(it.snapshotPrice || 0)
    totalDiffQty += diff
    totalDiffAmount += diff * price
  })
  return {
    totalItems,
    totalDiffQty,
    totalDiffAmount: Number(totalDiffAmount || 0),
  }
})

const clearFilter = () => {
  kw.value = ''
  scan.value = ''
}

const onScan = () => {
  const v = scan.value.trim()
  if (!v) return
  const idx = items.value.findIndex(
    (it) => it.book?.isbn === v || it.book?.sku === v
  )
  if (idx >= 0 && tableRef.value) {
    tableRef.value.setCurrentRow(items.value[idx])
  }
}

const onQtyChange = async (row, val) => {
  const qty = Number((val ?? row.countedQty) || 0)
  row.countedQty = qty
  try {
    await axios.put(`/stock-counts/items/${row.id}`, { countedQty: qty })
  } catch (e) {
    ElMessage.error('保存实盘数量失败')
  }
}

const confirm = async () => {
  try {
    const { data: res } = await axios.post(`/stock-counts/${code}/confirm`)
    ElMessage.success('盘点已确认，库存已更新')
    Object.assign(data, res || {})
    await load()
  } catch (e) {
    ElMessage.error('确认盘点失败')
  }
}
</script>
