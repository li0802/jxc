<template>
  <div class="cn-body">
    <h2 class="text-2xl mb-4">用户与角色</h2>
    <el-form :inline="true" :model="q" class="mb-4">
      <el-form-item label="用户名">
        <el-input v-model="q.username" placeholder="用户名" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="id" label="ID" width="100" />
      <el-table-column prop="username" label="用户名" min-width="160" />
      <el-table-column prop="roles" label="角色" min-width="200">
        <template #default="{ row }">
          <el-tag v-for="r in row.roles" :key="r" style="margin-right:6px">{{ r }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button text size="small" @click="openRoles(row)" v-perm="'ROLE_ADMIN'">分配角色</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dlg" title="分配角色" width="420px">
      <el-checkbox-group v-model="edit.roles">
        <el-checkbox label="ROLE_ADMIN">ROLE_ADMIN</el-checkbox>
        <el-checkbox label="ROLE_USER">ROLE_USER</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="dlg=false">取消</el-button>
        <el-button type="primary" @click="saveRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { getUsers, updateUserRoles } from '@/services/users'

const q = reactive({ username: '', page: 0, size: 10 })
const page = reactive({ number: 0, size: 10 })
const rows = ref<any[]>([])
const loading = ref(false)
const dlg = ref(false)
const edit = reactive<{ id: any, roles: string[] }>({ id: null, roles: [] })

const load = async () => {
  loading.value = true
  try {
    const data = await getUsers({ page: page.number, size: page.size, username: q.username })
    rows.value = data.content || []
  } finally { loading.value = false }
}
const reset = () => { q.username = ''; page.number = 0; load() }

const openRoles = (row: any) => { edit.id = row.id; edit.roles = [...(row.roles||[])]; dlg.value = true }
const saveRoles = async () => { await updateUserRoles(edit.id, edit.roles); dlg.value = false; load() }

onMounted(load)
</script>

