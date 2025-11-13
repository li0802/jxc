-- 可重复执行的数据装载：先清空相关表，避免主键重复
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE purchase_order_items;
TRUNCATE TABLE purchase_orders;
TRUNCATE TABLE sales_order_items;
TRUNCATE TABLE sales_orders;
TRUNCATE TABLE ap_records;
TRUNCATE TABLE ar_records;
TRUNCATE TABLE supplier_books;
TRUNCATE TABLE books;
TRUNCATE TABLE suppliers;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户（密码为 BCrypt 加密：admin / 123456）
INSERT INTO users (id, username, password, name, role) VALUES
(1, 'admin', '$2b$12$EmXFCRonTrN3SRcHihvXX.L9A1g3ci05wyMwvxrDyGa523zcl9Wma', '管理员', 'admin'),
(2, 'staff', '$2b$12$xCXb6UK8AKgpcenbOEw2BeTRDg318kPZ4Qrsl6XdH1fgsM/6KOIr.', '员工用户', 'staff');

-- 供应商
INSERT INTO suppliers (id, name, address, phone) VALUES
(1, '华南图书供应商', '广州天河路 88 号', '020-88886666'),
(2, '华北出版发行中心', '北京朝阳区 100 号', '010-66668888'),
(3, '本地小型供货商', '本市老城区 23 号', '0755-12345678');

-- 图书主数据（字段保持与表结构一致）
INSERT INTO books (id, isbn, sku, title, author, price, stock) VALUES
(1, '9787302519001', 'BK0001', '深入理解计算机系统', 'Randal E. Bryant', 128.00, 50),
(2, '9787111128069', 'BK0002', '算法导论', 'Thomas H. Cormen', 168.00, 30),
(3, '9787115428028', 'BK0003', 'Java 核心技术卷 I', 'Cay S. Horstmann', 139.00, 40),
(4, '9787115449559', 'BK0004', '深入理解 Java 虚拟机', '周志明', 99.00, 20),
(5, '9787115488862', 'BK0005', 'Python 编程从入门到实践', 'Eric Matthes', 89.00, 60);

-- 供应商-图书目录绑定
INSERT INTO supplier_books (id, supplier_id, book_id, vendor_sku, last_cost, lead_time_days, is_active) VALUES
(1, 1, 1, 'V-0001', 110.00, 3, 1),
(2, 1, 2, 'V-0002', 140.00, 5, 1),
(3, 2, 3, 'N-3001', 115.00, 4, 1),
(4, 2, 4, 'N-4001', 80.00, 6, 1);

-- 采购订单
INSERT INTO purchase_orders (code, supplier_id, receive_date, total_amount, status) VALUES
('CG20251101001', 1, '2025-11-01', 12800.00, '未付款'),
('CG20251102001', 2, '2025-11-02', 9600.00, '未付款'),
-- 含待导入新书（通过 ext_* 字段记录，book_id 先为空）
('CG20251104001', 3, '2025-11-04', 15200.00, '未付款');

-- 采购明细
INSERT INTO purchase_order_items (id, order_code, book_id, qty, price) VALUES
(1, 'CG20251101001', 1, 30, 110.00),
(2, 'CG20251101001', 2, 20, 140.00),
(3, 'CG20251102001', 3, 20, 115.00),
(4, 'CG20251102001', 4, 30, 80.00);

-- 待导入的新书（book_id 为 NULL，使用 ext_* 字段暂存供应信息）
INSERT INTO purchase_order_items (
	id, order_code, book_id, qty, price,
	ext_isbn, ext_sku, ext_title, ext_author, ext_publisher, ext_list_price
) VALUES
(5, 'CG20251104001', NULL, 25, 90.00,
 NULL, 'NEW-001', '领域驱动设计', 'Eric Evans', '机械工业出版社', 118.00),
(6, 'CG20251104001', NULL, 15, 95.00,
 '9787120000000', NULL, 'Rust 程序设计', '张三', '电子工业出版社', 128.00);

-- 销售订单
INSERT INTO sales_orders (code, created_at, status, amount) VALUES
('SO20251103001', '2025-11-03 10:15:00', '完成', 2580.00),
('SO20251103002', '2025-11-03 15:20:00', '草稿', 1280.00);

-- 销售明细
INSERT INTO sales_order_items (id, order_code, book_id, qty, price) VALUES
(1, 'SO20251103001', 1, 5, 128.00),
(2, 'SO20251103001', 5, 10, 89.00),
(3, 'SO20251103002', 3, 4, 139.00);

-- AR（应收）
INSERT INTO ar_records (id, sales_order_code, amount, status, created_at, paid_at) VALUES
(1, 'SO20251103001', 2580.00, '未收款', '2025-11-03 10:16:00', NULL);

-- AP（应付）
INSERT INTO ap_records (id, purchase_order_code, amount, status, created_at, paid_at) VALUES
(1, 'CG20251101001', 12800.00, '未付款', '2025-11-01 09:00:00', NULL),
(2, 'CG20251102001', 9600.00, '未付款', '2025-11-02 09:00:00', NULL);
