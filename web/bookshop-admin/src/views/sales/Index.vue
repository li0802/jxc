<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">销售订单</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="订单号">
        <el-input v-model="q.soNo" placeholder="SO 编号" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="q.status" placeholder="全部" clearable style="width:140px">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已确认" value="CONFIRMED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" v-perm="'ROLE_ADMIN'" @click="openCreate">新建订单</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="soNo" label="订单号" width="160" />
      <el-table-column prop="customerName" label="客户" min-width="160" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="180">
        <template #default="{ row }">{{ formatDate(row.createdTime) }}</template>
      </el-table-column>
      <el-table-column prop="totalAmount" label="金额" width="140" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatCNY(row.totalAmount) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button text size="small" @click="goDetail(row)">详情</el-button>
          <el-button text size="small" v-perm="'ROLE_ADMIN'" :disabled="row.status === 'CONFIRMED'" @click="onConfirm(row)">确认</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="flex items-center" style="justify-content:flex-end;margin-top:12px;">
      <el-pagination
        background
        layout="prev, pager, next, jumper"
        :total="total"
        :page-size="page.size"
        :current-page="page.number + 1"
        @current-change="onPage"
      />
    </div>

    <el-dialog v-model="dlg" title="新建销售订单" width="720px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="客户">
          <el-select
            v-model="form.customerId"
            filterable
            remote
            clearable
            :remote-method="searchCustomers"
            :loading="loadingCus"
            placeholder="搜索客户"
            style="width:260px;"
          >
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库ID">
          <el-input v-model.number="form.locationId" placeholder="输入仓库ID" />
        </el-form-item>
        <el-form-item label="明细">
          <div>
            <div v-for="(it,idx) in form.items" :key="idx" class="flex" style="gap:8px;margin-bottom:8px;">
              <BookSelect v-model="it.bookId" @selected="(b:any) => onBookSelected(idx,b)" />
              <el-input v-model.number="it.qty" placeholder="qty" style="width:100px" />
              <el-input v-model.number="it.unitPrice" placeholder="unitPrice" style="width:140px" />
              <el-input v-model.number="it.discount" placeholder="discount" style="width:120px" />
              <el-input v-model.number="it.taxRate" placeholder="taxRate" style="width:120px" />
              <el-button text type="danger" @click="removeItem(idx)">删除</el-button>
            </div>
            <el-button text type="primary" @click="addItem">+ 添加一行</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dlg=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSalesOrders, createSalesOrder, confirmSalesOrder } from '@/services/sales'
import { formatCNY, formatDate } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'
import BookSelect from '@/components/BookSelect.vue'
import { getCustomers } from '@/services/customers'

const q = reactive({ soNo: '', status: '', page: 0, size: 10 })
const page = reactive({ number: 0, size: 10 })
const total = ref(0)
const loading = ref(false)
const rows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    const data = await getSalesOrders({ page: page.number, size: page.size, soNo: q.soNo, status: q.status })
    rows.value = data.content || []
    total.value = data.totalElements || 0
  } finally {
    loading.value = false
  }
}
const reset = () => { q.soNo = ''; q.status = ''; page.number = 0; load() }
const onPage = (p: number) => { page.number = p - 1; load() }
onMounted(load)

const dlg = ref(false)
const saving = ref(false)
const form = reactive<{ customerId: number | null; locationId: number | null; items: any[] }>({ customerId: null, locationId: null, items: [] })
const customerOptions = ref<any[]>([])
const loadingCus = ref(false)
const searchCustomers = async (kw: string) => {
  loadingCus.value = true
  try {
    const list = await getCustomers({ name: kw, size: 20 })
    customerOptions.value = list || []
  } finally {
    loadingCus.value = false
  }
}
const openCreate = () => {
  dlg.value = true
  form.customerId = null
  form.locationId = null
  form.items = [{ bookId: null, qty: 1, unitPrice: 0, discount: 0, taxRate: 0.13 }]
  if (!customerOptions.value.length) searchCustomers('')
}
const addItem = () => { form.items.push({ bookId: null, qty: 1, unitPrice: 0, discount: 0, taxRate: 0.13 }) }
const removeItem = (idx: number) => { form.items.splice(idx, 1) }
const onBookSelected = (idx: number, b: any) => {
  const it = form.items[idx]
  if (!it) return
  if (b?.listPrice != null) it.unitPrice = Number(b.listPrice)
  if (b?.taxRate != null) it.taxRate = Number(b.taxRate)
}
const save = async () => {
  saving.value = true
  try {
    if (!form.customerId) {
      ElMessage.error('请选择客户')
      return
    }
    if (!form.locationId) {
      ElMessage.error('请输入仓库ID')
      return
    }
    const payload = {
      customerId: Number(form.customerId),
      locationId: Number(form.locationId),
      items: form.items.map((x) => ({ bookId: Number(x.bookId), qty: Number(x.qty), unitPrice: Number(x.unitPrice), discount: Number(x.discount ?? 0), taxRate: Number(x.taxRate ?? 0) })),
    }
    await createSalesOrder(payload)
    ElMessage.success('创建成功')
    dlg.value = false
    load()
  } finally { saving.value = false }
}

const onConfirm = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确认订单 ${row.soNo || row.id} ？`, '确认', { type: 'warning' })
    await confirmSalesOrder(row.id)
    ElMessage.success('确认成功')
    load()
  } catch (e) {
    // 取消或失败
  }
}

const router = useRouter()
const goDetail = (row: any) => { router.push({ name: 'sales-detail', params: { id: row.id } }) }

const statusText = (status: string) => {
  if (!status) return '草稿'
  if (status === 'CONFIRMED') return '已确认'
  if (status === 'VOID') return '作废'
  return '草稿'
}
</script>
