<template>
  <el-card shadow="never" class="h-full">
    <template #header>
      <div class="flex items-center justify-between">
        <div class="font-medium">{{ title }}</div>
        <slot name="extra" />
      </div>
    </template>
    <div ref="el" class="w-full" :style="{ height }"></div>
  </el-card>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'

const props = defineProps<{
  title: string
  height?: string
  option: echarts.EChartsOption
}>()
const el = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

const render = () => {
  if (!el.value) return
  chart ??= echarts.init(el.value)
  chart.setOption(props.option, true)
}
onMounted(() => {
  render()
  const onResize = () => chart?.resize()
  window.addEventListener('resize', onResize)
  onBeforeUnmount(() => window.removeEventListener('resize', onResize))
})
watch(() => props.option, render, { deep: true })
</script>

