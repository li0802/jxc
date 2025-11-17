<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">盘点管理</h2>

    <div
      class="card"
      style="padding:12px;margin-bottom:10px;display:flex;gap:8px;align-items:center;flex-wrap:wrap;"
    >
      <el-button type="primary" @click="showCreate = true">新建盘点单</el-button>
      <el-select v-model="status" style="width:160px;">
        <el-option label="全部状态" value="ALL" />
        <el-option label="盘点中" value="COUNTING" />
        <el-option label="已完成" value="FINISHED" />
      </el-select>
      <el-input v-model="kw" placeholder="按单号搜索" style="max-width:220px;" />
      <el-date-picker
        v-model="range"
        type="daterange"
        range-separator="-"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
      />
      <el-button @click="resetFilter">重置</el-button>
    </div>

    <div class="card" style="padding:0;">
      <el-table :data="filtered" stripe @row-dblclick="openDetail">
        <el-table-column prop="code" label="盘点单号" width="180" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column prop="createdBy" label="创建人" width="140" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'FINISHED' ? 'success' : 'warning'"
            >
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalItems" label="品种数" width="100" />
        <el-table-column label="差异数量" width="120">
          <template #default="{ row }">
            <span :style="{ color: (row.totalDiffQty || 0) === 0 ? '#374151' : (row.totalDiffQty || 0) > 0 ? '#16a34a' : '#dc2626' }">
              {{ row.totalDiffQty || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="差异金额" width="140">
          <template #default="{ row }">
            ￥{{ Number(row.totalDiffAmount || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="备注">
          <template #default="{ row }">
            {{ row.note }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click.stop="openDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="showCreate" title="新建盘点单" width="420px">
      <el-form label-width="80px">
        <el-form-item label="盘点说明">
          <el-input
            v-model="note"
            type="textarea"
            :rows="3"
            placeholder="例如：本月例行盘点，重点检查畅销书库存"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="createCount">
          开始生成盘点明细
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

const list = ref([])
const status = ref('ALL')
const kw = ref('')
const range = ref(null)
const showCreate = ref(false)
const note = ref('')
const creating = ref(false)

const load = async () => {
  const { data } = await axios.get('/stock-counts', {
    params: { status: status.value === 'ALL' ? null : status.value }
  })
  list.value = data || []
}

onMounted(load)

const statusText = (s) => {
  if (s === 'FINISHED') return '已完成'
  if (s === 'COUNTING') return '盘点中'
  if (s === 'PENDING_CONFIRM') return '待确认'
  if (s === 'DRAFT') return '草稿'
  return s || ''
}

const filtered = computed(() => {
  const q = kw.value.toLowerCase()
  const [from, to] = range.value || []

  return (list.value || [])
    .filter((row) => {
      const matchStatus =
        status.value === 'ALL' || row.status === status.value
      const matchCode = (row.code || '').toLowerCase().includes(q)
      let matchDate = true
      if (from && to && row.createdAt) {
        const d = row.createdAt.slice(0, 10)
        matchDate = d >= from && d <= to
      }
      return matchStatus && matchCode && matchDate
    })
    .sort((a, b) => {
      const ta = a.createdAt ? Date.parse(a.createdAt) : 0
      const tb = b.createdAt ? Date.parse(b.createdAt) : 0
      return tb - ta
    })
})

const resetFilter = () => {
  status.value = 'ALL'
  kw.value = ''
  range.value = null
}

const openDetail = (row) => {
  if (!row?.code) return
  router.push(`/reports/stock-counts/${row.code}`)
}

const createCount = async () => {
  if (creating.value) return
  creating.value = true
  try {
    const { data } = await axios.post('/stock-counts', { note: note.value })
    ElMessage.success('盘点单已创建')
    showCreate.value = false
    note.value = ''
    await load()
    if (data?.code) {
      router.push(`/reports/stock-counts/${data.code}`)
    }
  } catch (e) {
    // 具体错误提示由 axios 拦截器处�?  } finally {
    creating.value = false
  }
}
</script>

