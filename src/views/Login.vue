<template>
  <div class="login">
    <div class="login-bg-circle" />
    <div class="login-card">
      <div class="logo-wrap">
        <div class="logo-circle">
          <span class="logo-icon">📚</span>
        </div>
        <div class="logo-text">
          <div class="logo-title">书店进销存</div>
          <div class="logo-sub">BOOKSTORE ERP</div>
        </div>
      </div>

      <el-form :model="form" @keyup.enter="onSubmit" label-width="0">
        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="账号"
            size="large"
            class="pill-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="密码"
            size="large"
            class="pill-input"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            @click="onSubmit"
          >
            登录
          </el-button>
        </el-form-item>

        <transition name="fade-slide">
          <el-alert
            v-if="errorMsg"
            type="error"
            :closable="false"
            show-icon
            class="msg"
          >
            <template #title>
              {{ errorMsg }}
            </template>
          </el-alert>
        </transition>
      </el-form>

      <div class="help-link" @click="showHelp = true">
        <span class="help-line" />
        <span class="help-text">遇到问题</span>
        <span class="help-line" />
      </div>
    </div>

    <el-dialog v-model="showHelp" title="登录说明" width="360px" class="help-dialog">
      <div class="help-content">
        <p>当前内置测试账号：</p>
        <p>管理员：<strong>admin / admin</strong></p>
        <p>员工：<strong>staff / 123456</strong></p>
        <p class="help-tip">想要注册新的账号，请联系系统管理员。</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="showHelp = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const auth = useAuthStore()
const form = reactive({
  username: '',
  password: ''
})
const errorMsg = ref('')
const showHelp = ref(false)

const onSubmit = async () => {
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
  position:relative;
  overflow:hidden;
  background:radial-gradient(circle at 0 0, #bfdbfe 0, #85b6f3 40%, #1d76d8 120%);
}
.login-bg-circle{
  position:absolute;
  width:640px;
  height:640px;
  border-radius:50%;
  background:radial-gradient(circle at 30% 30%, rgba(191,219,254,0.9), rgba(59,130,246,0.85) 45%, transparent 72%);
  opacity:0.4;
  top:-220px;
  right:-200px;
  filter:blur(2px);
  animation:float 9s ease-in-out infinite alternate;
}
.login-card{
  position:relative;
  z-index:1;
  width:460px;
  padding:46px;
  border-radius:34px;
  background:rgba(196, 243, 255, 0.5);
  box-shadow:0 22px 60px rgba(15,23,42,0.45);
  backdrop-filter:blur(18px);
  overflow:hidden;
}
.login-card::before{
  content:'';
  position:absolute;
  inset:-2px;
  border-radius:inherit;
  background:
    radial-gradient(circle at 0 0, rgba(191,219,254,0.7), transparent 55%),
    radial-gradient(circle at 100% 0, rgba(129,140,248,0.55), transparent 55%),
    radial-gradient(circle at 0 100%, rgba(56,189,248,0.4), transparent 55%),
    radial-gradient(circle at 100% 100%, rgba(59,130,246,0.65), transparent 55%);
  opacity:0.4;
  mix-blend-mode:screen;
  pointer-events:none;
  animation:borderWave 8s ease-in-out infinite alternate;
}
.logo-wrap{
  display:flex;
  align-items:center;
  justify-content:center;
  margin-bottom:20px;
  gap:12px;
}
.logo-circle{
  width:64px;
  height:64px;
  border-radius:50%;
  background:radial-gradient(circle at 30% 30%, #ffffff, #bfdbfe);
  display:flex;
  align-items:center;
  justify-content:center;
  box-shadow:0 8px 22px rgba(37,99,235,0.55);
  position:relative;
  animation:pulse 3.2s ease-in-out infinite;
}
.logo-circle::before{
  content:'';
  position:absolute;
  inset:-20px;
  border-radius:inherit;
  background:radial-gradient(circle at 50% 40%, rgba(191,219,254,0.8), transparent 68%);
  filter:blur(6px);
  opacity:0.5;
  z-index:-1;
  animation:glowWave 4.8s ease-in-out infinite;
}
.logo-icon{
  font-size:30px;
}
.logo-text{
  text-align:left;
}
.logo-title{
  font-size:24px;
  font-weight:700;
  letter-spacing:0.14em;
  color:#0f172a;
}
.logo-sub{
  font-size:11px;
  letter-spacing:0.22em;
  text-transform:uppercase;
  color:#64748b;
}
.pill-input :deep(.el-input__wrapper){
  border-radius:999px;
  padding-left:16px;
  padding-right:16px;
  background-color:#ffffff88;
}
.login-btn{
  width:100%;
  border-radius:999px;
  font-weight:600;
  letter-spacing:0.2em;
}
.msg{
  margin-top:4px;
}
.help-link{
  margin-top:18px;
  display:flex;
  align-items:center;
  justify-content:center;
  gap:10px;
  font-size:13px;
  color:#4b5563;
  cursor:pointer;
  user-select:none;
}
.help-line{
  flex:1;
  max-width:80px;
  height:1px;
  background:linear-gradient(to right, transparent, rgba(148,163,184,0.7), transparent);
}
.help-text{
  letter-spacing:0.16em;
}
.help-dialog :deep(.el-dialog__body){
  padding-top:8px;
}
.help-content p{
  margin:4px 0;
  font-size:13px;
  color:#374151;
}
.help-tip{
  margin-top:8px;
  color:#6b7280;
}
.fade-slide-enter-active,
.fade-slide-leave-active{
  transition:all 0.25s ease;
}
.fade-slide-enter-from,
.fade-slide-leave-to{
  opacity:0;
  transform:translateY(-6px);
}

@keyframes float{
  0%{
    transform:translate3d(0,0,0) scale(1);
    opacity:0.35;
  }
  100%{
    transform:translate3d(-22px,24px,0) scale(1.07);
    opacity:0.6;
  }
}
@keyframes pulse{
  0%,100%{
    transform:scale(1);
    box-shadow:0 8px 22px rgba(37,99,235,0.55);
  }
  50%{
    transform:scale(1.06);
    box-shadow:0 14px 32px rgba(37,99,235,0.75);
  }
}
@keyframes borderWave{
  0%{
    transform:translate3d(-18px,-12px,0) scale(1);
    opacity:0.35;
  }
  50%{
    transform:translate3d(10px,6px,0) scale(1.03);
    opacity:0.6;
  }
  100%{
    transform:translate3d(0,14px,0) scale(1.05);
    opacity:0.4;
  }
}
@keyframes glowWave{
  0%{
    transform:scale(1);
    opacity:0.45;
  }
  50%{
    transform:scale(1.08);
    opacity:0.8;
  }
  100%{
    transform:scale(1.02);
    opacity:0.5;
  }
}
</style>
