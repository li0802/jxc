import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import Login from '@/views/Login.vue'
import Layout from '@/views/Layout.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta:{requiresAuth:true} },
      { path: 'purchase/orders', component: () => import('@/views/purchase/PurchaseOrders.vue'), meta:{requiresAuth:true} },
      { path: 'purchase/suppliers', component: () => import('@/views/purchase/Suppliers.vue'), meta:{requiresAuth:true} },
      { path: 'sales/orders', component: () => import('@/views/sales/SalesOrders.vue'), meta:{requiresAuth:true} },
      { path: 'sales/receipt/:code', component: () => import('@/views/sales/SalesReceipt.vue'), meta:{requiresAuth:true} },
      { path: 'inventory', component: () => import('@/views/Inventory.vue'), meta:{requiresAuth:true} },
      { path: 'finance/ar', component: () => import('@/views/finance/AR.vue'), meta:{requiresAuth:true} },
      { path: 'finance/ap', component: () => import('@/views/finance/AP.vue'), meta:{requiresAuth:true} },
      { path: 'reports/daily', component: () => import('@/views/reports/Daily.vue'), meta:{requiresAuth:true} },
      { path: 'reports/monthly', component: () => import('@/views/reports/Monthly.vue'), meta:{requiresAuth:true} },
      { path: 'reports/stock-counts', component: () => import('@/views/reports/StockCounts.vue'), meta:{requiresAuth:true} },
      { path: 'reports/stock-counts/:code', component: () => import('@/views/reports/StockCountDetail.vue'), meta:{requiresAuth:true} },
      { path: 'reports/purchase-stats', component: () => import('@/views/reports/PurchaseStats.vue'), meta:{requiresAuth:true} },
      { path: 'reports/sales-stats', component: () => import('@/views/reports/SalesStats.vue'), meta:{requiresAuth:true} },
      { path: 'reports/pivot', component: () => import('@/views/reports/Pivot.vue'), meta:{requiresAuth:true} },
      { path: 'books', component: () => import('@/views/Books.vue'), meta:{requiresAuth:true} },
      { path: 'users', component: () => import('@/views/Users.vue'), meta:{requiresAuth:true, role:'admin'} },
      { path: 'change-password', component: () => import('@/views/ChangePassword.vue'), meta:{requiresAuth:true} },
      { path: 'analytics', component: () => import('@/views/Analytics.vue'), meta:{requiresAuth:true} },
      { path: 'monitor/data', component: () => import('@/views/monitor/DataMonitor.vue'), meta:{requiresAuth:true} },
      { path: 'monitor/api', component: () => import('@/views/monitor/ApiDocs.vue'), meta:{requiresAuth:true} }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (!auth.token) auth.restore()

  if (to.path === '/login') {
    // 已登录再次访问 login，直接跳转仪表盘
    if (auth.isAuthed) return next('/dashboard')
    return next()
  }

  if (to.meta.requiresAuth && !auth.isAuthed) {
    return next('/login')
  }
  if (to.meta.role && auth.role !== to.meta.role) {
    return next('/dashboard')
  }
  next()
})

export default router
