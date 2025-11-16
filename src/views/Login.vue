<template>
  <div class="login">
    <el-card class="card" shadow="hover">
      <h2 style="margin-bottom:12px;">登录</h2>
      <el-form :model="form" @keyup.enter="onSubmit">
        <el-form-item label="账号">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width:100%;" @click="onSubmit">登录</el-button>
        </el-form-item>
        <el-alert
          v-if="errorMsg"
          type="error"
          :closable="false"
          show-icon
          style="margin-bottom:8px;"
        >
          <template #title>
            {{ errorMsg }}
          </template>
        </el-alert>
        <el-alert type="info" :closable="false" show-icon>
          <template #title>
            管理员：admin / admin，员工：staff / 123456
          </template>
        </el-alert>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const auth = useAuthStore()
const form = reactive({
  username: 'admin',
  password: 'admin'
})
const errorMsg = ref('')

const onSubmit = async () => {
  errorMsg.value = ''
  const ok = await auth.login(form)
  if (ok) {
    router.push('/dashboard')
  } else {
    errorMsg.value = '账号或密码错误'
  }
}
</script>

<style scoped>
.login{
  height:100vh;
  display:flex;
  align-items:center;
  justify-content:center;
  background:var(--bg);
}
.card{
  width:360px;
}
</style>
