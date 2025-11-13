# Bookstore ERP Backend (Spring Boot, MySQL, JWT)

已包含模块：
- 登录认证（JWT）：/api/auth/login, /api/auth/register（初始化 admin/admin, staff/123456）
- 用户表：users（角色：admin / staff）
- 图书主数据：/api/books（分页、模糊搜索、ISBN/SKU 唯一校验）
- 供应商管理：/api/suppliers
- 仪表盘统计：/api/dashboard/stats
- 采购订单：/api/purchase/orders （创建时计算 totalAmount 并生成 AP 记录，顺带入库）
- 销售订单：/api/sales/orders （草稿→完成 时扣减库存并生成 AR 记录）
- 应收 AR：/api/finance/ar
- 应付 AP：/api/finance/ap
- 报表：/api/reports/daily, /api/reports/monthly
- 导入导出：/api/import-export/suppliers/import, /api/import-export/suppliers/export

## 运行步骤

1. 创建数据库：

   CREATE DATABASE bookstore_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

2. 根据实际情况修改 `src/main/resources/application.properties` 中的 MySQL 账号密码。

3. 启动：

   mvn spring-boot:run

4. 访问：

   - Swagger UI: http://localhost:8080/swagger-ui.html
   - 登录接口: POST /api/auth/login

   登录账号：
   - 管理员：admin / admin
   - 员工：staff / 123456
