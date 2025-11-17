<template>
  <span>{{ formattedValue }}</span>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  to: { type: Number, default: 0 },
  duration: { type: Number, default: 800 }, // 毫秒
  decimals: { type: Number, default: 2 },
  prefix: { type: String, default: '' },
  suffix: { type: String, default: '' },
  easing: {
    type: String,
    default: 'easeOutCubic' // linear | easeOutCubic | easeOutExpo | easeOutSine
  }
})

const current = ref(0)
let startTime = 0
let startVal = 0
let targetVal = props.to
let frameId = null

const easingFns = {
  linear: (t) => t,
  easeOutCubic: (t) => 1 - Math.pow(1 - t, 3),
  easeOutExpo: (t) => (t === 1 ? 1 : 1 - Math.pow(2, -10 * t)),
  easeOutSine: (t) => Math.sin((t * Math.PI) / 2)
}

const getEasing = () => easingFns[props.easing] || easingFns.easeOutCubic

const formattedValue = computed(() => {
  const num = Number(current.value) || 0
  const fixed = num.toFixed(props.decimals)
  const n = Number(fixed)
  const withLocale = n.toLocaleString(undefined, {
    minimumFractionDigits: props.decimals,
    maximumFractionDigits: props.decimals
  })
  return `${props.prefix}${withLocale}${props.suffix}`
})

const step = (timestamp) => {
  if (!startTime) startTime = timestamp
  const elapsed = timestamp - startTime
  const duration = props.duration || 0

  if (duration <= 0) {
    current.value = targetVal
    frameId = null
    return
  }

  const progress = Math.min(elapsed / duration, 1)
  const eased = getEasing()(progress)
  current.value = startVal + (targetVal - startVal) * eased

  if (progress < 1) {
    frameId = requestAnimationFrame(step)
  } else {
    frameId = null
  }
}

const start = (from, to) => {
  cancel()
  startVal = typeof from === 'number' ? from : current.value
  current.value = startVal
  startTime = 0
  if (typeof to === 'number') {
    targetVal = to
  } else {
    targetVal = props.to
  }
  frameId = requestAnimationFrame(step)
}

const cancel = () => {
  if (frameId != null) {
    cancelAnimationFrame(frameId)
    frameId = null
  }
}

onMounted(() => {
  targetVal = props.to
  start(0, targetVal)
})

watch(
  () => props.to,
  (newVal, oldVal) => {
    targetVal = newVal
    start(oldVal ?? current.value, newVal)
  }
)

onBeforeUnmount(cancel)
</script>
