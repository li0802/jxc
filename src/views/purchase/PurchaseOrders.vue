<template>
  <div>
    <!-- 标题 -->
    <div class="card" style="padding:16px 20px;margin-bottom:16px;">
      <h2 style="margin:0;font-size:20px;font-weight:700;">采购订单</h2>
    </div>

    <!-- 工具条：新增 + 导入 + 导出 + 搜索 -->
    <div
      class="card"
      style="padding:12px 16px;margin-bottom:12px;display:flex;gap:8px;align-items:center;"
    >
      <el-button
        type="primary"
        @click="openForm()"
        v-perm="'purchase.order.create'"
      >
        新增订单
      </el-button>

      <el-upload
        :show-file-list="false"
        accept=".csv"
        :before-upload="onImportCsv"
        v-perm="'purchase.order.create'"
      >
        <el-button>导入采购订单 CSV</el-button>
      </el-upload>

      <el-button @click="exportCsv" v-perm="'purchase.order.read'">
        导出 CSV
      </el-button>

      <el-input
        v-model="kw"
        placeholder="按编号 / 供应商搜索"
        style="max-width:260px;margin-left:auto;"
        clearable
        @clear="onSearch"
        @keyup.enter.native="onSearch"
      >
        <template #suffix>
          <el-icon @click="onSearch" style="cursor:pointer;">
            <Search />
          </el-icon>
        </template>
      </el-input>
    </div>

    <!-- 列表 -->
    <div class="card" style="padding:0;">
      <el-table
        :data="list"
        v-loading="loading"
        stripe
        style="width: 100%;"
      >
        <el-table-column prop="code" label="编号" width="180" />
        <el-table-column prop="supplierName" label="供应商" min-width="180">
          <template #default="{ row }">
            {{ row.supplier?.name || row.supplierName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="receiveDate" label="收货日期" width="140" />
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="{ row }">
            ￥{{ Number(row.totalAmount || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag
              v-if="row.status === '已完成'"
              type="success"
              size="small"
            >已完成</el-tag>
            <el-tag
              v-else-if="row.status === '未付款'"
              type="warning"
              size="small"
            >未付款</el-tag>
            <el-tag v-else size="small">{{ row.status || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              size="small"
              @click="openForm(row)"
              v-perm="'purchase.order.update'"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status==='未付款'"
              link
              type="success"
              size="small"
              @click="pay(row)"
              v-perm="'purchase.order.update'"
            >
              付款
            </el-button>
            <el-button
              link
              size="small"
              @click="view(row)"
              v-perm="'purchase.order.read'"
            >
              详情
            </el-button>
            <el-button
              link
              type="danger"
              size="small"
              @click="remove(row)"
              v-perm="'purchase.order.delete'"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div
        style="padding:10px 16px;display:flex;justify-content:flex-end;align-items:center;"
      >
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-size="pager.size"
          :current-page="pager.page + 1"
          :page-sizes="[10,20,50,100]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </div>

    <!-- 新增 / 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑采购订单' : '新增采购订单'"
      width="900px"
      append-to-body
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="96px"
        v-loading="saving"
      >
        <el-form-item label="订单编号" prop="code">
          <el-input
            v-model="form.code"
            placeholder="不填则自动生成"
            :disabled="!!form.id"
          />
        </el-form-item>

        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商">
            <el-option
              v-for="s in suppliers"
              :key="s.id"
              :label="s.name"
              :value="s.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="收货日期" prop="receiveDate">
          <el-date-picker
            v-model="form.receiveDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
          />
        </el-form-item>

        <!-- 明细行 -->
        <el-form-item label="明细" required>
          <div style="width:100%;">
            <el-table :data="form.items" size="small" stripe>
              <el-table-column label="书名">
                <template #default="{ row }">
                  <template v-if="catalog.length > 0">
                    <el-select v-model="row.supplierBookId" placeholder="选择商品" filterable style="width:100%" @change="onItemChange(row)">
                      <el-option
                        v-for="c in catalog"
                        :key="c.id"
                        :label="c.book?.title + (c.vendorSku ? '（' + c.vendorSku + '）' : '')"
                        :value="c.id"
                      />
                    </el-select>
                  </template>
                  <template v-else>
                    <el-select v-model="row.bookSku" placeholder="搜索商品" filterable remote reserve-keyword :remote-method="searchBooks" :loading="bookLoading" style="width:100%" @change="onBookSkuChange(row)">
                      <el-option
                        v-for="b in bookOptions"
                        :key="b.id"
                        :label="b.title + (b.sku ? '（' + b.sku + '）' : '')"
                        :value="b.sku"
                      />
                    </el-select>
                  </template>
                </template>
              </el-table-column>
              <el-table-column label="数量" width="130">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.qty"
                    :min="1"
                    controls-position="right"
                    style="width:130px;"
                    @change="recalcTotal"
                  />
                </template>
              </el-table-column>
              <el-table-column label="单价" width="150">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.price"
                    :min="0"
                    :precision="2"
                    :step="1"
                    controls-position="right"
                    style="width:150px;"
                    @change="recalcTotal"
                  />
                </template>
              </el-table-column>
              <el-table-column label="金额" width="140">
                <template #default="{ row }">￥{{ (Number(row.qty||0)*Number(row.price||0)).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="90">
                <template #default="{ $index }">
                  <el-button link type="danger" @click="removeItem($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div style="margin-top:8px;display:flex;justify-content:space-between;align-items:center;">
              <el-button link type="primary" @click="addItem">+ 添加一行</el-button>
              <div>合计：<b>￥{{ Number(form.totalAmount||0).toFixed(2) }}</b></div>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="总金额" prop="totalAmount">
          <el-input-number
            v-model="form.totalAmount"
            :min="0"
            :precision="2"
            :step="1"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="未付款" value="未付款" />
            <el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="760px" append-to-body>
      <div v-if="detail">
        <div style="margin-bottom:8px;line-height:26px;">
          <div>编号：{{ detail.code }}</div>
          <div>供应商：{{ detail.supplier?.name || '-' }}</div>
          <div>收货日期：{{ detail.receiveDate }}</div>
          <div>状态：{{ detail.status }}</div>
        </div>
        <el-table :data="detail.items || []" size="small" stripe>
          <el-table-column label="书名" min-width="220">
            <template #default="{ row }">{{ row.book?.title || '-' }}</template>
          </el-table-column>
          <el-table-column prop="qty" label="数量" width="100" />
          <el-table-column label="单价" width="120">
            <template #default="{ row }">￥{{ Number(row.price||0).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="金额" width="140">
            <template #default="{ row }">￥{{ (Number(row.price||0) * Number(row.qty||0)).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
        <div style="text-align:right;margin-top:8px;">合计：￥{{ Number(detail.totalAmount||0).toFixed(2) }}</div>
      </div>
      <template #footer>
        <el-button @click="detailVisible=false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import axios from '@/utils/request'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const kw = ref('')

const pager = reactive({
  page: 0,
  size: 20
})

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  code: '',
  supplierId: null,
  receiveDate: '',
  totalAmount: 0,
  status: '未付款',
  items: []
})
const suppliers = ref([])
const catalog = ref([])
const bookOptions = ref([])
const bookLoading = ref(false)
const saving = ref(false)
const detailVisible = ref(false)
const detail = ref(null)

const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  receiveDate: [{ required: true, message: '请选择收货日期', trigger: 'change' }],
  totalAmount: [{ required: true, message: '请输入总金额', trigger: 'blur' }]
}

// 加载列表
const load = async () => {
  loading.value = true
  try {
    const { data } = await axios.get('/purchase/orders', {
      params: {
        page: pager.page,
        size: pager.size,
        keyword: kw.value || ''
      }
    })
    // 支持 Page 或普通数组
    if (Array.isArray(data)) {
      list.value = data
      total.value = data.length
    } else {
      list.value = data.content || []
      total.value = data.totalElements || list.value.length
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('加载采购订单失败')
  } finally {
    loading.value = false
  }
}

// 加载供应商下拉
const loadSuppliers = async () => {
  try {
    const { data } = await axios.get('/suppliers/all')
    suppliers.value = data
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  load()
  loadSuppliers()
})

const onSearch = () => {
  pager.page = 0
  load()
}

const view = async (row) => {
  try{
    const { data } = await axios.get(`/purchase/orders/${row.code}`)
    detail.value = data
    detailVisible.value = true
  }catch(e){
    console.error(e)
    ElMessage.error('加载详情失败')
  }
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

// 打开新增/编辑
const openForm = (row) => {
  if (row) {
    form.id = row.id
    form.code = row.code
    form.supplierId = row.supplier?.id || row.supplierId
    form.receiveDate = row.receiveDate
    form.totalAmount = row.totalAmount
    form.status = row.status || '未付款'
    form.items = (row.items || []).map(it => ({
      supplierBookId: it.supplierBook?.id || null,
      qty: it.qty || 1,
      price: it.price || 0
    }))
  } else {
    form.id = null
    form.code = ''
    form.supplierId = null
    form.receiveDate = ''
    form.totalAmount = 0
    form.status = '未付款'
    form.items = []
  }
  dialogVisible.value = true
  if (form.supplierId) fetchCatalog(form.supplierId)
}

// 保存
const save = () => {
  formRef.value.validate(async (ok) => {
    if (!ok) return
    saving.value = true
    try {
      const payload = {
        code: form.code || undefined,
        supplierId: form.supplierId,
        receiveDate: form.receiveDate,
        totalAmount: form.totalAmount,
        status: form.status,
        items: (form.items||[]).map(r => ({ supplierBookId: r.supplierBookId, sku: r.bookSku, qty: r.qty, price: r.price }))
      }
      if (form.id) {
        await axios.put(`/purchase/orders/${form.code}`, payload)
      } else {
        await axios.post('/purchase/orders', payload)
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } catch (e) {
      console.error(e)
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

// 删除
const remove = (row) => {
  ElMessageBox.confirm(`确定删除采购订单 ${row.code} 吗？`, '提示', {
    type: 'warning'
  })
    .then(async () => {
      await axios.delete(`/purchase/orders/${row.code}`)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

// 导入 CSV
const onImportCsv = async (file) => {
  const fd = new FormData()
  fd.append('file', file)
  try {
    await axios.post('/import-export/purchase-orders/import-csv', fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    ElMessage.success('导入成功')
    load()
  } catch (e) {
    console.error(e)
    ElMessage.error('导入失败')
  }
  return false // 阻止 el-upload 自动上传
}

// 导出 CSV（前端生成，UTF-8 BOM，和销售订单一致）
const exportCsv = async () => {
  try {
    const { data } = await axios.get('/purchase/orders', {
      params: { page: 0, size: 1000, keyword: kw.value || '' }
    })
    const rows = Array.isArray(data) ? data : (data.content || [])
    if (!rows.length) {
      ElMessage.warning('没有可导出的数据')
      return
    }
    const header = ['编号', '供应商', '收货日期', '状态', '总金额']
    const lines = [header.join(',')]
    rows.forEach((r) => {
      const supplierName = r.supplier?.name || r.supplierName || ''
      const line = [
        r.code,
        supplierName,
        r.receiveDate,
        r.status,
        Number(r.totalAmount || 0).toFixed(2)
      ]
        .map((v) => `"${String(v ?? '').replace(/"/g, '""')}"`)
        .join(',')
      lines.push(line)
    })
    const csvContent = '\uFEFF' + lines.join('\n')
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `purchase-orders-${new Date().toISOString().slice(0, 10)}.csv`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

// 付款
const pay = async (row) => {
  try {
    await axios.post(`/purchase/orders/${row.code}/pay`)
    ElMessage.success('已付款')
    load()
  } catch (e) {
    console.error(e)
    ElMessage.error('付款失败')
  }
}

// 供应商目录加载与行操作
const fetchCatalog = async (supplierId) => {
  try {
    const { data } = await axios.get(`/suppliers/${supplierId}/catalog`)
    catalog.value = data || []
  } catch (e) {
    console.error(e)
    catalog.value = []
  }
}

const addItem = () => {
  form.items.push({ supplierBookId: null, bookSku: null, qty: 1, price: 0 })
}

const removeItem = (idx) => {
  form.items.splice(idx, 1)
  recalcTotal()
}

const onItemChange = (row) => {
  const found = catalog.value.find(c => c.id === row.supplierBookId)
  if (found) {
    row.price = Number(found.lastCost || 0)
    if (!row.qty) row.qty = 1
  }
  recalcTotal()
}

const searchBooks = async (query) => {
  if (!query) { bookOptions.value = []; return }
  bookLoading.value = true
  try {
    const { data } = await axios.get('/books', { params: { q: query, page: 0, size: 20 } })
    bookOptions.value = data?.content || []
  } catch (e) {
    console.error(e)
    bookOptions.value = []
  } finally {
    bookLoading.value = false
  }
}

const onBookSkuChange = (row) => {
  const found = bookOptions.value.find(b => b.sku === row.bookSku)
  if (found) {
    row.price = Number(found.price || 0)
    if (!row.qty) row.qty = 1
  }
  recalcTotal()
}

const recalcTotal = () => {
  const sum = (form.items||[]).reduce((acc, r) => acc + Number(r.qty||0) * Number(r.price||0), 0)
  form.totalAmount = Number(sum.toFixed(2))
}

// 当选择供应商时，加载其目录并清空明细
watch(() => form.supplierId, (val) => {
  if (val) fetchCatalog(val)
  form.items = []
  form.totalAmount = 0
})
</script>
