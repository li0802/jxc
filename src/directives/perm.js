import { useAuthStore } from '@/store/auth'

export default {
  mounted(el, binding) {
    const auth = useAuthStore()
    const ok = auth.has(binding.value)
    if (!ok) {
      el.style.display = 'none'
    }
  }
}
