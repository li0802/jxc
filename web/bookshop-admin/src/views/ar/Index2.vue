<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">应收账单（AR）</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="状态">
        <el-select v-model="q.status" placeholder="全部" clearable style="width:160px">
          <el-option label="未结清" value="OPEN" />
          <el-option label="部分支付" value="PARTIAL" />
          <el-option label="已结清" value="PAID" />
          <el-option label="作废" value="VOID" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="id" label="ID" width="100" />
      <el-table-column prop="soId" label="订单ID" width="120" />
      <el-table-column prop="amount" label="金额" width="140" align="right" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="dueDate" label="到期日" width="160" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text size="small" v-perm="'ROLE_ADMIN'" @click="openPay(row)" :disabled="!canPay(row)">收款</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="flex items-center" style="justify-content:flex-end;margin-top:12px;">
      <el-pagination background layout="prev, pager, next, jumper"
        :total="total" :page-size="page.size" :current-page="page.number + 1" @current-change="onPage" />
    </div>

    <el-dialog v-model="dlg" title="收款" width="420px">
      <el-form :model="payForm" label-width="100px">
        <el-form-item label="账单ID">{{ payForm.billId }}</el-form-item>
        <el-form-item label="收款金额"><el-input v-model.number="payForm.amount" type="number" /></el-form-item>
        <el-form-item label="方式">
          <el-select v-model="payForm.method" style="width:180px">
            <el-option label="现金" value="CASH" />
            <el-option label="银行卡" value="BANK" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dlg=false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="doPay">确认收款</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getArBills } from '@/services/ar2'
import http from '@/api/http'
import { ElMessage } from 'element-plus'

const route = useRoute()
const q = reactive<{ status: string; soId: any }>({ status: '', soId: route.query.soId || '' })
const page = reactive({ number: 0, size: 10 })
const total = ref(0)
const rows = ref<any[]>([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const data = await getArBills({ page: page.number, size: page.size, status: q.status || undefined, soId: q.soId || undefined })
    rows.value = data.content || []
    total.value = data.totalElements || 0
  } finally { loading.value = false }
}
const reset = () => { q.status=''; page.number=0; load() }
const onPage = (p: number) => { page.number = p - 1; load() }
onMounted(load)

// 收款对话框
const dlg = ref(false)
const paying = ref(false)
const payForm = reactive<{ billId: any; amount: number; method: string }>({ billId: null, amount: 0, method: 'CASH' })
const canPay = (row: any) => ['OPEN','PARTIAL'].includes(row.status || '')
const openPay = (row: any) => { payForm.billId = row.id; payForm.amount = row.balance ?? row.amount ?? 0; payForm.method = 'CASH'; dlg.value = true }
const doPay = async () => {
  paying.value = true
  try {
    await http.post('/ar/payments', { billId: payForm.billId, amount: Number(payForm.amount || 0), method: payForm.method || 'CASH' })
    ElMessage.success('收款成功')
    dlg.value = false
    load()
  } finally { paying.value = false }
}
// prevent TS unused diagnostics for template-used refs
if (false) console.log(dlg, openPay, canPay, reset, onPage)
</script>
