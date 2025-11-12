import http from '@/api/http'

export async function getCustomers(params: Record<string, any> = {}) {
  try {
    const data: any = await http.get('/customers', { params })
    if (Array.isArray(data)) return data
    if (Array.isArray(data?.content)) return data.content
    if (Array.isArray(data?.data)) return data.data
    return []
  } catch {
    return []
  }
}
