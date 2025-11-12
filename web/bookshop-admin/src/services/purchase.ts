import http from '@/api/http'
import { getSuppliers } from '@/services/suppliers'

// 后端未提供 GRN 列表接口，使用台账 reason=GRN 聚合为 GRN 列表
export async function getGrnList(params: Record<string, any> = {}) {
  const size = params.size ?? 20
  const page = params.page ?? 0
  try {
    const data: any = await http.get('/purchase/grns', { params: { page, size, keyword: params.keyword } })
    return data
  } catch (e) {}
  const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 500, reason: 'GRN' } })
  const list: any[] = ledger?.content ?? []
  const groups: Record<string, any> = {}
  for (const x of list) {
    const key = String(x.refId ?? x.refNo ?? x.id)
    const g = (groups[key] ||= {
      id: x.refId ?? key,
      grnNo: x.refNo ?? key,
      receivedTime: x.eventTime,
      vendorName: x.vendorName ?? x.vendor?.name ?? x.supplierName ?? x.partnerName ?? '-',
      vendorId: x.vendorId ?? x.supplierId ?? x.partnerId ?? null,
      totalCost: 0,
    })
    const val = Math.abs(Number(x.qtyChange ?? 0) * Number(x.cost ?? 0))
    g.totalCost += val
    if (new Date(x.eventTime).getTime() < new Date(g.receivedTime).getTime()) {
      g.receivedTime = x.eventTime
    }
  }
  let rows = Object.values(groups)
  if (params.keyword) {
    const k = String(params.keyword).toLowerCase()
    rows = rows.filter((r: any) => String(r.grnNo).toLowerCase().includes(k) || String(r.vendorName).toLowerCase().includes(k))
  }
  // 补全缺失供应商名称：查询该 GRN 的台账明细，尝试读取 vendor/supplier 字段
  const needFill = (rows as any[]).filter(r => !r.vendorName || r.vendorName === '-')
  if (needFill.length) {
    await Promise.all(needFill.map(async (r: any) => {
      try {
        const detail: any = await http.get('/reports/ledger', { params: { page: 0, size: 50, reason: 'GRN', refId: r.id } })
        const items: any[] = detail?.content ?? []
        const cand = items.find(i => (i.vendorName || i.vendor?.name || i.supplierName || i.partnerName))
        if (cand) r.vendorName = cand.vendorName ?? cand.vendor?.name ?? cand.supplierName ?? cand.partnerName
      } catch {}
    }))
    // 仍为空时，若存在 vendorId/supplierId，尝试查询供应商字典
    const ids = Array.from(new Set((needFill as any[]).map(x => x.vendorId).filter(Boolean)))
    if (ids.length) {
      const list = await getSuppliers({ page: 0, size: 500 })
      const map: Record<string, any> = {}
      for (const s of list) map[String(s.id ?? s.supplierId ?? s.vendorId)] = s
      for (const r of needFill) {
        if ((!r.vendorName || r.vendorName === '-') && r.vendorId && map[String(r.vendorId)]) {
          r.vendorName = map[String(r.vendorId)].name || r.vendorName
        }
      }
    }
  }
  const totalElements = rows.length
  const start = page * size
  const end = start + size
  const content = rows.slice(start, end)
  return { content, totalElements, number: page, size }
}

export async function getGrnDetail(id: string | number) {
  try {
    const data = await http.get(`/purchase/grns/${id}`)
    return data
  } catch (e) {
    const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 200, reason: 'GRN' } })
    const list: any[] = ledger?.content ?? []
    const rows = list.filter((x) => String(x.refId ?? x.refNo ?? x.id) === String(id))
    return {
      grnNo: rows[0]?.refNo ?? id,
      vendorName: rows[0]?.vendorName ?? rows[0]?.vendor?.name ?? '-',
      items: rows.map((x) => ({
        bookId: x.bookId,
        qty: Number(x.qtyChange ?? 0),
        unitCost: Number(x.cost ?? 0),
      })),
      totalCost: rows.reduce((s, r) => s + Math.abs(Number(r.qtyChange ?? 0) * Number(r.cost ?? 0)), 0),
    }
  }
}

export async function createGrn(payload: {
  poId: number
  locationId: number
  items: Array<{ bookId: number; qty: number; unitCost: number }>
}) {
  const data = await http.post('/purchase/grn', payload)
  return data
}
