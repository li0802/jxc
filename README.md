# 书店进销存前端（Vue3 + Vite + Element Plus）

- 登录 / JWT 对接后端
- 仪表盘：趋势折线图 + 环形图 + 统计卡片
- 采购：采购订单 CRUD（创建时调用后端，后端回写 totalAmount 并生成 AP）、供应商 CRUD + Excel 导入 / CSV 导出
- 销售：订单草稿→完成，完成时后端扣减库存并生成 AR
- 库存：查询、低库存预警
- 应收应付：对接 /finance/ar, /finance/ap
- 报表：/reports/daily, /reports/monthly, /reports/pivot + 数据分析页
- 图书主数据：CRUD，ISBN/SKU 唯一校验在后端
- 权限：基于角色 + 前端 v-perm（按钮级控制），后端基于 Spring Security JWT

运行：

1. `npm install`
2. `npm run dev`
