<template>
  <div class="card stat">
    <div class="title">{{ title }}</div>
    <div class="value">
      <CountTo :to="value" :duration="800" :decimals="2" prefix="￥" />
    </div>
    <div class="delta" :class="{up: delta>0, down: delta<0}">
      <span v-if="delta>0">↑</span>
      <span v-else-if="delta<0">↓</span>
      <span v-else>—</span>
      {{ Math.abs(delta).toFixed(1) }}%
      <span class="muted"> 相比上月</span>
    </div>
  </div>
</template>

<script setup>
import CountTo from '@/components/CountTo.vue'

defineProps({
  title: String,
  value: { type: Number, default: 0 },
  delta: { type: Number, default: 0 }
})
</script>

<style scoped>
.stat{
  padding:24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.title{
  color:var(--text-muted);
  font-size: 14px;
  font-weight:500;
  margin-bottom:8px;
  letter-spacing: 0.02em;
}
.value{
  font-size:32px;
  font-weight:700;
  background: linear-gradient(135deg, var(--text) 0%, var(--primary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: -0.02em;
}
.delta{
  margin-top:8px;
  font-size:13px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
}
.up{color:#16a34a}
.down{color:#dc2626}
.muted{color:var(--text-muted)}
</style>

