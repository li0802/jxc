<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">销售订单</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;gap:8px;align-items:center;">
      <el-button type="primary" @click="openForm()">新建订单（草稿）</el-button>
      <el-input v-model="kw" placeholder="按订单号搜索" style="max-width:260px;" />
    </div>
    <el-table :data="filtered" stripe class="card">
      <el-table-column prop="code" label="订单号" width="160" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">￥{{ Number(row.amount||0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="360">
        <template #default="{ row }">
          <el-button size="small" @click="openForm(row)">编辑</el-button>
          <el-button size="small" type="success" :disabled="row.status==='完成'" @click="finish(row)">确认完成</el-button>
          <el-button size="small" @click="view(row)">详情</el-button>
          <el-button size="small" type="primary" @click="print(row)">打印小票</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showForm" title="销售订单" width="680px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="订单号">
          <el-input v-model="form.code" disabled />
        </el-form-item>
        <el-form-item label="明细">
          <el-button @click="addLine">添加书籍</el-button>
        </el-form-item>
        <el-table :data="form.items" size="small" style="margin-bottom:8px;">
          <el-table-column prop="bookSku" label="SKU" width="140">
            <template #default="{ row }">
              <el-select v-model="row.bookSku" filterable style="width:100%;">
                <el-option v-for="b in books" :key="b.sku" :label="b.title+'('+b.sku+')'" :value="b.sku" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="qty" label="数量" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.qty" :min="1" />
            </template>
          </el-table-column>
          <el-table-column prop="price" label="单价" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.price" :min="0" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              ￥{{ (row.qty*row.price||0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column width="80">
            <template #default="{ $index }">
              <el-button text type="danger" @click="form.items.splice($index,1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align:right;">合计：￥{{ total }}</div>
      </el-form>
      <template #footer>
        <el-button @click="showForm=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetail" title="订单详情">
      <div>
        <div>订单号：{{ current?.code }}</div>
        <div>状态：{{ current?.status }}</div>
        <div>创建时间：{{ current?.createdAt }}</div>
        <el-table :data="current?.items || []" size="small" style="margin-top:8px;">
          <el-table-column prop="book.title" label="书名" />
          <el-table-column prop="qty" label="数量" width="80" />
          <el-table-column prop="price" label="单价" width="100" />
        </el-table>
        <div style="text-align:right;margin-top:8px;">合计：￥{{ Number(current?.amount||0).toFixed(2) }}</div>
      </div>
      <template #footer>
        <el-button @click="showDetail=false">关闭</el-button>
        <el-button type="primary" @click="print(current)">打印小票</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'
const router = useRouter()

const list = ref([])
const books = ref([])
const kw = ref('')
const showForm = ref(false)
const showDetail = ref(false)
const form = reactive({
  code:'',
  status:'草稿',
  createdAt:'',
  items:[]
})
const current = ref(null)

const load = async () => {
  const { data } = await axios.get('/sales/orders', { params:{ page:0, size:200 } })
  list.value = data.content || data
  const b = await axios.get('/books', { params:{ page:0, size:200 } })
  books.value = (b.data.content || b.data)
}
onMounted(load)

const filtered = computed(() => {
  const q = kw.value.toLowerCase()
  return list.value.filter(o => (o.code||'').toLowerCase().includes(q))
})

const total = computed(() => {
  return form.items.reduce((s,i)=>s+(i.qty*i.price||0),0).toFixed(2)
})

const openForm = (row) => {
  showForm.value = true
  if (row) {
    Object.assign(form, {
      code: row.code,
      status: row.status,
      createdAt: row.createdAt,
      items: (row.items||[]).map(i => ({
        bookSku:i.book?.sku,
        qty:i.qty,
        price:i.price
      }))
    })
  } else {
    Object.assign(form, {
      code: 'SO' + Date.now(),
      status:'草稿',
      createdAt: new Date().toISOString(),
      items:[]
    })
  }
}

const addLine = () => {
  form.items.push({ bookSku: books.value[0]?.sku, qty:1, price:0 })
}

const save = async () => {
  const payload = {
    code: form.code,
    status: form.status,
    createdAt: form.createdAt,
    items: form.items.map(l => ({
      book: { sku:l.bookSku },
      qty:l.qty,
      price:l.price
    }))
  }
  if (list.value.find(o => o.code === form.code)) {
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
    status:'完成',
    items: row.items.map(i => ({
      book:{ sku:i.book.sku },
      qty:i.qty,
      price:i.price
    }))
  }
  await axios.put(`/sales/orders/${row.code}`, payload)
  await load()
}

const view = (row) => {
  current.value = row
  showDetail.value = true
}

const print = (row) => {
  if (!row?.code) return
  router.push(`/sales/receipt/${row.code}`)
}
</script>
