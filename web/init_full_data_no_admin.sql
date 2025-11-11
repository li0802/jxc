-- ===============================================
--  Bookshop ERP 初始化数据（无管理员用户）
--  生成时间: 2025-11-11 14:50:20
-- ===============================================

USE bookshop;
SET FOREIGN_KEY_CHECKS=0;

-- ===== 分类 =====
INSERT INTO categories (name, parent_id) VALUES
('玄幻小说',NULL),('都市小说',NULL),('科幻小说',NULL),('历史小说',NULL),('轻小说',NULL);

-- ===== 供应商 =====
INSERT INTO suppliers (name, contact, phone, email, tax_no, address, payment_terms, is_active) VALUES
('阅文集团','编辑部','021-88886666','editor@yuewen.com','91310000MA1K123X','上海市浦东新区张江路88号','月结30天',1),
('起点中文网','审核部','021-66668888','check@qidian.com','91310000MA2K456Y','上海市浦东新区世博大道999号','现结',1),
('掌阅科技','客服中心','010-55556666','support@zhangyue.com','91110000MA7Z888Z','北京市朝阳区望京东路77号','月结60天',1);

-- ===== 仓库与门店 =====
INSERT INTO locations (code, name, type) VALUES
('WARE1','主仓库','WAREHOUSE'),
('STORE1','北京书城店','STORE'),
('STORE2','上海动漫城店','STORE');

-- ===== 图书 =====
INSERT INTO books (isbn13, internal_sku, title, author, publisher, list_price, tax_rate, enabled, category_id, tags, created_at, updated_at) VALUES
('9787559412234','SKU-DPCQ-01','斗破苍穹','天蚕土豆','阅文集团',59.80,0.06,1,1,JSON_ARRAY('玄幻','热血','经典'),NOW(),NOW()),
('9787559421144','SKU-WDQK-01','武动乾坤','天蚕土豆','阅文集团',59.80,0.06,1,1,JSON_ARRAY('玄幻','修炼','成长'),NOW(),NOW()),
('9787559438876','SKU-DLZC-01','大主宰','天蚕土豆','阅文集团',69.80,0.06,1,1,JSON_ARRAY('玄幻','少年','热血'),NOW(),NOW()),
('9787559450076','SKU-YZ-01','元尊','天蚕土豆','阅文集团',65.00,0.06,1,1,JSON_ARRAY('玄幻','力量','热血'),NOW(),NOW()),
('9787020166900','SKU-ZTJ-01','择天记','猫腻','阅文集团',55.00,0.06,1,1,JSON_ARRAY('玄幻','命运','天道'),NOW(),NOW()),
('9787020166901','SKU-ZT-01','遮天','辰东','起点中文网',79.00,0.06,1,1,JSON_ARRAY('修仙','热血','长篇'),NOW(),NOW()),
('9787020166902','SKU-WMSJ-01','完美世界','辰东','起点中文网',85.00,0.06,1,1,JSON_ARRAY('玄幻','冒险','修炼'),NOW(),NOW()),
('9787020166903','SKU-XZHNX-01','雪中悍刀行','烽火戏诸侯','阅文集团',68.00,0.06,1,4,JSON_ARRAY('历史','武侠','热血'),NOW(),NOW());

-- ===== 客户 =====
INSERT INTO customers (name, phone, email, level, points, is_active, created_at) VALUES
('张三','13800001111','zhangsan@example.com','黄金会员',1200,1,NOW()),
('李四','13900002222','lisi@example.com','白银会员',860,1,NOW()),
('王五','13600003333','wangwu@example.com','普通会员',300,1,NOW());

-- ===== 库存余额 =====
INSERT INTO stock_balance (book_id, location_id, qty, avg_cost) VALUES
(1,1,300,30.00),(2,1,250,32.00),(3,1,200,33.00),(4,1,150,35.00),
(5,1,100,28.00),(6,1,180,40.00),(7,1,160,42.00),(8,1,120,36.00);

-- ===== 采购单 =====
INSERT INTO purchase_orders (po_no, supplier_id, status, currency, tax_rate, created_by, created_at, approved_by, approved_at) VALUES
('PO20251101',1,'APPROVED','CNY',0.06,1,NOW(),1,NOW()),
('PO20251102',2,'APPROVED','CNY',0.06,1,NOW(),1,NOW());

INSERT INTO purchase_order_items (po_id, book_id, qty, unit_cost, discount, tax_rate) VALUES
(1,1,200,30.00,0.00,0.06),(1,2,150,32.00,0.00,0.06),(1,3,120,33.00,0.00,0.06),
(2,6,100,40.00,0.00,0.06),(2,7,80,42.00,0.00,0.06);

-- ===== 收货单 =====
INSERT INTO grn (grn_no, po_id, location_id, received_by, received_at) VALUES
('GRN20251101',1,1,1,NOW()),('GRN20251102',2,1,1,NOW());

INSERT INTO grn_items (grn_id, book_id, qty, unit_cost) VALUES
(1,1,200,30.00),(1,2,150,32.00),(2,6,100,40.00),(2,7,80,42.00);

-- ===== 应付账款 & 付款 =====
INSERT INTO ap_bills (supplier_id, grn_id, amount, balance, due_date, status, created_at) VALUES
(1,1,15600.00,0.00,'2025-12-10','PAID',NOW()),
(2,2,7840.00,7840.00,'2025-12-15','OPEN',NOW());

INSERT INTO payments_out (bill_id, amount, method, paid_at) VALUES
(1,15600.00,'BANK',NOW());

-- ===== 销售单 =====
INSERT INTO sales_orders (so_no, customer_id, location_id, status, created_by, created_at) VALUES
('SO20251101',1,2,'CONFIRMED',1,NOW()),
('SO20251102',2,3,'CONFIRMED',1,NOW());

INSERT INTO sales_order_items (so_id, book_id, qty, unit_price, discount, tax_rate) VALUES
(1,1,2,59.80,0.00,0.06),(1,3,1,69.80,0.00,0.06),
(2,6,1,79.00,0.00,0.06),(2,8,1,68.00,0.00,0.06);

-- ===== 发票 & 应收账款 =====
INSERT INTO invoices (so_id, invoice_no, total_amount, issued_at) VALUES
(1,'INV20251101',189.40,NOW()),(2,'INV20251102',147.00,NOW());

INSERT INTO ar_bills (customer_id, so_id, amount, balance, due_date, status, created_at) VALUES
(1,1,189.40,0.00,'2025-12-05','PAID',NOW()),(2,2,147.00,147.00,'2025-12-10','OPEN',NOW());

INSERT INTO payments_in (bill_id, amount, method, received_at) VALUES
(1,189.40,'CARD',NOW());

-- ===== 库存流水 =====
INSERT INTO stock_ledger (event_time, book_id, location_id, qty_change, cost, reason, ref_type, ref_id) VALUES
(NOW(),1,1,-2,30.00,'SO','sales_orders',1),
(NOW(),3,1,-1,33.00,'SO','sales_orders',1),
(NOW(),6,1,-1,40.00,'SO','sales_orders',2),
(NOW(),8,1,-1,36.00,'SO','sales_orders',2),
(NOW(),1,1,200,30.00,'GRN','purchase_orders',1),
(NOW(),6,1,100,40.00,'GRN','purchase_orders',2);

-- ===== 库存调整 =====
INSERT INTO inventory_adjustments (location_id, reason, note, created_by, created_at) VALUES
(1,'GAIN','盘点多出一本斗破苍穹',1,NOW());

INSERT INTO inventory_adjustment_items (adjustment_id, book_id, qty_change) VALUES
(1,1,1);

SET FOREIGN_KEY_CHECKS=1;
