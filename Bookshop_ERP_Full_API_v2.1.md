# 📘 Bookshop ERP 全业务 API 文档（v2.1 安全增强版）

> **版本**：2.1  
> **框架**：Spring Boot 3 + JPA + JWT  
> **特性**：JWT 鉴权、角色权限（`@PreAuthorize`）、分页与筛选、CSV 报表导出、AP/AR、发票、退货、调拨  
> **统一返回**：`ApiResponse{ code, message, data }`

---

## 0. 认证与权限

### 0.1 登录获取 Token
`POST /api/auth/login`

**请求体**
```json
{ "username": "admin", "password": "admin" }
```

**响应**
```json
{ "code":"OK","message":"success","data":{"token":"<JWT>"}} 
```

**说明**
- 其余 `/api/**` 均需带请求头：`Authorization: Bearer <JWT>`  
- 示例 Token 含角色：`ROLE_ADMIN, ROLE_USER`  
- 角色规则（默认）：读接口 `ADMIN/USER`；写接口 `ADMIN`

---

## 1. 公共规范

### 1.1 分页参数（如适用）
- `page`：页码（从 0 开始，默认 0）
- `size`：每页数量（默认 20）

### 1.2 统一返回体
```json
{
  "code": "OK",
  "message": "success",
  "data": {}
}
```

### 1.3 错误码
| code | 含义 |
|---|---|
| OK | 成功 |
| BAD_REQUEST | 业务/参数错误（如库存不足） |
| VALIDATION_ERROR | 字段校验失败 |
| INTERNAL_ERROR | 服务器异常 |

---

## 2. 主数据：图书（Books）

### 2.1 分页查询（含模糊筛选）
`GET /api/books?page=0&size=20&title=&author=`  
**权限**：ADMIN/USER

**响应**
- `data` 为 Spring 分页对象：`content`, `totalElements`, `totalPages`, `size`, `number` 等

### 2.2 新增图书
`POST /api/books`  
**权限**：ADMIN

**请求体**
```json
{
  "isbn13":"9781234567890",
  "internalSku":"BK-001",
  "title":"Spring 实战",
  "author":"Martin",
  "publisher":"TechPress",
  "listPrice":88.0,
  "taxRate":0.13,
  "enabled":true,
  "categoryId":1
}
```

### 2.3 查看详情
`GET /api/books/{id}`  （ADMIN/USER）

### 2.4 修改 / 2.5 删除
`PUT /api/books/{id}` / `DELETE /api/books/{id}` （ADMIN）

---

## 3. 销售（Sales）

> **说明**：SO 创建为 **DRAFT**；`confirm` 时扣减库存 + 自动生成**发票**与**AR**。

### 3.1 创建销售订单（DRAFT）
`POST /api/sales/orders` （ADMIN）  
**请求体**
```json
{
  "customerId": 1,
  "locationId": 1,
  "items": [
    { "bookId": 1, "qty": 2, "unitPrice": 88.0, "discount": 0, "taxRate": 0.13 }
  ]
}
```

**响应示例（节选）**
```json
{
  "data": {
    "id": 101,
    "soNo": "SO200001",
    "status": "DRAFT",
    "items": [ ... ]
  }
}
```

### 3.2 确认销售订单
`POST /api/sales/orders/{id}/confirm` （ADMIN）  
**效果**：扣减库存、生成发票（Invoice）与应收（AR Bill）

---

## 4. 采购收货（GRN）

> **说明**：GRN 收货入库 + 自动生成**应付（AP Bill）**。

### 4.1 收货
`POST /api/purchase/grn` （ADMIN）  
**请求体**
```json
{
  "poId": 1001,
  "locationId": 1,
  "items": [
    { "bookId": 1, "qty": 10, "unitCost": 50.0 }
  ]
}
```

**响应（节选）**
```json
{
  "data": {
    "id": 3001,
    "grnNo": "GRN300001",
    "items": [ ... ]
  }
}
```

---

## 5. 发票（Invoice）

### 5.1 生成销售发票
`POST /api/invoices` （ADMIN）  
**请求体**
```json
{ "soId": 101 }
```
**说明**：内部会汇总订单明细（`qty * unitPrice`）形成 `totalAmount`。

---

## 6. 应收 AR（Accounts Receivable）

### 6.1 新建应收账单（手工）
`POST /api/ar/bills` （ADMIN）  
**请求体**
```json
{
  "customerId": 1,
  "soId": 101,
  "amount": 176.0,
  "dueDate": "2025-12-31"
}
```

### 6.2 收款（回写余额与状态）
`POST /api/ar/payments` （ADMIN）  
**请求体**
```json
{ "billId": 5001, "amount": 50.0, "method": "CASH" }
```

### 6.3 分页查询（按状态筛选）
`GET /api/ar/bills?status=OPEN&page=0&size=20` （ADMIN/USER）

**状态**：`OPEN / PARTIAL / PAID / VOID`

---

## 7. 应付 AP（Accounts Payable）

### 7.1 新建应付账单（手工）
`POST /api/ap/bills` （ADMIN）  
**请求体**
```json
{
  "supplierId": 10,
  "grnId": 3001,
  "amount": 500.0,
  "dueDate": "2025-12-31"
}
```

### 7.2 付款（回写余额与状态）
`POST /api/ap/payments` （ADMIN）  
**请求体**
```json
{ "billId": 6001, "amount": 200.0, "method": "BANK" }
```

### 7.3 分页查询（按状态筛选）
`GET /api/ap/bills?status=OPEN&page=0&size=20` （ADMIN/USER）

---

## 8. 退货（Returns）

### 8.1 采购退货（库存减少）
`POST /api/returns/purchase` （ADMIN）  
**请求体**
```json
{
  "supplierId": 10,
  "locationId": 1,
  "items": [
    { "bookId": 1, "qty": 1, "unitCost": 50.0 }
  ]
}
```

### 8.2 销售退货（库存增加）
`POST /api/returns/sales` （ADMIN）  
**请求体**
```json
{
  "soId": 101,
  "locationId": 1,
  "items": [
    { "bookId": 1, "qty": 1, "unitPrice": 88.0 }
  ]
}
```

---

## 9. 调拨（Transfers）

> **说明**：两阶段：`ship` 扣源库 → `receive` 加目标库。

### 9.1 创建调拨单（DRAFT）
`POST /api/transfers` （ADMIN）  
**请求体**
```json
{
  "fromLocationId": 1,
  "toLocationId": 2,
  "items": [
    { "bookId": 1, "qty": 2 }
  ]
}
```

### 9.2 发货 / 9.3 收货
`POST /api/transfers/{id}/ship` （ADMIN）  
`POST /api/transfers/{id}/receive` （ADMIN）

---

## 10. 报表（Reports）

### 10.1 库存台账分页
`GET /api/reports/ledger?page=0&size=20` （ADMIN/USER）

**响应字段（节选）**：`id, eventTime, bookId, locationId, qtyChange, cost, reason, refType, refId`

### 10.2 导出库存台账 CSV
`GET /api/reports/ledger/export` （ADMIN）  
**下载**：`stock_ledger.csv`

---

## 11. 示例 Curl

### 11.1 登录并设置变量
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' | jq -r '.data.token')
```

### 11.2 分页查书
```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/books?page=0&size=10&title=Java&author="
```

### 11.3 导出台账 CSV
```bash
curl -L -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/reports/ledger/export" -o stock_ledger.csv
```

---

## 12. 角色与权限矩阵（摘要）

| 模块 | 接口 | 权限 |
|---|---|---|
| 认证 | `/api/auth/login` | ALL |
| 图书 | GET（分页/详情） | ADMIN/USER |
| 图书 | POST/PUT/DELETE | ADMIN |
| 销售 | 创建/确认 | ADMIN |
| 采购 | GRN 收货 | ADMIN |
| 发票 | 生成 | ADMIN |
| AR | POST 支持创建/收款 | ADMIN |
| AR | GET 列表 | ADMIN/USER |
| AP | POST 支持创建/付款 | ADMIN |
| AP | GET 列表 | ADMIN/USER |
| 退货 | 采购退/销售退 | ADMIN |
| 调拨 | 创建/发货/收货 | ADMIN |
| 报表 | 台账分页 | ADMIN/USER |
| 报表 | 台账导出 | ADMIN |

---

## 13. 备注与扩展建议
- 金额精度建议使用 `BigDecimal` 与固定小数位；当前示例为 `Double` 简化演示。  
- 可拓展筛选：按时间区间、编号、仓库、客户/供应商等。  
- 可拓展导出：AR/AP/销售/按仓结存（CSV/XLSX/PDF）。  
- 可拓展鉴权：接入用户体系与 RBAC，细化到模块/字段级。

