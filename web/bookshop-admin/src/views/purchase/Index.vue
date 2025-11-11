<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">采购收货（GRN）</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="编号">
        <el-input v-model="q.keyword" placeholder="GRN 编号/供应商" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="grnNo" label="GRN 编号" width="160" />
      <el-table-column prop="vendorName" label="供应商" min-width="160" />
      <el-table-column prop="receivedTime" label="收货时间" width="180">
        <template #default="{ row }">{{ formatDate(row.receivedTime) }}</template>
      </el-table-column>
      <el-table-column prop="totalCost" label="总成本" width="140" align="right">
        <template #default="{ row }"><span class="number-font">{{ formatCNY(row.totalCost) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button text size="small" @click="openDetail(row)">详情</el-button>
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
    <el-divider />
    <div class="mb-4">
      <el-button type="success" v-perm="'ROLE_ADMIN'" @click="openCreate">新增收货（GRN）</el-button>
    </div>

    <el-dialog v-model="dlg" title="新增收货（GRN）" width="720px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="PO ID">
          <el-input v-model.number="form.poId" placeholder="输入 PO ID" />
        </el-form-item>
        <el-form-item label="仓库ID">
          <el-input v-model.number="form.locationId" placeholder="输入仓库ID" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="form.supplierId" filterable remote :remote-method="searchSuppliers" :loading="loadingSup">
            <el-option v-for="s in supOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="明细">
          <div>
            <div v-for="(it,idx) in form.items" :key="idx" class="flex" style="gap:8px;margin-bottom:8px;">
              <el-input v-model.number="it.bookId" placeholder="bookId" style="width:140px" />
              <el-input v-model.number="it.qty" placeholder="qty" style="width:120px" />
              <el-input v-model.number="it.unitCost" placeholder="unitCost" style="width:160px" />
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

    <el-dialog v-model="dlgDetail" title="收货详情" width="720px">
      <div class="mb-2">GRN 编号：{{ detail.grnNo }}</div>
      <div class="mb-2">供应商：{{ detail.vendorName || '-' }}</div>
      <el-table :data="detail.items">
        <el-table-column prop="bookId" label="图书ID" width="120"/>
        <el-table-column prop="qty" label="数量" width="120"/>
        <el-table-column prop="unitCost" label="单价" width="140" align="right"/>
        <el-table-column label="金额" width="160" align="right">
          <template #default="{ row }">{{ (Number(row.qty||0)*Number(row.unitCost||0)).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { getGrnList, createGrn, getGrnDetail } from '@/services/purchase'
import { formatCNY, formatDate } from '@/utils/format'
import { ElMessage } from 'element-plus'
import { getSuppliers } from '@/services/suppliers'

const q = reactive({ keyword: '', page: 0, size: 10 })
const page = reactive({ number: 0, size: 10 })
const total = ref(0)
const loading = ref(false)
const rows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    const data = await getGrnList({ page: page.number, size: page.size, keyword: q.keyword })
    rows.value = data.content || []
    total.value = data.totalElements || 0
  } finally {
    loading.value = false
  }
}
const reset = () => { q.keyword = ''; page.number = 0; load() }
const onPage = (p: number) => { page.number = p - 1; load() }
onMounted(load)

const dlg = ref(false)
const saving = ref(false)
const form = reactive<{ poId: number | null; locationId: number | null; supplierId: number | null; items: any[] }>({ poId: null, locationId: null, supplierId: null, items: [] })
const openCreate = () => { dlg.value = true; form.poId = null; form.locationId = null; form.items = [{ bookId: null, qty: 1, unitCost: 0 }] }
const addItem = () => { form.items.push({ bookId: null, qty: 1, unitCost: 0 }) }
const removeItem = (idx: number) => { form.items.splice(idx, 1) }
const save = async () => {
  saving.value = true
  try {
    const payload = {
      poId: Number(form.poId),
      locationId: Number(form.locationId),
      supplierId: form.supplierId? Number(form.supplierId): null,
      items: form.items.map((x) => ({ bookId: Number(x.bookId), qty: Number(x.qty), unitCost: Number(x.unitCost) })),
    }
    await createGrn(payload)
    ElMessage.success('创建成功')
    dlg.value = false
    load()
  } finally { saving.value = false }
}

const dlgDetail = ref(false)
const detail = reactive<any>({ grnNo: '', vendorName: '', items: [] })
const openDetail = async (row: any) => {
  const data = await getGrnDetail(row.id)
  Object.assign(detail, data || { grnNo: row.grnNo, vendorName: row.vendorName, items: [] })
  dlgDetail.value = true
}

// 供应商远程搜索
const loadingSup = ref(false)
const supOptions = ref<any[]>([])
const searchSuppliers = async (kw: string) => {
  loadingSup.value = true
  try {
    const list = await getSuppliers({ page: 0, size: 20, name: kw })
    supOptions.value = list || []
  } finally { loadingSup.value = false }
}
</script>
