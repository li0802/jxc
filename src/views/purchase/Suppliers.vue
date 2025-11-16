<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">供应商</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;display:flex;gap:8px;align-items:center;">
      <el-button type="primary" @click="openForm()">新增</el-button>
      <el-upload
        :show-file-list="false"
        accept=".xlsx,.xls"
        :before-upload="onImport"
      >
        <el-button>导入 Excel</el-button>
      </el-upload>
      <el-button @click="exportCsv">导出 CSV</el-button>
    </div>
    <el-table :data="list" stripe class="card">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="phone" label="电话" width="140" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="openForm(row)">编辑</el-button>
          <el-popconfirm title="删除该供应商？" @confirm="remove(row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showForm" title="供应商">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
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
import { ref, reactive, onMounted } from 'vue'
import axios from '@/utils/request'

const list = ref([])
const showForm = ref(false)
const form = reactive({
  id:null,
  name:'',
  address:'',
  phone:''
})

const load = async () => {
  const { data } = await axios.get('/suppliers', { params:{ page:0, size:200 } })
  list.value = data.content || data
}
onMounted(load)

const openForm = (row) => {
  showForm.value = true
  if (row) {
    Object.assign(form, JSON.parse(JSON.stringify(row)))
  } else {
    Object.assign(form, { id:null, name:'', address:'', phone:'' })
  }
}

const save = async () => {
  if (form.id) {
    await axios.put(`/suppliers/${form.id}`, form)
  } else {
    await axios.post('/suppliers', form)
  }
  showForm.value = false
  await load()
}

const remove = async (id) => {
  await axios.delete(`/suppliers/${id}`)
  await load()
}

const onImport = async (file) => {
  const fd = new FormData()
  fd.append('file', file)
  await axios.post('/import-export/suppliers/import', fd, {
    headers:{ 'Content-Type':'multipart/form-data' }
  })
  await load()
  return false
}

const exportCsv = async () => {
  // 和销售订单导出一样，前端生成 UTF-8 BOM CSV，避免乱码
  const rows = list.value || []
  if (!rows.length) return
  const header = ['ID', '名称', '地址', '电话']
  const lines = [header.join(',')]
  rows.forEach((r) => {
    const line = [
      r.id,
      r.name,
      r.address,
      r.phone
    ].map((v) => `"${String(v ?? '').replace(/"/g, '""')}"`)
      .join(',')
    lines.push(line)
  })
  const csvContent = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `suppliers-${new Date().toISOString().slice(0, 10)}.csv`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  window.URL.revokeObjectURL(url)
}
</script>
