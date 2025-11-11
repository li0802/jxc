import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    children: [
      { path: '', name: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: 'Dashboard' } },
      { path: 'books', name: 'books', component: () => import('@/views/books/Index.vue'), meta: { title: 'Books' } },
      { path: 'purchase', name: 'purchase', component: () => import('@/views/purchase/Index.vue'), meta: { title: 'Purchase' } },
      { path: 'sales', name: 'sales', component: () => import('@/views/sales/Index.vue'), meta: { title: 'Sales' } },
      { path: 'sales/:id', name: 'sales-detail', component: () => import('@/views/sales/Detail.vue'), meta: { title: 'SalesDetail' } },
      { path: 'inventory', name: 'inventory', component: () => import('@/views/inventory/Index.vue'), meta: { title: 'Inventory' } },
      { path: 'inventory/balance', name: 'inventory-balance', component: () => import('@/views/inventory/Balance.vue'), meta: { title: 'InventoryBalance' } },
      { path: 'purchase/:id', name: 'purchase-detail', component: () => import('@/views/purchase/Detail.vue'), meta: { title: 'PurchaseDetail' } },
      { path: 'ar', name: 'ar', component: () => import('@/views/ar/Index2.vue'), meta: { title: 'AR' } },
      { path: 'ap', name: 'ap', component: () => import('@/views/ap/Index2.vue'), meta: { title: 'AP' } },
      { path: 'reports/daily', name: 'reports-daily', component: () => import('@/views/reports/DailyClose.vue'), meta: { title: 'DailyClose' } },
      { path: 'reports/monthly', name: 'reports-monthly', component: () => import('@/views/reports/MonthlyClose.vue'), meta: { title: 'MonthlyClose' } },
      { path: 'reports/purchase', name: 'reports-purchase', component: () => import('@/views/reports/PurchaseStats.vue'), meta: { title: 'PurchaseStats' } },
      { path: 'reports/sales', name: 'reports-sales', component: () => import('@/views/reports/SalesStats.vue'), meta: { title: 'SalesStats' } },
      { path: 'reports/inventory-pivot', name: 'reports-inventory-pivot', component: () => import('@/views/reports/InventoryPivot.vue'), meta: { title: 'InventoryPivot' } },
      { path: 'settings/users', name: 'users', component: () => import('@/views/settings/Users.vue'), meta: { title: 'Users', roles: ['ROLE_ADMIN'] } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const user = useUserStore()
  if (to.meta.public) return true
  if (!user.isLoggedIn) return { name: 'login', query: { redirect: to.fullPath } }
  if (to.meta?.roles && Array.isArray(to.meta.roles)) {
    const allowed = (to.meta.roles as string[]).some((r) => user.roles.includes(r))
    if (!allowed) return { name: 'dashboard' }
  }
  return true
})

export default router
