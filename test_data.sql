-- 天福企业管理系统测试数据
-- 使用前先执行 tianfu.sql，再执行本脚本
-- 测试账号的用户名和密码相同，便于测试

USE tianfu;

-- 测试员工：HR、采购经理、采购专员、运营经理、运营专员、仓储经理、仓管员
INSERT INTO employee
(id, emp_no, name, phone, email, dept_id, role, status, hire_date, created_by)
VALUES
(2, 'E0002', '李经理', '13800138010', 'hr@tianfu.com', 2, 'MANAGER', 'ACTIVE', '2026-12-18', 1),
(3, 'E0003', '采购经理', '13800138011', 'pur@tianfu.com', 3, 'MANAGER', 'ACTIVE', '2026-12-18', 2),
(4, 'E0004', '采购员', '13800138012', 'purstaff@tianfu.com', 3, 'STAFF', 'ACTIVE', '2026-12-18', 2),
(5, 'E0005', '运营经理', '13800138013', 'ops@tianfu.com', 4, 'MANAGER', 'ACTIVE', '2026-12-18', 2),
(6, 'E0006', '运营专员', '13800138014', 'opsstaff@tianfu.com', 4, 'STAFF', 'ACTIVE', '2026-12-18', 2),
(7, 'E0007', '仓储经理', '13800138015', 'log@tianfu.com', 5, 'MANAGER', 'ACTIVE', '2026-12-18', 2),
(8, 'E0008', '仓管员', '13800138016', 'logstaff@tianfu.com', 5, 'STAFF', 'ACTIVE', '2026-12-18', 2);

INSERT INTO account
(id, username, password, employee_id, status)
VALUES
(2, 'HrManager2026', 'HrManager2026', 2, 'ACTIVE'),
(3, 'PurManager2026', 'PurManager2026', 3, 'ACTIVE'),
(4, 'PurStaff2026', 'PurStaff2026', 4, 'ACTIVE'),
(5, 'OpsManager2026', 'OpsManager2026', 5, 'ACTIVE'),
(6, 'OpsStaff2026', 'OpsStaff2026', 6, 'ACTIVE'),
(7, 'LogManager2026', 'LogManager2026', 7, 'ACTIVE'),
(8, 'LogStaff2026', 'LogStaff2026', 8, 'ACTIVE');

INSERT INTO employment_history
(employee_id, event_type, event_date, dept_id, operator_id, remark)
VALUES
(2, 'HIRE', NOW(), 2, 1, '测试数据初始化：HR'),
(3, 'HIRE', NOW(), 3, 2, '测试数据初始化：采购经理'),
(4, 'HIRE', NOW(), 3, 2, '测试数据初始化：采购专员'),
(5, 'HIRE', NOW(), 4, 2, '测试数据初始化：运营经理'),
(6, 'HIRE', NOW(), 4, 2, '测试数据初始化：运营专员'),
(7, 'HIRE', NOW(), 5, 2, '测试数据初始化：仓储经理'),
(8, 'HIRE', NOW(), 5, 2, '测试数据初始化：仓管员');

-- 测试供应商
INSERT INTO supplier (id, name, contact, phone, address, status) VALUES
(1, '东莞茶山饮料供应站', '陈经理', '13800138001', '东莞市茶山镇', 'ACTIVE'),
(2, '广州南沙食品有限公司', '李经理', '13800138002', '广州市南沙区', 'ACTIVE');

-- 测试商品
INSERT INTO product (id, code, name, category, unit, purchase_price, sale_price, status) VALUES
(1, 'P0001', '矿泉水 550ml', '饮料', '瓶', 1.20, 2.00, 'ACTIVE'),
(2, 'P0002', '可乐 330ml', '饮料', '罐', 1.80, 3.00, 'ACTIVE'),
(3, 'P0003', '薯片 原味 70g', '零食', '袋', 3.50, 6.00, 'ACTIVE');

-- 测试门店
INSERT INTO store (id, code, name, region, address, contact, phone, status) VALUES
(1, 'S0001', '天福便利店南城店', '东莞', '东莞市南城区', '刘店长', '13900139001', 'ACTIVE'),
(2, 'S0002', '天福便利店东城店', '东莞', '东莞市东城区', '黄店长', '13900139002', 'ACTIVE');

-- 测试库存
INSERT INTO inventory (product_id, qty) VALUES
(1, 100), (2, 100), (3, 100);
