Bookshop ERP Backend Suite v2.1 (Security + Pagination + Reports)

- JWT + @PreAuthorize 角色权限
- 分页与筛选：/api/books?title=&author=
- 报表导出：GET /api/reports/ledger/export (CSV)

用法：先 /api/auth/login 获取 token，然后在请求头加 Authorization: Bearer <token>。
更新时间: 2025-11-11