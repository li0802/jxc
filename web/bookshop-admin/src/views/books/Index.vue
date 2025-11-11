<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">图书主数据</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="书名">
        <el-input v-model="q.title" placeholder="书名" clearable />
      </el-form-item>
      <el-form-item label="作者">
        <el-input v-model="q.author" placeholder="作者" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" v-perm="'ROLE_ADMIN'" @click="openCreate">新增图书</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="isbn13" label="ISBN13" width="160" />
      <el-table-column prop="internalSku" label="内部SKU" width="140" />
      <el-table-column prop="title" label="书名" min-width="220" />
      <el-table-column prop="author" label="作者" width="160" />
      <el-table-column prop="publisher" label="出版社" width="160" />
      <el-table-column prop="listPrice" label="定价" width="120" align="right" />
      <el-table-column prop="enabled" label="启用" width="100">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button text size="small" v-perm="'ROLE_ADMIN'" @click="openEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dlg" :title="isEdit ? '编辑图书' : '新增图书'" width="640px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="ISBN13"><el-input v-model="form.isbn13" /></el-form-item>
        <el-form-item label="内部SKU"><el-input v-model="form.internalSku" /></el-form-item>
        <el-form-item label="书名"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="定价"><el-input v-model.number="form.listPrice" type="number" /></el-form-item>
        <el-form-item label="税率"><el-input v-model.number="form.taxRate" type="number" /></el-form-item>
        <el-form-item label="分类ID"><el-input v-model.number="form.categoryId" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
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
import { getBooks, createBook, updateBook } from '@/services/books'
import { ElMessage } from 'element-plus'

const q = reactive({ title: '', author: '' })
const page = reactive({ number: 0, size: 10 })
const total = ref(0)
const rows = ref<any[]>([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const data = await getBooks({ page: page.number, size: page.size, title: q.title, author: q.author })
    rows.value = data.content || []
    total.value = data.totalElements || 0
  } finally { loading.value = false }
}
const reset = () => { q.title=''; q.author=''; page.number=0; load() }
const onPage = (p: number) => { page.number = p - 1; load() }
onMounted(load)

const dlg = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const currentId = ref<any>(null)
const form = reactive<any>({
  isbn13: '', internalSku: '', title: '', author: '', publisher: '', listPrice: 0, taxRate: 0.13, enabled: true, categoryId: null,
})
const formRef = ref()
const rules = {
  isbn13: [
    { required: true, message: '请输入 ISBN13', trigger: 'blur' },
    { validator: (_: any, v: string, cb: Function) => (/^\d{13}$/.test(v) ? cb() : cb(new Error('ISBN13 必须为13位数字'))), trigger: 'blur' },
  ],
  internalSku: [{ required: true, message: '请输入内部SKU', trigger: 'blur' }],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  listPrice: [{ validator: (_: any, v: number, cb: Function) => (v == null || v >= 0 ? cb() : cb(new Error('定价需为非负数'))), trigger: 'blur' }],
  taxRate: [{ validator: (_: any, v: number, cb: Function) => (v == null || (v >= 0 && v <= 1) ? cb() : cb(new Error('税率需在 0~1 之间'))), trigger: 'blur' }],
}
const openCreate = () => { isEdit.value = false; currentId.value = null; Object.assign(form, { isbn13:'',internalSku:'',title:'',author:'',publisher:'',listPrice:0,taxRate:0.13,enabled:true,categoryId:null }); dlg.value = true }
const openEdit = (row: any) => { isEdit.value = true; currentId.value = row.id; Object.assign(form, { isbn13:row.isbn13, internalSku:row.internalSku, title:row.title, author:row.author, publisher:row.publisher, listPrice:row.listPrice, taxRate:row.taxRate, enabled:row.enabled, categoryId:row.categoryId }); dlg.value = true }
const save = async () => {
  saving.value = true
  try {
    await (formRef.value as any).validate()
    if (isEdit.value) await updateBook(currentId.value, { ...form })
    else await createBook({ ...form })
    ElMessage.success('保存成功')
    dlg.value = false
    load()
  } finally { saving.value = false }
}
 </script>
