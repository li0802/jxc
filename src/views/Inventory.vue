<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">库存管理</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;gap:8px;align-items:center;">
      <el-input v-model="kw" placeholder="书名 / ISBN / SKU" style="max-width:260px;" />
    </div>

    <div class="card" style="padding:0;">
    <el-table :data="filtered" stripe>
      <el-table-column prop="isbn" label="ISBN13" width="160" />
      <el-table-column prop="sku" label="SKU" width="140" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="低库存预警" width="120">
        <template #default="{ row }">
          <el-tag :type="row.stock < row.lowStockThreshold ? 'danger' : 'success'">
            {{ row.stock < row.lowStockThreshold ? '低库存' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="openAdjust(row, 'in')">入库</el-button>
          <el-button size="small" @click="openAdjust(row, 'out')">出库</el-button>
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
          :page-sizes="[10,20,50,100]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </div>

    <el-dialog v-model="showAdjust" :title="adjustType==='in' ? '入库' : '出库'">
      <div>图书：{{ current?.title }}（SKU：{{ current?.sku }}）</div>
      <div style="margin-top:8px;display:flex;align-items:center;gap:8px;">
        <span>数量：</span>
        <el-input-number v-model="adjustQty" :min="1" />
      </div>
      <template #footer>
        <el-button @click="showAdjust=false">取消</el-button>
        <el-button type="primary" @click="confirmAdjust">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

const list = ref([])
const total = ref(0)
const pager = reactive({ page: 0, size: 20 })
const kw = ref('')
const showAdjust = ref(false)
const adjustQty = ref(1)
const adjustType = ref('in') // in/out
const current = ref(null)

const load = async () => {
  const { data } = await axios.get('/books', {
    params:{ page: pager.page, size: pager.size }
  })
  list.value = data.content || data
  total.value = data.totalElements || list.value.length
}
onMounted(load)

const filtered = computed(() => {
  const q = kw.value.toLowerCase()
  return list.value.filter(b => (b.title+b.isbn+b.sku).toLowerCase().includes(q))
})

const onPageChange = (p) => {
  pager.page = p - 1
  load()
}

const onSizeChange = (s) => {
  pager.size = s
  pager.page = 0
  load()
}

const openAdjust = (row, type) => {
  current.value = JSON.parse(JSON.stringify(row))
  adjustType.value = type
  adjustQty.value = 1
  showAdjust.value = true
}

const confirmAdjust = async () => {
  if (!current.value) return
  const delta = adjustType.value === 'in' ? adjustQty.value : -adjustQty.value
  const next = { ...current.value, stock: Math.max(0, (current.value.stock || 0) + delta) }
  try{
    await axios.put(`/books/${current.value.sku}`, next)
    ElMessage.success('库存已更新')
    showAdjust.value = false
    await load()
  }catch(e){
    ElMessage.error('更新库存失败')
  }
}
</script>
