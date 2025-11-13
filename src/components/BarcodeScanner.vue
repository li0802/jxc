<template>
  <div class="card" style="padding:12px">
    <video ref="video" style="max-width:100%"></video>
    <div style="font-size:12px;color:var(--text-muted);margin-top:4px;">
      允许摄像头权限后，对准条码 / ISBN 即可自动识别。
    </div>
  </div>
</template>

<script setup>
import { BrowserMultiFormatReader } from '@zxing/browser'
import { onMounted, onBeforeUnmount, ref } from 'vue'

const emit = defineEmits(['result'])
const video = ref(null)
let reader

onMounted(async () => {
  reader = new BrowserMultiFormatReader()
  const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
  video.value.srcObject = stream
  video.value.setAttribute('playsinline', true)
  await video.value.play()
  reader.decodeFromVideoDevice(null, video.value, (res) => {
    if (res) emit('result', res.getText())
  })
})

onBeforeUnmount(() => {
  if (reader) reader.reset()
})
</script>
