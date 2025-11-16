<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">图书主数据</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;align-items:center;gap:8px;">
      <el-button type="primary" @click="openForm()">新增</el-button>
      <el-input v-model="kw" placeholder="书名 / ISBN / SKU" style="max-width:260px;" />
    </div>
    <div class="card" style="padding:0;">
    <el-table :data="filtered" stripe>
      <el-table-column prop="isbn" label="ISBN13" width="160" />
      <el-table-column prop="sku" label="SKU" width="140" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="author" label="作者" width="140" />
      <el-table-column prop="publisher" label="出版社" width="160" />
      <el-table-column prop="price" label="定价" width="100" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="启用" width="80">
        <template #default="{ row }">
          <el-switch
            v-model="row.enabled"
            @change="onToggleEnabled(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openForm(row)">编辑</el-button>
          <el-popconfirm title="删除该图书？" @confirm="remove(row.sku)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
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

    <el-dialog v-model="showForm" title="图书">
      <el-form :model="form" label-width="100px">
        <el-form-item label="ISBN13">
          <el-input v-model="form.isbn" />
        </el-form-item>
        <el-form-item label="SKU">
          <el-input v-model="form.sku" />
        </el-form-item>
        <el-form-item label="书名">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" />
        </el-form-item>
        <el-form-item label="定价">
          <el-input-number v-model="form.price" :min="0" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" :disabled="true" />
          <div style="margin-left:8px;color:var(--text-muted);">请在“库存管理”里调整</div>
        </el-form-item>
        <el-form-item label="低库存预警">
          <el-input-number v-model="form.lowStockThreshold" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showForm=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

const list = ref([])
const total = ref(0)
const pager = reactive({ page: 0, size: 20 })
const kw = ref('')
const showForm = ref(false)
const form = reactive({
  isbn:'',
  sku:'',
  title:'',
  author:'',
  publisher:'',
  price:0,
  stock:0,
  lowStockThreshold:5,
  enabled:true
})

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
  return list.value.filter(b => (b.title + b.isbn + b.sku).toLowerCase().includes(q))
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

const openForm = (row) => {
  showForm.value = true
  if (row) {
    Object.assign(form, JSON.parse(JSON.stringify(row)))
  } else {
    Object.assign(form, {
      isbn:'',
      sku:'',
      title:'',
      author:'',
      publisher:'',
      price:0,
      stock:0,
      lowStockThreshold:5,
      enabled:true
    })
  }
}

const save = async () => {
  if (!form.sku || !form.isbn) return
  const payload = { ...form }
  if (list.value.find(b => b.sku === form.sku)) {
    await axios.put(`/books/${form.sku}`, payload)
    ElMessage.success('已保存图书信息')
  } else {
    await axios.post('/books', payload)
    ElMessage.success('已新增图书')
  }
  showForm.value = false
  await load()
}

const remove = async (sku) => {
  await axios.delete(`/books/${sku}`)
  ElMessage.success('已删除图书')
  await load()
}

const onToggleEnabled = async (row) => {
  const payload = { ...row }
  const newVal = row.enabled
  try {
    await axios.put(`/books/${row.sku}`, payload)
    ElMessage.success(`已${newVal ? '启用' : '停用'}「${row.title}」`)
  } catch (e) {
    row.enabled = !newVal
    ElMessage.error('更新启用状态失败')
  }
}
</script>
