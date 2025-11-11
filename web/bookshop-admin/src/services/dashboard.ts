import http from '@/api/http'

// 预留真实实现示例（暂不启用）
export async function fetchSummary(_params?: { from?: string; to?: string }) {
  // return http.get('/reports/summary', { params })
  return null
}

type LedgerItem = {
  eventTime: string | number
  qtyChange: number
  cost: number
  reason?: string
}

async function fetchLedgerPages(pageSize = 100, maxPages = 20) {
  const all: LedgerItem[] = []
  for (let p = 0; p < maxPages; p++) {
    const data: any = await http.get('/reports/ledger', { params: { page: p, size: pageSize } })
    const content: LedgerItem[] = Array.isArray(data) ? data : (data?.content ?? [])
    all.push(...content)
    if (!content.length || content.length < pageSize) break
  }
  return all
}

function monthKey(d: Date) {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

function monthLabel(key: string) {
  const m = Number(key.split('-')[1]) - 1
  return ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'][m] ?? key
}

export async function fetchLedgerAndAggregate() {
  const rows = await fetchLedgerPages()
  let earnings = 0
  let spendings = 0
  const byMonth: Record<string, { earn: number; spend: number }> = {}

  for (const it of rows) {
    const qty = Number(it.qtyChange ?? 0)
    const cost = Number(it.cost ?? 0)
    const val = qty * cost
    const d = new Date(it.eventTime)
    const mk = monthKey(d)
    byMonth[mk] ||= { earn: 0, spend: 0 }
    if (qty > 0) {
      // 入库价值（当作 spendings）
      spendings += val
      byMonth[mk].spend += val
    } else if (qty < 0) {
      // 出库成本（当作 earnings）
      const outCost = -val // qty<0 -> -qty*cost
      earnings += outCost
      byMonth[mk].earn += outCost
    }
  }

  // 近 6 个月
  const keys = Object.keys(byMonth).sort().slice(-6)
  const months = keys.map(monthLabel)
  const monthlyEarn = keys.map((k) => Number(((byMonth[k]?.earn ?? 0)).toFixed(2)))
  const monthlySpend = keys.map((k) => Number(((byMonth[k]?.spend ?? 0)).toFixed(2)))

  const savings = Math.max(earnings - spendings, 0)
  const inventoryValue = Math.max(spendings - earnings, 0) // 近似：净入库价值

  return {
    summary: {
      earnings: Number(earnings.toFixed(2)),
      spendings: Number(spendings.toFixed(2)),
      savings: Number(savings.toFixed(2)),
      inventoryValue: Number(inventoryValue.toFixed(2)),
      savingsBreakdown: {
        dream: Number((savings * 0.62).toFixed(2)),
        edu: Number((savings * 0.28).toFixed(2)),
        health: Number((savings * 0.10).toFixed(2)),
      },
    },
    series: { months, earnings: monthlyEarn, spendings: monthlySpend },
  }
}

// UI 调用的便捷函数：优先真实聚合，失败回退 Mock
export async function getDashboardSummary() {
  try {
    const agg = await fetchLedgerAndAggregate()
    return agg.summary
  } catch (e) {
    return {
      earnings: 928.41,
      spendings: 169.43,
      savings: 406.27,
      inventoryValue: 1854.08,
      savingsBreakdown: { dream: 251.9, edu: 166, health: 30.8 },
    }
  }
}

export async function getMonthlySeries() {
  try {
    const agg = await fetchLedgerAndAggregate()
    return agg.series
  } catch (e) {
    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun']
    const earnings = [620, 780, 260, 736, 860, 520]
    const spendings = [180, 300, 120, 480, 260, 420]
    return { months, earnings, spendings }
  }
}

// 最近交易：优先真实接口，失败回退 mock
export async function getLatestTransactions() {
  // 直接用台账最近 10 条，映射为“销售/收货”两类
  try {
    const ledger: any = await http.get('/reports/ledger', { params: { page: 0, size: 50 } })
    const list: any[] = ledger?.content ?? []
    const tx = list
      .filter((x) => x.reason === 'SO' || x.reason === 'GRN')
      .map((x) => ({
        id: String(x.refId ?? x.id),
        date: x.eventTime,
        type: x.reason === 'SO' ? '销售' : '收货',
        partner: x.reason === 'SO' ? (x.customerName ?? '-') : (x.vendorName ?? '-'),
        amount: Math.abs(Number(x.qtyChange ?? 0) * Number(x.cost ?? 0)),
      }))
      .sort((a, b) => new Date(b.date as any).getTime() - new Date(a.date as any).getTime())
      .slice(0, 10)
    return tx
  } catch (e) {
    const now = Date.now()
    return [
      { id: 'SO-1001', date: now - 3600e3, type: '销售', partner: '门店顾客A', amount: 258.6 },
      { id: 'GRN-2001', date: now - 2 * 3600e3, type: '收货', partner: '供应商X', amount: 980.0 },
      { id: 'SO-1002', date: now - 26 * 3600e3, type: '销售', partner: '门店顾客B', amount: 128.0 },
      { id: 'GRN-2002', date: now - 30 * 3600e3, type: '收货', partner: '供应商Y', amount: 430.5 },
    ]
  }
}
