import http from '@/api/http'

// 获取供应商列表（尽量兼容多种返回结构）
export async function getSuppliers(params: Record<string, any> = {}) {
  try {
    const data: any = await http.get('/suppliers', { params })
    if (Array.isArray(data)) return data
    if (Array.isArray(data?.content)) return data.content
    if (Array.isArray(data?.data)) return data.data
    return []
  } catch {
    // 兼容可能的后台路径
    try {
      const data: any = await http.get('/vendors', { params })
      if (Array.isArray(data)) return data
      if (Array.isArray(data?.content)) return data.content
      if (Array.isArray(data?.data)) return data.data
    } catch {}
    return []
  }
}

