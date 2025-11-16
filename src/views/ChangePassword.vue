<template>
  <div>
    <h2 style="margin-top:0;margin-bottom:12px;">修改密码</h2>
    <div class="card" style="padding:16px;max-width:420px;">
      <el-form :model="form" label-width="100px">
        <el-form-item label="账号">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.newPassword" type="password" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">保存</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'
import { useAuthStore } from '@/store/auth'

const auth = useAuthStore()
auth.restore()

const form = reactive({
  username: auth.user?.username || auth.username || '',
  newPassword: '',
  confirmPassword: '',
})

const submit = async () => {
  if (!form.newPassword || !form.confirmPassword) {
    ElMessage.error('请输入新密码并确认')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  try {
    await axios.post('/auth/change-password', {
      username: form.username,
      newPassword: form.newPassword,
    })
    ElMessage.success('密码已修改')
    form.newPassword = ''
    form.confirmPassword = ''
  } catch (e) {
    ElMessage.error('修改密码失败')
  }
}
</script>

