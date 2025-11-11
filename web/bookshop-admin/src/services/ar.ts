import http from '@/api/http'

export async function getArBills(params: Record<string, any> = {}) {
  try {
    const data: any = await http.get('/ar/bills', { params })
    let page = data?.content ? data : { content: Array.isArray(data) ? data : [], totalElements: 0, number: 0, size: params.size ?? 20 }
    // 前端关联过滤：soId
    if (params.soId) {
      const content = (page.content || []).filter((x: any) => String(x.soId ?? x.refId ?? '') === String(params.soId))
      page = { ...page, content, totalElements: content.length }
    }
    return page
  } catch (e) {
    // Fallback: 用台账 reason=SO 聚合为“应收账单”近似列表
    const size = params.size ?? 20
    const page = params.page ?? 0
    const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 1000, reason: 'SO' } })
    const list: any[] = ledger?.content ?? []
    const groups: Record<string, any> = {}
    for (const r of list) {
      const key = String(r.refId ?? r.refNo ?? r.id)
      const g = (groups[key] ||= {
        id: r.refId ?? key,
        soId: r.refId ?? key,
        amount: 0,
        status: 'OPEN',
        dueDate: null,
        createdTime: r.eventTime,
      })
      const qty = Number(r.qtyChange ?? 0)
      const val = Math.abs(qty * Number(r.cost ?? 0))
      if (qty < 0) g.amount += val
      // earliest createdTime
      if (new Date(r.eventTime).getTime() < new Date(g.createdTime).getTime()) g.createdTime = r.eventTime
    }
    let rows = Object.values(groups)
    if (params.soId) rows = rows.filter((x: any) => String(x.soId) === String(params.soId))
    if (params.status && params.status !== 'OPEN') rows = []
    const totalElements = rows.length
    const start = page * size
    const end = start + size
    const content = rows.slice(start, end)
    return { content, totalElements, number: page, size }
  }
}
