<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">用户管理</h2>
    <div class="card" style="padding:12px;margin-bottom:10px;">
      <el-button type="primary" @click="openForm()">新增员工</el-button>
    </div>
    <el-table :data="list" stripe class="card">
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="role" label="角色" width="120" />
    </el-table>

    <el-dialog v-model="showForm" title="员工用户">
      <el-form :model="form" label-width="100px">
        <el-form-item label="账号">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="初始密码">
          <el-input v-model="form.password" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option label="员工" value="staff" />
            <el-option label="管理员" value="admin" />
          </el-select>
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
  username:'',
  name:'',
  password:'123456',
  role:'staff'
})

const load = async () => {
  // 简单：后端暂未提供用户列表，这里用静态数据 + 已知账号
  list.value = [
    { username:'admin', name:'管理员', role:'admin' },
    { username:'staff', name:'员工用户', role:'staff' }
  ]
}

onMounted(load)

const openForm = (row) => {
  showForm.value = true
  if (row) {
    Object.assign(form, { ...row, password:'******' })
  } else {
    Object.assign(form, { username:'', name:'', password:'123456', role:'staff' })
  }
}

const save = async () => {
  await axios.post('/auth/register', form)
  showForm.value = false
  await load()
}
</script>
