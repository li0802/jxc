-- Schema for Bookstore ERP (enhanced with cascades and PO item details)
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  name VARCHAR(100),
  role VARCHAR(20),
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS suppliers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(200) NOT NULL,
  address VARCHAR(255),
  phone VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS books (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  isbn VARCHAR(50),
  sku VARCHAR(50),
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255),
  price DECIMAL(10,2),
  stock INT DEFAULT 0,
  UNIQUE KEY uk_books_sku (sku),
  UNIQUE KEY uk_books_isbn (isbn)
);

-- 盘点主表：按门店整体盘点，不区分仓库
CREATE TABLE IF NOT EXISTS stock_counts (
  code VARCHAR(50) PRIMARY KEY,                 -- 盘点单号，如 ST202511170001
  created_by VARCHAR(64),                       -- 创建人用户名
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(20) DEFAULT 'COUNTING',        -- DRAFT/COUNTING/PENDING_CONFIRM/FINISHED
  note VARCHAR(255),
  total_items INT DEFAULT 0,                    -- 本次盘点的品种数
  total_diff_qty INT DEFAULT 0,                 -- 总差异数量（盈为正、亏为负）
  total_diff_amount DECIMAL(12,2) DEFAULT 0     -- 按书价估算的差异金额
);

-- 盘点明细表：每本书在本次盘点中的记录
CREATE TABLE IF NOT EXISTS stock_count_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  count_code VARCHAR(50) NOT NULL,              -- 对应 stock_counts.code
  book_id BIGINT NOT NULL,                      -- 被盘点的书
  snapshot_qty INT NOT NULL DEFAULT 0,          -- 盘点开始时系统库存快照
  counted_qty INT NOT NULL DEFAULT 0,           -- 实盘数量
  diff_qty INT NOT NULL DEFAULT 0,              -- counted_qty - snapshot_qty
  snapshot_price DECIMAL(10,2),                 -- 盘点时单价
  diff_amount DECIMAL(12,2) DEFAULT 0,          -- diff_qty * snapshot_price
  note VARCHAR(255),
  CONSTRAINT fk_sci_count
    FOREIGN KEY (count_code) REFERENCES stock_counts(code)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_sci_book
    FOREIGN KEY (book_id) REFERENCES books(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_sci_count (count_code),
  INDEX idx_sci_book (book_id)
);

-- 库存调整流水：记录盘点等带来的库存增减，便于审计
CREATE TABLE IF NOT EXISTS stock_adjustments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  book_id BIGINT NOT NULL,
  change_qty INT NOT NULL,                      -- 正数=增加库存，负数=减少库存
  reason VARCHAR(50) NOT NULL,                  -- 比如 'STOCK_COUNT'
  ref_code VARCHAR(50),                         -- 关联单号，如 stock_counts.code
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR(64),
  note VARCHAR(255),
  CONSTRAINT fk_sa_book
    FOREIGN KEY (book_id) REFERENCES books(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_sa_book (book_id),
  INDEX idx_sa_ref (ref_code)
);

-- 供应商-图书 目录绑定表
CREATE TABLE IF NOT EXISTS supplier_books (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  supplier_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  vendor_sku VARCHAR(64),
  last_cost DECIMAL(10,2),
  lead_time_days INT DEFAULT 0,
  is_active TINYINT(1) DEFAULT 1,
  UNIQUE KEY uk_supplier_book (supplier_id, book_id),
  UNIQUE KEY uk_supplier_vendor_sku (supplier_id, vendor_sku),
  CONSTRAINT fk_sb_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_sb_book FOREIGN KEY (book_id) REFERENCES books(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS purchase_orders (
  code VARCHAR(50) PRIMARY KEY,
  supplier_id BIGINT NOT NULL,
  receive_date DATETIME,
  total_amount DECIMAL(12,2),
  status VARCHAR(20),
  CONSTRAINT fk_po_supplier
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 采购明细支持两种场景：
-- 1) 关联已存在的图书（book_id 非空）
-- 2) 供应商提供的新书先记录外部字段，后续一键导入主数据（book_id 为空 + ext_* 字段）
CREATE TABLE IF NOT EXISTS purchase_order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_code VARCHAR(50) NOT NULL,
  book_id BIGINT NULL,
  qty INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  -- 供应商明细（临时承载，便于导入主数据）
  ext_isbn VARCHAR(50),
  ext_sku VARCHAR(50),
  ext_title VARCHAR(255),
  ext_author VARCHAR(255),
  ext_publisher VARCHAR(255),
  ext_list_price DECIMAL(10,2),
  -- 指向供应商-图书绑定（可空；选中后自动回填 book_id）
  supplier_book_id BIGINT NULL,
  CONSTRAINT fk_poi_order
    FOREIGN KEY (order_code) REFERENCES purchase_orders(code)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_poi_book
    FOREIGN KEY (book_id) REFERENCES books(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_poi_supplier_book
    FOREIGN KEY (supplier_book_id) REFERENCES supplier_books(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_poi_order (order_code),
  INDEX idx_poi_book (book_id),
  INDEX idx_poi_supplier_book (supplier_book_id),
  INDEX idx_poi_ext_sku (ext_sku),
  INDEX idx_poi_ext_isbn (ext_isbn)
);

CREATE TABLE IF NOT EXISTS sales_orders (
  code VARCHAR(50) PRIMARY KEY,
  created_at DATETIME,
  status VARCHAR(20),
  amount DECIMAL(12,2)
);

CREATE TABLE IF NOT EXISTS sales_order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_code VARCHAR(50) NOT NULL,
  book_id BIGINT NOT NULL,
  qty INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_soi_order
    FOREIGN KEY (order_code) REFERENCES sales_orders(code)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_soi_book
    FOREIGN KEY (book_id) REFERENCES books(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_soi_order (order_code),
  INDEX idx_soi_book (book_id)
);

CREATE TABLE IF NOT EXISTS ar_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sales_order_code VARCHAR(50),
  amount DECIMAL(12,2),
  status VARCHAR(20),
  created_at DATETIME,
  paid_at DATETIME,
  CONSTRAINT fk_ar_so
    FOREIGN KEY (sales_order_code) REFERENCES sales_orders(code)
    ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_ar_so (sales_order_code)
);

CREATE TABLE IF NOT EXISTS ap_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  purchase_order_code VARCHAR(50),
  amount DECIMAL(12,2),
  status VARCHAR(20),
  created_at DATETIME,
  paid_at DATETIME,
  CONSTRAINT fk_ap_po
    FOREIGN KEY (purchase_order_code) REFERENCES purchase_orders(code)
    ON DELETE CASCADE ON UPDATE CASCADE,
  INDEX idx_ap_po (purchase_order_code)
);

-- 视图：待导入主数据的采购明细（book_id 为空）
CREATE OR REPLACE VIEW view_po_pending_books AS
SELECT id,
       order_code,
       ext_sku,
       ext_isbn,
       ext_title,
       ext_author,
       ext_publisher,
       ext_list_price
  FROM purchase_order_items
 WHERE book_id IS NULL
   AND (ext_sku IS NOT NULL OR ext_isbn IS NOT NULL);

-- 存储过程：从采购明细导入图书主数据，并回填 book_id
DELIMITER $$
CREATE PROCEDURE sp_import_books_from_po_items()
BEGIN
  -- 插入缺失书籍（按 SKU 优先，其次 ISBN）
  INSERT IGNORE INTO books(isbn, sku, title, author, price, stock)
  SELECT DISTINCT poi.ext_isbn, poi.ext_sku, COALESCE(poi.ext_title, ''), poi.ext_author, poi.ext_list_price, 0
    FROM purchase_order_items poi
    LEFT JOIN books b
      ON (b.sku IS NOT NULL AND poi.ext_sku IS NOT NULL AND b.sku = poi.ext_sku)
      OR (b.isbn IS NOT NULL AND poi.ext_isbn IS NOT NULL AND b.isbn = poi.ext_isbn)
   WHERE poi.book_id IS NULL
     AND (poi.ext_sku IS NOT NULL OR poi.ext_isbn IS NOT NULL)
     AND b.id IS NULL;

  -- 回填 book_id（按 SKU/ISBN 匹配）
  UPDATE purchase_order_items poi
  LEFT JOIN books b1 ON (poi.ext_sku IS NOT NULL AND b1.sku = poi.ext_sku)
  LEFT JOIN books b2 ON (poi.ext_sku IS NULL AND poi.ext_isbn IS NOT NULL AND b2.isbn = poi.ext_isbn)
     SET poi.book_id = COALESCE(b1.id, b2.id)
   WHERE poi.book_id IS NULL
     AND (poi.ext_sku IS NOT NULL OR poi.ext_isbn IS NOT NULL);

  -- 为回填后的明细建立供应商-图书绑定（若不存在）并同步 supplier_book_id
  INSERT IGNORE INTO supplier_books(supplier_id, book_id, vendor_sku, last_cost)
  SELECT po.supplier_id, poi.book_id, poi.ext_sku,
         COALESCE(poi.price, poi.ext_list_price)
    FROM purchase_order_items poi
    JOIN purchase_orders po ON po.code = poi.order_code
   WHERE poi.book_id IS NOT NULL;

  UPDATE purchase_order_items poi
  JOIN purchase_orders po ON po.code = poi.order_code
  JOIN supplier_books sb ON sb.supplier_id = po.supplier_id AND sb.book_id = poi.book_id
     SET poi.supplier_book_id = sb.id
   WHERE poi.book_id IS NOT NULL;
END $$
DELIMITER ;

-- 触发器：当选择 supplier_book_id 时，自动回填 book_id
DELIMITER $$
CREATE TRIGGER trg_poi_supplier_book_ins
BEFORE INSERT ON purchase_order_items FOR EACH ROW
BEGIN
  DECLARE v_book_id BIGINT;
  IF NEW.supplier_book_id IS NOT NULL THEN
    SELECT book_id INTO v_book_id FROM supplier_books WHERE id = NEW.supplier_book_id;
    SET NEW.book_id = v_book_id;
  END IF;
END $$

CREATE TRIGGER trg_poi_supplier_book_upd
BEFORE UPDATE ON purchase_order_items FOR EACH ROW
BEGIN
  DECLARE v_book_id2 BIGINT;
  IF NEW.supplier_book_id IS NOT NULL AND (OLD.supplier_book_id IS NULL OR NEW.supplier_book_id <> OLD.supplier_book_id) THEN
    SELECT book_id INTO v_book_id2 FROM supplier_books WHERE id = NEW.supplier_book_id;
    SET NEW.book_id = v_book_id2;
  END IF;
END $$
DELIMITER ;

SET FOREIGN_KEY_CHECKS = 1;
