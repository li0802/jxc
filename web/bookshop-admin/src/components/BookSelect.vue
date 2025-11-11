<template>
  <el-select
    v-model="inner"
    filterable
    remote
    :remote-method="onSearch"
    :loading="loading"
    placeholder="搜索书名/作者/ISBN/SKU"
    style="width:260px"
  >
    <el-option
      v-for="b in options"
      :key="b.id"
      :label="`${b.title || ''}${b.author ? ' / ' + b.author : ''}${b.internalSku ? ' · ' + b.internalSku : ''}${b.isbn13 ? ' · ' + b.isbn13 : ''}`"
      :value="b.id"
    />
  </el-select>
</template>
<script setup lang="ts">
import { ref, watch } from 'vue'
import { getBooks } from '@/services/books'

const props = defineProps<{ modelValue: any }>()
const emit = defineEmits(['update:modelValue','selected'])
const inner = ref(props.modelValue)
watch(() => props.modelValue, (v) => inner.value = v)
watch(inner, (v) => {
  emit('update:modelValue', v)
  const found = options.value.find((x) => x.id === v)
  if (found) emit('selected', found)
})

const loading = ref(false)
const options = ref<any[]>([])
const onSearch = async (kw: string) => {
  loading.value = true
  try {
    // 尝试用 title/author 同时匹配，后端不支持时也能返回部分结果
    const data = await getBooks({ page: 0, size: 10, title: kw, author: kw, isbn13: kw, internalSku: kw })
    options.value = data.content || []
  } finally { loading.value = false }
}
</script>
