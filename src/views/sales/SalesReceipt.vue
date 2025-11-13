<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">销售小票预览</h2>
    <div ref="ticketRef" class="ticket card">
      <div class="title">📚 书店销售小票</div>
      <div class="meta">
        <div>订单号：{{ order.code }}</div>
        <div>状态：{{ order.status }}</div>
        <div>时间：{{ order.createdAt }}</div>
      </div>
      <el-table :data="order.items || []" size="small" border>
        <el-table-column prop="book.title" label="书名" />
        <el-table-column prop="qty" label="数量" width="80" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">
            ￥{{ Number(row.price||0).toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
      <div class="footer">
        合计：￥{{ Number(order.amount || 0).toFixed(2) }}
      </div>
      <div class="thanks">谢谢惠顾，欢迎下次光临！</div>
    </div>

    <div style="display:flex;gap:8px;margin-top:12px;">
      <el-button @click="goBack">返回</el-button>
      <el-button type="primary" @click="download">导出 PDF 小票</el-button>
      <el-button @click="printPage">直接打印</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from '@/utils/request'
import { jsPDF } from 'jspdf'
import html2canvas from 'html2canvas'

const route = useRoute()
const router = useRouter()
const ticketRef = ref(null)
const order = ref({})

onMounted(async () => {
  const code = route.params.code
  const { data } = await axios.get(`/sales/orders/${code}`)
  order.value = data
})

const download = async () => {
  const el = ticketRef.value
  const canvas = await html2canvas(el, { scale: 2 })
  const imgData = canvas.toDataURL('image/png')
  const pdf = new jsPDF('p', 'mm', 'A4')
  const pageWidth = pdf.internal.pageSize.getWidth()
  const pageHeight = (canvas.height * pageWidth) / canvas.width
  pdf.addImage(imgData, 'PNG', 0, 10, pageWidth, pageHeight)
  pdf.save(`receipt-${order.value.code}.pdf`)
}

const printPage = () => {
  window.print()
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.ticket{
  width:280px;
  padding:12px;
  font-size:12px;
}
.title{
  text-align:center;
  font-weight:800;
  margin-bottom:8px;
}
.meta{
  margin-bottom:8px;
}
.footer{
  margin-top:8px;
  text-align:right;
  font-weight:600;
}
.thanks{
  margin-top:4px;
  text-align:center;
  color:var(--text-muted);
}
</style>

<style>
/* 打印优化：仅打印票据区域 */
@media print {
  body * { visibility: hidden; }
  .ticket, .ticket * { visibility: visible; }
  .ticket { position: absolute; left: 0; top: 0; }
}
</style>
