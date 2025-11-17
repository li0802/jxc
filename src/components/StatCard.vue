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
  padding:16px;
}
.title{
  color:var(--text-muted);
  font-weight:600;
  margin-bottom:6px;
}
.value{
  font-size:26px;
  font-weight:800;
}
.delta{
  margin-top:6px;
  font-size:12px;
}
.up{color:#16a34a}
.down{color:#dc2626}
.muted{color:var(--text-muted)}
</style>

