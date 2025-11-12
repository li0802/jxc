import http from '@/api/http'

// 使用后端列表接口，失败回退台账聚合
export async function getSalesOrders(params: Record<string, any> = {}) {
  try {
    const data: any = await http.get('/sales/orders', { params })
    return data
  } catch (e) {
    const size = params.size ?? 20
    const page = params.page ?? 0
    const data: any = await http.get('/reports/ledger', { params: { page: 0, size: 500, reason: 'SO' } })
    const list: any[] = data?.content ?? []
    const groups: Record<string, any> = {}
    for (const it of list) {
      const key = String(it.refId ?? it.refNo ?? it.id)
      const g = (groups[key] ||= {
        id: it.refId ?? key,
        soNo: it.refNo ?? key,
        createdTime: it.eventTime,
        customerName: '-',
        status: 'CONFIRMED',
        totalAmount: 0,
      })
      const qty = Number(it.qtyChange ?? 0)
      const cost = Number(it.cost ?? 0)
      const val = Math.abs(qty * cost)
      g.totalAmount += val
      if (new Date(it.eventTime).getTime() < new Date(g.createdTime).getTime()) {
        g.createdTime = it.eventTime
      }
      if (!g.customerName) {
        g.customerName = it.customerName ?? it.customer?.name ?? it.buyerName ?? '-'
      }
    }
    let rows = Object.values(groups)
    if (params.soNo) {
      const k = String(params.soNo).toLowerCase()
      rows = rows.filter((r: any) => String(r.soNo).toLowerCase().includes(k))
    }
    if (params.status) {
      const k = String(params.status).toUpperCase()
      rows = rows.filter((r: any) => String(r.status || '').toUpperCase() === k)
    }
    const totalElements = rows.length
    const start = page * size
    const end = start + size
    const content = rows.slice(start, end)
    return { content, totalElements, number: page, size }
  }
}

export async function createSalesOrder(payload: {
  customerId: number
  locationId: number
  items: Array<{ bookId: number; qty: number; unitPrice: number; discount?: number; taxRate?: number }>
}) {
  const data = await http.post('/sales/orders', payload)
  return data
}

export async function confirmSalesOrder(id: string | number) {
  const data = await http.post(`/sales/orders/${id}/confirm`, {})
  return data
}

export async function getSalesOrderDetail(id: string | number) {
  try {
    const data = await http.get(`/sales/orders/${id}`)
    return data
  } catch (e) {
    const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 200, reason: 'SO' } })
    const list: any[] = ledger?.content ?? []
    const rows = list.filter((x) => String(x.refId ?? x.refNo ?? x.id) === String(id))
    return {
      soNo: rows[0]?.refNo ?? id,
      customerName: rows[0]?.customerName ?? '-',
      status: 'CONFIRMED',
      items: rows.map((x) => ({
        bookId: x.bookId,
        qty: Math.abs(Number(x.qtyChange ?? 0)),
        unitPrice: Number(x.cost ?? 0),
      })),
      totalAmount: rows.reduce((s, r) => s + Math.abs(Number(r.qtyChange ?? 0) * Number(r.cost ?? 0)), 0),
    }
  }
}
