<template>
  <div class="wrap">
    <div class="card head">
      <div class="title">数据监控</div>
      <div class="sub">封装 Druid 数据源监控页面</div>
      <div class="actions">
        <el-button type="primary" @click="reload">刷新</el-button>
        <el-button @click="openInNewTab">新窗口打开</el-button>
        <el-link :href="srcUrl" target="_blank" type="primary" :underline="false">{{ srcUrl }}</el-link>
      </div>
    </div>

    <div class="card frame-card">
      <iframe
        class="frame"
        :key="frameKey"
        :src="srcUrl"
        referrerpolicy="no-referrer"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { getDruidUrl } from '@/utils/openapi'

const frameKey = ref(0)
const srcUrl = computed(() => getDruidUrl())

const reload = () => {
  frameKey.value += 1
}

const openInNewTab = () => {
  window.open(srcUrl.value, '_blank', 'noopener')
}
</script>

<style scoped>
.wrap{
  display:flex;
  flex-direction:column;
  gap:16px;
}
.head{
  padding:18px;
}
.title{
  font-size:18px;
  font-weight:700;
}
.sub{
  margin-top:6px;
  font-size:13px;
  color:var(--text-muted);
}
.actions{
  margin-top:12px;
  display:flex;
  align-items:center;
  gap:10px;
  flex-wrap:wrap;
}
.frame-card{
  padding:10px;
  height: calc(100vh - 220px);
  min-height: 520px;
}
.frame{
  width:100%;
  height:100%;
  border:0;
  border-radius:16px;
  background:#fff;
}
</style>
