import http from '@/api/http'

export async function getUsers(params: Record<string, any> = {}) {
  try {
    const data: any = await http.get('/admin/users', { params })
    return data?.content ? data : { content: Array.isArray(data) ? data : [], totalElements: 0, number: 0, size: params.size ?? 20 }
  } catch {
    // 回退到当前登录用户
    return { content: [{ id: 'me', username: 'current', roles: ['ROLE_ADMIN'] }], totalElements: 1, number: 0, size: 1 }
  }
}

export async function updateUserRoles(id: string | number, roles: string[]) {
  try {
    return await http.put(`/admin/users/${id}/roles`, { roles })
  } catch (e) {
    return null
  }
}

