import type { Directive } from 'vue'
import { useUserStore } from '@/stores/user'

// v-perm="['ROLE_ADMIN']" or v-perm="'ROLE_ADMIN'"
export const perm: Directive = {
  mounted(el, binding) {
    const user = useUserStore()
    const required = Array.isArray(binding.value) ? binding.value : [binding.value]
    const ok = required.some((r) => user.roles.includes(r))
    if (!ok) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  },
}

