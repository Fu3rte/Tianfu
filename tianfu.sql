-- 天福企业管理系统数据库脚本
-- 数据库：tianfu
-- 字符集：utf8mb4

CREATE DATABASE IF NOT EXISTS tianfu
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE tianfu;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sales_order_item;
DROP TABLE IF EXISTS sales_order;
DROP TABLE IF EXISTS purchase_order_item;
DROP TABLE IF EXISTS purchase_order;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS store;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS supplier;
DROP TABLE IF EXISTS employment_history;
DROP TABLE IF EXISTS account;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS department;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE department (
  id INT NOT NULL AUTO_INCREMENT,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(50) NOT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_department_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

CREATE TABLE employee (
  id INT NOT NULL AUTO_INCREMENT,
  emp_no VARCHAR(20) NOT NULL,
  name VARCHAR(50) NOT NULL,
  phone VARCHAR(20) NOT NULL DEFAULT '',
  email VARCHAR(50) NOT NULL DEFAULT '',
  dept_id INT NOT NULL,
  role VARCHAR(20) NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  hire_date DATE DEFAULT NULL,
  leave_date DATE DEFAULT NULL,
  created_by INT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_employee_emp_no (emp_no),
  KEY idx_employee_dept (dept_id),
  KEY idx_employee_role (role),
  KEY idx_employee_status (status),
  CONSTRAINT fk_employee_dept FOREIGN KEY (dept_id) REFERENCES department (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工档案表';

CREATE TABLE account (
  id INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  employee_id INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_account_username (username),
  UNIQUE KEY uk_account_employee (employee_id),
  CONSTRAINT fk_account_employee FOREIGN KEY (employee_id) REFERENCES employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录账号表';

CREATE TABLE employment_history (
  id INT NOT NULL AUTO_INCREMENT,
  employee_id INT NOT NULL,
  event_type VARCHAR(20) NOT NULL,
  event_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  dept_id INT DEFAULT NULL,
  operator_id INT DEFAULT NULL,
  remark VARCHAR(200) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_history_employee (employee_id),
  CONSTRAINT fk_history_employee FOREIGN KEY (employee_id) REFERENCES employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工履历表';

CREATE TABLE supplier (
  id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  contact VARCHAR(50) NOT NULL DEFAULT '',
  phone VARCHAR(20) NOT NULL DEFAULT '',
  address VARCHAR(200) NOT NULL DEFAULT '',
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_supplier_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

CREATE TABLE product (
  id INT NOT NULL AUTO_INCREMENT,
  code VARCHAR(20) DEFAULT NULL,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(30) NOT NULL DEFAULT '其他',
  unit VARCHAR(10) NOT NULL DEFAULT '件',
  purchase_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  sale_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_product_code (code),
  UNIQUE KEY uk_product_name (name),
  KEY idx_product_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE store (
  id INT NOT NULL AUTO_INCREMENT,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(100) NOT NULL,
  region VARCHAR(50) NOT NULL DEFAULT '',
  address VARCHAR(200) NOT NULL DEFAULT '',
  contact VARCHAR(50) NOT NULL DEFAULT '',
  phone VARCHAR(20) NOT NULL DEFAULT '',
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_store_code (code),
  UNIQUE KEY uk_store_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

CREATE TABLE inventory (
  id INT NOT NULL AUTO_INCREMENT,
  product_id INT NOT NULL,
  qty INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_inventory_product (product_id),
  CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

CREATE TABLE purchase_order (
  id INT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL,
  supplier_id INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING_RECEIPT',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  dept_id INT NOT NULL,
  created_by INT NOT NULL,
  assignee_id INT DEFAULT NULL,
  receive_assignee_id INT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  received_by INT DEFAULT NULL,
  received_at DATETIME DEFAULT NULL,
  remark VARCHAR(200) NOT NULL DEFAULT '',
  PRIMARY KEY (id),
  UNIQUE KEY uk_purchase_order_no (order_no),
  KEY idx_po_status (status),
  KEY idx_po_dept (dept_id),
  KEY idx_po_supplier (supplier_id),
  KEY idx_po_receive_assignee (receive_assignee_id),
  CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

CREATE TABLE purchase_order_item (
  id INT NOT NULL AUTO_INCREMENT,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  qty INT NOT NULL,
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (id),
  KEY idx_poi_order (order_id),
  CONSTRAINT fk_poi_order FOREIGN KEY (order_id) REFERENCES purchase_order (id) ON DELETE CASCADE,
  CONSTRAINT fk_poi_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';

CREATE TABLE sales_order (
  id INT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL,
  store_id INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING_SHIP',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total_cost DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '成交时商品采购成本总额',
  dept_id INT NOT NULL,
  created_by INT NOT NULL,
  assignee_id INT DEFAULT NULL,
  ship_assignee_id INT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  shipped_by INT DEFAULT NULL,
  shipped_at DATETIME DEFAULT NULL,
  remark VARCHAR(200) NOT NULL DEFAULT '',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sales_order_no (order_no),
  KEY idx_so_status (status),
  KEY idx_so_dept (dept_id),
  KEY idx_so_store (store_id),
  KEY idx_so_ship_assignee (ship_assignee_id),
  CONSTRAINT fk_so_store FOREIGN KEY (store_id) REFERENCES store (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店要货/销售单表';

CREATE TABLE sales_order_item (
  id INT NOT NULL AUTO_INCREMENT,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  qty INT NOT NULL,
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (id),
  KEY idx_soi_order (order_id),
  CONSTRAINT fk_soi_order FOREIGN KEY (order_id) REFERENCES sales_order (id) ON DELETE CASCADE,
  CONSTRAINT fk_soi_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售单明细表';

-- 基础部门
INSERT INTO department (id, code, name, sort_no) VALUES
(1, 'GM', '总经办', 1),
(2, 'HR', '人力资源部', 2),
(3, 'PUR', '采购部', 3),
(4, 'OPS', '运营部', 4),
(5, 'LOG', '仓储物流部', 5);

-- 初始老板账号
INSERT INTO employee
(id, emp_no, name, phone, email, dept_id, role, status, hire_date, created_by)
VALUES
(1, 'E0001', '陈总', '15900109456', 'Cqm2026@qq.com', 1, 'BOSS', 'ACTIVE', '2026-01-01', NULL);

INSERT INTO account
(id, username, password, employee_id, status)
VALUES
(1, 'Cqm12345', 'Cqm12345', 1, 'ACTIVE');

INSERT INTO employment_history
(employee_id, event_type, event_date, dept_id, operator_id, remark)
VALUES
(1, 'HIRE', '2026-01-01 09:00:00', 1, 1, '系统初始化预置老板账号');

-- 库存初始为空；供应商、商品、门店由系统用户自行创建或通过 UTF-8 制表符分隔的 TXT 导入。
