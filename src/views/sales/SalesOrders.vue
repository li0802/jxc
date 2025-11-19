<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">销售订单</h2>
    <div
      class="card"
      style="padding:12px;margin-bottom:10px;display:flex;gap:8px;align-items:center;"
    >
      <el-button type="primary" @click="openForm()">新建订单（草稿）</el-button>
      <el-radio-group v-model="statusFilter" size="small">
        <el-radio-button label="全部" />
        <el-radio-button label="草稿" />
        <el-radio-button label="完成" />
        <el-radio-button label="已退款" />
      </el-radio-group>
      <el-input
        v-model="kw"
        placeholder="按订单号搜索"
        style="max-width:260px;"
      />
      <el-button type="success" plain @click="exportCsv">导出 CSV</el-button>
    </div>

    <div class="card" style="padding:0;">
      <el-table :data="filtered" stripe>
        <el-table-column prop="code" label="订单号" width="160" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            ￥{{ Number(row.amount || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="520">
          <template #default="{ row }">
            <template v-if="row.status === '已退款'">
              <el-button size="small" @click="view(row)">详情</el-button>
            </template>
            <template v-else>
              <el-button size="small" @click="openForm(row)">编辑</el-button>
              <el-button
                size="small"
                type="success"
                :disabled="row.status === '完成'"
                @click="finish(row)"
              >
                确认完成
              </el-button>
              <el-popconfirm
                v-if="row.status === '草稿'"
                title="取消该订单？"
                @confirm="cancel(row)"
              >
                <template #reference>
                  <el-button size="small" type="warning">取消订单</el-button>
                </template>
              </el-popconfirm>
              <el-button size="small" @click="view(row)">详情</el-button>
              <el-button size="small" type="primary" @click="print(row)">
                打印小票
              </el-button>
              <el-popconfirm
                v-if="row.status === '完成'"
                title="整单退款？将退回全部库存和应收。"
                @confirm="refund(row)"
              >
                <template #reference>
                  <el-button size="small" type="danger" plain>
                    申请退款
                  </el-button>
                </template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div
        style="padding:10px 16px;display:flex;justify-content:flex-end;"
      >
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

    <el-dialog v-model="showForm" title="销售订单" width="680px" append-to-body>
      <el-form :model="form" label-width="100px">
        <el-form-item label="订单号">
          <el-input v-model="form.code" disabled />
        </el-form-item>
        <el-form-item label="明细">
          <el-button @click="addLine">添加书籍</el-button>
        </el-form-item>
        <el-table :data="form.items" size="small" stripe style="margin-bottom:8px;">
          <el-table-column prop="bookSku" label="SKU" width="180">
            <template #default="{ row }">
              <el-select
                v-model="row.bookSku"
                filterable
                style="width:100%;"
                @change="onBookChange(row)"
              >
                <el-option
                  v-for="b in books"
                  :key="b.sku"
                  :label="b.title + '(' + b.sku + ')'"
                  :value="b.sku"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="qty" label="数量" width="120">
            <template #default="{ row }">
              <el-input-number
                v-model="row.qty"
                :min="1"
                controls-position="right"
                style="width:120px;"
              />
            </template>
          </el-table-column>
          <el-table-column prop="price" label="单价" width="140">
            <template #default="{ row }">
              <el-input-number
                v-model="row.price"
                :min="0"
                controls-position="right"
                style="width:140px;"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              ￥{{ (row.qty * row.price || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column width="80">
            <template #default="{ $index }">
              <el-button
                text
                type="danger"
                @click="form.items.splice($index, 1)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align:right;">合计：￥{{ formTotal }}</div>
      </el-form>
      <template #footer>
        <el-button @click="showForm = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetail" title="订单详情" append-to-body>
      <div>
        <div>订单号：{{ current?.code }}</div>
        <div>状态：{{ current?.status }}</div>
        <div>创建时间：{{ current?.createdAt }}</div>
        <el-table
          :data="current?.items || []"
          size="small"
          stripe
          style="margin-top:8px;"
        >
          <el-table-column prop="book.title" label="书名" />
          <el-table-column prop="qty" label="数量" width="80" />
          <el-table-column prop="price" label="单价" width="100" />
        </el-table>
        <div style="text-align:right;margin-top:8px;">
          合计：￥{{ Number(current?.amount || 0).toFixed(2) }}
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
        <el-button type="primary" @click="print(current)">打印小票</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

const list = ref([])
const books = ref([])
const kw = ref('')
const statusFilter = ref('全部')
const total = ref(0)
const pager = reactive({ page: 0, size: 20 })
const showForm = ref(false)
const showDetail = ref(false)
const form = reactive({
  code: '',
  status: '草稿',
  createdAt: '',
  items: [],
})
const current = ref(null)

const load = async () => {
  const { data } = await axios.get('/sales/orders', {
    params: { page: pager.page, size: pager.size },
  })
  list.value = data.content || data
  total.value = data.totalElements || list.value.length
}
onMounted(load)

const loadBooks = async () => {
  if (books.value.length > 0) return
  const b = await axios.get('/books', { params: { page: 0, size: 1000 } })
  const allBooks = b.data.content || b.data
  books.value = allBooks.filter((bk) => bk.enabled === true || bk.enabled === 1)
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

const filtered = computed(() => {
  const q = kw.value.toLowerCase()
  return [...list.value]
    .filter((o) => {
      const matchCode = (o.code || '').toLowerCase().includes(q)
      const matchStatus =
        statusFilter.value === '全部' || o.status === statusFilter.value
      return matchCode && matchStatus
    })
    .sort((a, b) => {
      const ta = a.createdAt ? Date.parse(a.createdAt) : 0
      const tb = b.createdAt ? Date.parse(b.createdAt) : 0
      return tb - ta
    })
})

const formTotal = computed(() => {
  return form.items
    .reduce((s, i) => s + (i.qty * i.price || 0), 0)
    .toFixed(2)
})

const openForm = async (row) => {
  showForm.value = true
  await loadBooks()
  if (row) {
    Object.assign(form, {
      code: row.code,
      status: row.status,
      createdAt: row.createdAt,
      items: (row.items || []).map((i) => ({
        bookSku: i.book?.sku,
        qty: i.qty,
        price: i.price,
      })),
    })
  } else {
    Object.assign(form, {
      code: 'SO' + Date.now(),
      status: '草稿',
      createdAt: new Date().toISOString(),
      items: [],
    })
  }
}

const addLine = () => {
  const first = books.value[0]
  form.items.push({
    bookSku: first?.sku,
    qty: 1,
    price: first ? Number(first.price || 0) : 0,
  })
}

const onBookChange = (row) => {
  const b = books.value.find((bk) => bk.sku === row.bookSku)
  if (b) {
    row.price = Number(b.price || 0)
  }
}

const buildItemsPayload = (items) =>
  (items || []).map((i) => ({
    book: { sku: i.book?.sku || i.bookSku },
    qty: i.qty,
    price: i.price,
  }))

const save = async () => {
  const payload = {
    code: form.code,
    status: form.status,
    createdAt: form.createdAt,
    items: buildItemsPayload(form.items),
  }
  if (list.value.find((o) => o.code === form.code)) {
    await axios.put(`/sales/orders/${form.code}`, payload)
  } else {
    await axios.post('/sales/orders', payload)
  }
  showForm.value = false
  await load()
}

const finish = async (row) => {
  const payload = {
    ...row,
    status: '完成',
    items: buildItemsPayload(row.items),
  }
  await axios.put(`/sales/orders/${row.code}`, payload)
  await load()
}

const cancel = async (row) => {
  await axios.delete(`/sales/orders/${row.code}`)
  await load()
}

const refund = async (row) => {
  if (!row?.code || row.status !== '完成') return
  try {
    await axios.post(`/sales/orders/${row.code}/refund`)
    ElMessage.success('整单退款成功，库存已回滚')
    await load()
  } catch (e) {
    // 错误提示交给 axios 拦截器
  }
}

const view = (row) => {
  current.value = row
  showDetail.value = true
}

const print = (row) => {
  if (!row?.code) return
  router.push(`/sales/receipt/${row.code}`)
}

const exportCsv = () => {
  const rows = filtered.value
  if (!rows.length) return
  const header = ['订单号', '状态', '创建时间', '金额']
  const lines = [header.join(',')]
  rows.forEach((r) => {
    const line = [
      r.code,
      r.status,
      r.createdAt,
      Number(r.amount || 0).toFixed(2),
    ]
      .map((v) => `"${String(v ?? '').replace(/"/g, '""')}"`)
      .join(',')
    lines.push(line)
  })
  const csvContent = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `sales-orders-${new Date().toISOString().slice(0, 10)}.csv`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}
</script>
