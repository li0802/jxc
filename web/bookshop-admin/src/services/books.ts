import http from '@/api/http'

export async function getBooks(params: Record<string, any> = {}) {
  const data: any = await http.get('/books', { params })
  const page = data?.content ? data : { content: Array.isArray(data) ? data : [], totalElements: 0, number: 0, size: params.size ?? 20 }
  return page
}

export async function createBook(payload: {
  isbn13: string
  internalSku: string
  title: string
  author: string
  publisher?: string
  listPrice?: number
  taxRate?: number
  enabled?: boolean
  categoryId?: number
}) {
  return await http.post('/books', payload)
}

export async function updateBook(id: string | number, payload: Partial<{
  isbn13: string
  internalSku: string
  title: string
  author: string
  publisher?: string
  listPrice?: number
  taxRate?: number
  enabled?: boolean
  categoryId?: number
}>) {
  return await http.put(`/books/${id}`, payload)
}

export async function getBook(id: string | number) {
  return await http.get(`/books/${id}`)
}
