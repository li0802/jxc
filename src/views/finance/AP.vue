<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">应付 AP</h2>

    <div
      class="card"
      style="padding:12px 16px;margin-bottom:12px;display:flex;gap:8px;align-items:center;"
    >
      <el-input
        v-model="filters.keyword"
        placeholder="采购单号关键词"
        clearable
        style="width:220px;"
      />
      <el-select
        v-model="filters.status"
        placeholder="状态"
        clearable
        style="width:140px;"
      >
        <el-option label="未付款" value="未付款" />
        <el-option label="已付款" value="已付款" />
      </el-select>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
      />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
    </div>

    <div class="card" style="padding:0;">
      <el-table :data="list" stripe>
        <el-table-column prop="purchaseOrderCode" label="采购单号" />
        <el-table-column prop="createdAt" label="日期" width="180">
          <template #default="{ row }">
            {{ row.createdAt ? row.createdAt.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            ￥{{ Number(row.amount || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '未付款'"
              size="small"
              type="primary"
              @click="pay(row)"
            >
              付款
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding:10px 16px;display:flex;justify-content:flex-end;">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-size="pager.size"
          :current-page="pager.page + 1"
          :page-sizes="[10, 20, 50, 100]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from '@/utils/request'

const list = ref([])
const total = ref(0)
const pager = reactive({ page: 0, size: 20 })
const filters = reactive({ keyword: '', status: '' })
const dateRange = ref([])

const load = async () => {
  const params = {
    page: pager.page,
    size: pager.size,
    keyword: filters.keyword || undefined,
    status: filters.status || undefined,
    from: dateRange.value?.[0] || undefined,
    to: dateRange.value?.[1] || undefined,
  }
  const { data } = await axios.get('/finance/ap', { params })
  const rows = data.content || []
  rows.sort((a, b) => {
    const ta = a.paidAt || a.createdAt
    const tb = b.paidAt || b.createdAt
    const da = ta ? Date.parse(ta) : 0
    const db = tb ? Date.parse(tb) : 0
    return db - da // 最新时间在前
  })
  list.value = rows
  total.value = data.totalElements || list.value.length
}
onMounted(load)

const onSearch = () => {
  pager.page = 0
  load()
}
const onReset = () => {
  filters.keyword = ''
  filters.status = ''
  dateRange.value = []
  pager.page = 0
  load()
}
const onPageChange = (p) => {
  pager.page = p - 1
  load()
}
const onSizeChange = (s) => {
  pager.size = s
  pager.page = 0
  load()
}

const pay = async (row) => {
  await axios.post(`/finance/ap/${row.id}/pay`)
  await load()
}

const statusTagType = (s) => {
  if (s === '未付款') return 'warning'
  if (s === '已付款') return 'success'
  return ''
}
</script>
