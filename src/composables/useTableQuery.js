import { ref, computed } from 'vue'

export function useTableQuery(sourceRef, fields = []) {
  const kw = ref('')
  const form = ref(Object.fromEntries(fields.map(f => [f.key, f.default ?? ''])))
  const page = ref(1)
  const pageSize = ref(10)

  const filtered = computed(() => {
    const q = kw.value.trim().toLowerCase()
    return sourceRef.value.filter(row => {
      const text = Object.values(row || {}).join('').toLowerCase()
      const matchKw = !q || text.includes(q)
      const matchForm = fields.every(f => {
        const val = form.value[f.key]
        if (val === '' || val == null) return true
        return String(row[f.key] ?? '').includes(String(val))
      })
      return matchKw && matchForm
    })
  })

  const total = computed(() => filtered.value.length)
  const pageData = computed(() => {
    const start = (page.value - 1) * pageSize.value
    return filtered.value.slice(start, start + pageSize.value)
  })

  const reset = () => {
    kw.value = ''
    fields.forEach(f => { form.value[f.key] = f.default ?? '' })
  }

  return { kw, form, page, pageSize, total, pageData, reset }
}
