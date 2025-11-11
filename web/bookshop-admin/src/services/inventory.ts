import http from '@/api/http'

export async function getLedger(params: Record<string, any> = {}) {
  const data: any = await http.get('/reports/ledger', { params })
  return data
}

export async function exportLedgerCsv(params: Record<string, any> = {}) {
  const res = await (http as any).get('/reports/ledger/export', { params, responseType: 'blob' })
  // http 拦截器会解包 data，这里需要拿到原始 Blob
  const blob = res instanceof Blob ? res : (res?.data instanceof Blob ? res.data : new Blob([res]))
  const now = new Date()
  const yyyy = now.getFullYear()
  const mm = String(now.getMonth() + 1).padStart(2, '0')
  const dd = String(now.getDate()).padStart(2, '0')
  let suffix = ''
  if (params) {
    const parts: string[] = []
    if ((params as any).reason) parts.push(`reason-${(params as any).reason}`)
    if ((params as any).from && (params as any).to) parts.push(`date-${(params as any).from}_${(params as any).to}`)
    if ((params as any).locationId) parts.push(`loc-${(params as any).locationId}`)
    if (parts.length) suffix = '_' + parts.join('_')
  }
  const name = `stock_ledger_${yyyy}${mm}${dd}${suffix}.csv`
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = name
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}
