<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">库存透视</h2>
    <el-table :data="rows" stripe class="card">
      <el-table-column prop="sku" label="SKU" width="140" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="price" label="定价" width="100" />
      <el-table-column label="库存价值" width="140">
        <template #default="{ row }">
          ￥{{ (row.stock * row.price).toFixed(2) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from '@/utils/request'

const rows = ref([])

const load = async () => {
  const { data } = await axios.get('/books', { params:{ page:0, size:200 } })
  const list = data.content || data
  rows.value = list.map(b => ({
    sku:b.sku,
    title:b.title,
    stock:b.stock,
    price:b.price
  }))
}
onMounted(load)
</script>
