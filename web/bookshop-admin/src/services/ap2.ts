import http from '@/api/http'

export async function getApBills(params: Record<string, any> = {}) {
  const useApi = (import.meta as any).env?.VITE_AR_AP_USE_API === '1'
  if (useApi) {
    try {
      const data: any = await http.get('/ap/bills', { params })
      let page = data?.content ? data : { content: Array.isArray(data) ? data : [], totalElements: 0, number: 0, size: params.size ?? 20 }
      if (params.grnId) {
        const content = (page.content || []).filter((x: any) => String(x.grnId ?? x.refId ?? '') === String(params.grnId))
        page = { ...page, content, totalElements: content.length }
      }
      return page
    } catch {}
  }

  const size = params.size ?? 20
  const page = params.page ?? 0
  const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 1000, reason: 'GRN' } })
  const list: any[] = ledger?.content ?? []
  const groups: Record<string, any> = {}
  for (const r of list) {
    const key = String(r.refId ?? r.refNo ?? r.id)
    const g = (groups[key] ||= {
      id: r.refId ?? key,
      grnId: r.refId ?? key,
      amount: 0,
      status: 'OPEN',
      dueDate: null,
      createdTime: r.eventTime,
    })
    const qty = Number(r.qtyChange ?? 0)
    const val = Math.abs(qty * Number(r.cost ?? 0))
    if (qty > 0) g.amount += val
    if (new Date(r.eventTime).getTime() < new Date(g.createdTime).getTime()) g.createdTime = r.eventTime
  }
  let rows = Object.values(groups)
  if (params.grnId) rows = rows.filter((x: any) => String(x.grnId) === String(params.grnId))
  if (params.status && params.status !== 'OPEN') rows = []
  const totalElements = rows.length
  const start = page * size
  const end = start + size
  const content = rows.slice(start, end)
  return { content, totalElements, number: page, size }
}

