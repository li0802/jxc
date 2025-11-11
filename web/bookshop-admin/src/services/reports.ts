import http from '@/api/http'
import { getArBills } from '@/services/ar2'

type LedgerRow = {
  eventTime: string | number
  qtyChange: number
  cost: number
  reason?: string
  locationId?: number
  bookId?: number
}

function dayKey(d: Date) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function monthKey(d: Date) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  return `${y}-${m}`
}

async function fetchLedger(params: any = {}) {
  const data: any = await http.get('/reports/ledger', { params })
  return (data?.content ?? []) as LedgerRow[]
}

export async function inventoryBalance(params: { from?: string; to?: string; locationId?: number } = {}) {
  const rows = await fetchLedger({ page: 0, size: 1000, ...params })
  const map: Record<string, { bookId: any; qty: number; lastCost: number }> = {}
  for (const r of rows) {
    const key = String(r.bookId)
    const m = (map[key] ||= { bookId: r.bookId, qty: 0, lastCost: 0 })
    const qty = Number(r.qtyChange ?? 0)
    m.qty += qty
    if (qty > 0) m.lastCost = Number(r.cost ?? m.lastCost)
  }
  const list = Object.values(map).map((x) => ({
    bookId: x.bookId,
    qty: Number(x.qty.toFixed(2)),
    estCost: Number((x.lastCost || 0).toFixed(2)),
    estValue: Number((x.qty * (x.lastCost || 0)).toFixed(2)),
  }))
  return list
}

export async function dailyClose(params: { from?: string; to?: string; locationId?: number } = {}) {
  // 可选使用后端严格口径接口（若提供），通过环境变量开启
  try {
    if ((import.meta as any).env?.VITE_REPORT_USE_API === '1') {
      const data: any = await http.get('/reports/close/daily', { params })
      if (Array.isArray(data)) return data
      if (Array.isArray((data as any)?.data)) return (data as any).data
    }
  } catch {}
  const rows = await fetchLedger({ page: 0, size: 2000, ...params })
  const byDay: Record<string, { inQty: number; inVal: number; outQty: number; outVal: number }> = {}
  for (const r of rows) {
    const d = new Date(r.eventTime)
    const k = dayKey(d)
    const g = (byDay[k] ||= { inQty: 0, inVal: 0, outQty: 0, outVal: 0 })
    const qty = Number(r.qtyChange ?? 0)
    const val = Math.abs(qty * Number(r.cost ?? 0))
    if (qty > 0) { g.inQty += qty; g.inVal += val } else if (qty < 0) { g.outQty += Math.abs(qty); g.outVal += val }
  }
  const keys = Object.keys(byDay).sort()
  let cumQty = 0
  const list = keys.map((k) => {
    const g = byDay[k] || { inQty: 0, inVal: 0, outQty: 0, outVal: 0 }
    const netQty = g.inQty - g.outQty
    cumQty += netQty
    return {
      date: k,
      inQty: Number((g.inQty || 0).toFixed(2)),
      inVal: Number((g.inVal || 0).toFixed(2)),
      outQty: Number((g.outQty || 0).toFixed(2)),
      outVal: Number((g.outVal || 0).toFixed(2)),
      netQty: Number(netQty.toFixed(2)),
      closeQty: Number(cumQty.toFixed(2)),
    }
  })
  return list
}

export async function monthlyClose(params: { from?: string; to?: string; locationId?: number } = {}) {
  try {
    if ((import.meta as any).env?.VITE_REPORT_USE_API === '1') {
      const data: any = await http.get('/reports/close/monthly', { params })
      if (Array.isArray(data)) return data
      if (Array.isArray((data as any)?.data)) return (data as any).data
    }
  } catch {}
  const rows = await fetchLedger({ page: 0, size: 5000, ...params })
  const byMon: Record<string, { inQty: number; inVal: number; outQty: number; outVal: number }> = {}
  for (const r of rows) {
    const d = new Date(r.eventTime)
    const k = monthKey(d)
    const g = (byMon[k] ||= { inQty: 0, inVal: 0, outQty: 0, outVal: 0 })
    const qty = Number(r.qtyChange ?? 0)
    const val = Math.abs(qty * Number(r.cost ?? 0))
    if (qty > 0) { g.inQty += qty; g.inVal += val } else if (qty < 0) { g.outQty += Math.abs(qty); g.outVal += val }
  }
  const keys = Object.keys(byMon).sort()
  let cumQty = 0
  const list = keys.map((k) => {
    const g = byMon[k] || { inQty: 0, inVal: 0, outQty: 0, outVal: 0 }
    const netQty = g.inQty - g.outQty
    cumQty += netQty
    return {
      month: k,
      inQty: Number((g.inQty || 0).toFixed(2)),
      inVal: Number((g.inVal || 0).toFixed(2)),
      outQty: Number((g.outQty || 0).toFixed(2)),
      outVal: Number((g.outVal || 0).toFixed(2)),
      netQty: Number(netQty.toFixed(2)),
      closeQty: Number(cumQty.toFixed(2)),
    }
  })
  return list
}

export async function purchaseStats(params: { from?: string; to?: string; locationId?: number; granularity?: 'day' | 'month' } = {}) {
  try {
    if ((import.meta as any).env?.VITE_REPORT_USE_API === '1') {
      const data: any = await http.get('/reports/purchase/stats', { params })
      if (Array.isArray(data)) return data
      if (Array.isArray((data as any)?.data)) return (data as any).data
    }
  } catch {}
  const rows = await fetchLedger({ page: 0, size: 5000, reason: 'GRN', ...params })
  const byKey: Record<string, { qty: number; value: number }> = {}
  for (const r of rows) {
    const d = new Date(r.eventTime)
    const k = params.granularity === 'month' ? monthKey(d) : dayKey(d)
    const g = (byKey[k] ||= { qty: 0, value: 0 })
    const qty = Number(r.qtyChange ?? 0)
    if (qty > 0) {
      g.qty += qty
      g.value += Math.abs(qty * Number(r.cost ?? 0))
    }
  }
  const keys = Object.keys(byKey).sort()
  return keys.map((k) => {
    const g = byKey[k] || { qty: 0, value: 0 }
    return { key: k, qty: Number(g.qty.toFixed(2)), value: Number(g.value.toFixed(2)) }
  })
}

export async function salesStats(params: { from?: string; to?: string; locationId?: number; granularity?: 'day' | 'month' } = {}) {
  // 优先 AR 金额，失败则用台账出库成本
  try {
    const bills = await getArBills({ page: 0, size: 5000 })
    const rows: any[] = ((bills as any)?.content || []) as any[]
    const byKey: Record<string, number> = {}
    for (const b of rows) {
      const d = new Date(b.createdTime || b.dueDate || Date.now())
      const k = params.granularity === 'month' ? monthKey(d) : dayKey(d)
      byKey[k] = (byKey[k] || 0) + Number(b.amount || 0)
    }
    const keys = Object.keys(byKey).sort()
    return keys.map((k) => ({ key: k, amount: Number((byKey[k] || 0).toFixed(2)) }))
  } catch (e) {
    const rows = await fetchLedger({ page: 0, size: 5000, reason: 'SO', ...params })
    const byKey: Record<string, number> = {}
    for (const r of rows) {
      const d = new Date(r.eventTime)
      const k = params.granularity === 'month' ? monthKey(d) : dayKey(d)
      const qty = Number(r.qtyChange ?? 0)
      if (qty < 0) byKey[k] = (byKey[k] || 0) + Math.abs(qty * Number(r.cost ?? 0))
    }
    const keys = Object.keys(byKey).sort()
    return keys.map((k) => ({ key: k, amount: Number((byKey[k] || 0).toFixed(2)) }))
  }
}
