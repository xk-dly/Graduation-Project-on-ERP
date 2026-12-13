-- ============================================================
-- erp_v2 20 系统管理种子数据
-- 部门 / 角色 / 权限 / 用户 / 角色权限 / 用户角色
-- 密码：admin=admin123，其余演示用户=123456
-- ============================================================

USE `erp_v2`;

-- 部门
INSERT INTO `sys_dept` (`id`, `record_id`, `parent_id`, `dept_code`, `dept_name`, `dept_type`, `sort_order`, `status`) VALUES
(1, MD5(UUID()), NULL, 'HQ', '集团总部', 1, 1, 1),
(2, MD5(UUID()), 1, 'SALES', '销售部', 2, 2, 1),
(3, MD5(UUID()), 1, 'PURCHASE', '采购部', 2, 3, 1),
(4, MD5(UUID()), 1, 'WAREHOUSE', '仓储部', 2, 4, 1),
(5, MD5(UUID()), 1, 'PRODUCTION', '生产部', 2, 5, 1),
(6, MD5(UUID()), 1, 'FINANCE', '财务部', 2, 6, 1),
(7, MD5(UUID()), 1, 'HR', '人事部', 2, 7, 1),
(8, MD5(UUID()), 1, 'QUALITY', '质检部', 2, 8, 1),
(9, MD5(UUID()), 1, 'RD', '研发部', 2, 9, 1);

-- 角色
INSERT INTO `sys_role` (`id`, `record_id`, `role_code`, `role_name`, `description`, `role_level`, `data_scope`, `status`, `is_builtin`, `sort_order`) VALUES
(1, MD5(UUID()), 'SUPER_ADMIN', '超级管理员', '全部权限，最高授权层级', 99, 1, 1, 1, 1),
(2, MD5(UUID()), 'SYS_ADMIN', '系统管理员', '系统管理模块权限', 90, 1, 1, 1, 2),
(3, MD5(UUID()), 'DEPT_MANAGER', '部门经理', '本部门数据与业务菜单', 50, 2, 1, 0, 3),
(4, MD5(UUID()), 'STAFF', '普通员工', '本部门业务操作', 10, 4, 1, 0, 4),
(5, MD5(UUID()), 'VIEWER', '只读用户', '只读查询', 5, 4, 1, 0, 5);

-- 权限：8 个目录
INSERT INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(100, MD5(UUID()), NULL, 'system', '系统管理', 1, 'system', '/system', 1, 1, 1),
(200, MD5(UUID()), NULL, 'masterdata', '基础数据', 1, 'masterdata', '/masterdata', 1, 2, 1),
(300, MD5(UUID()), NULL, 'hr', '员工与排班', 1, 'hr', '/hr', 1, 3, 1),
(400, MD5(UUID()), NULL, 'purchase', '采购管理', 1, 'purchase', '/purchase', 1, 4, 1),
(500, MD5(UUID()), NULL, 'inventory', '库存管理', 1, 'inventory', '/inventory', 1, 5, 1),
(600, MD5(UUID()), NULL, 'production', '生产管理', 1, 'production', '/production', 1, 6, 1),
(700, MD5(UUID()), NULL, 'finance', '成本与财务', 1, 'finance', '/finance', 1, 7, 1),
(800, MD5(UUID()), NULL, 'sales', '销售管理', 1, 'sales', '/sales', 1, 8, 1);

-- 权限：菜单
INSERT INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(101, MD5(UUID()), 100, 'system:user:list', '用户管理', 2, 'system', '/system/users', 1, 1, 1),
(102, MD5(UUID()), 100, 'system:role:list', '角色管理', 2, 'system', '/system/roles', 1, 2, 1),
(103, MD5(UUID()), 100, 'system:permission:list', '权限管理', 2, 'system', '/system/permissions', 1, 3, 1),
(104, MD5(UUID()), 100, 'system:dept:list', '部门管理', 2, 'system', '/system/depts', 1, 4, 1),
(105, MD5(UUID()), 100, 'system:log:list', '操作日志', 2, 'system', '/system/logs', 1, 5, 1),

(201, MD5(UUID()), 200, 'masterdata:category:list', '物料分类', 2, 'masterdata', '/masterdata/itemCategories', 1, 1, 1),
(202, MD5(UUID()), 200, 'masterdata:item:list', '物料管理', 2, 'masterdata', '/masterdata/items', 1, 2, 1),
(203, MD5(UUID()), 200, 'masterdata:bom:list', 'BOM 管理', 2, 'masterdata', '/masterdata/bom', 1, 3, 1),
(204, MD5(UUID()), 200, 'masterdata:process:list', '工序管理', 2, 'masterdata', '/masterdata/processes', 1, 4, 1),
(205, MD5(UUID()), 200, 'masterdata:route:list', '工艺路线', 2, 'masterdata', '/masterdata/processRoutes', 1, 5, 1),
(206, MD5(UUID()), 200, 'masterdata:workCenter:list', '工作中心', 2, 'masterdata', '/masterdata/workCenters', 1, 6, 1),
(207, MD5(UUID()), 200, 'masterdata:supplier:list', '供应商管理', 2, 'masterdata', '/masterdata/suppliers', 1, 7, 1),
(208, MD5(UUID()), 200, 'masterdata:warehouse:list', '仓库管理', 2, 'masterdata', '/masterdata/warehouses', 1, 8, 1),
(209, MD5(UUID()), 200, 'masterdata:location:list', '库位管理', 2, 'masterdata', '/masterdata/locations', 1, 9, 1),
(210, MD5(UUID()), 200, 'masterdata:import:list', '数据导入', 2, 'masterdata', '/masterdata/import', 1, 10, 1),
(211, MD5(UUID()), 200, 'masterdata:codingRule:list', '编码规则', 2, 'masterdata', '/masterdata/codingRules', 1, 11, 1),

(301, MD5(UUID()), 300, 'hr:employee:list', '员工管理', 2, 'hr', '/hr/employees', 1, 1, 1),
(302, MD5(UUID()), 300, 'hr:position:list', '职位管理', 2, 'hr', '/hr/positions', 1, 2, 1),
(303, MD5(UUID()), 300, 'hr:shift:list', '班次管理', 2, 'hr', '/hr/shifts', 1, 3, 1),
(304, MD5(UUID()), 300, 'hr:team:list', '班组管理', 2, 'hr', '/hr/teams', 1, 4, 1),
(305, MD5(UUID()), 300, 'hr:schedule:list', '排班管理', 2, 'hr', '/hr/schedules', 1, 5, 1),
(306, MD5(UUID()), 300, 'hr:attendance:list', '考勤管理', 2, 'hr', '/hr/attendance', 1, 6, 1),
(307, MD5(UUID()), 300, 'hr:salary:list', '工资管理', 2, 'hr', '/hr/salary', 1, 7, 1),

(401, MD5(UUID()), 400, 'purchase:requisition:list', '采购申请', 2, 'purchase', '/purchase/requisitions', 1, 1, 1),
(402, MD5(UUID()), 400, 'purchase:order:list', '采购订单', 2, 'purchase', '/purchase/orders', 1, 2, 1),
(403, MD5(UUID()), 400, 'purchase:receipt:list', '到货验收', 2, 'purchase', '/purchase/receipts', 1, 3, 1),
(404, MD5(UUID()), 400, 'purchase:price:list', '历史价格', 2, 'purchase', '/purchase/supplierPrices', 1, 4, 1),

(501, MD5(UUID()), 500, 'inventory:stock:list', '库存查询', 2, 'inventory', '/inventory/stock', 1, 1, 1),
(502, MD5(UUID()), 500, 'inventory:inbound:list', '入库管理', 2, 'inventory', '/inventory/inbound', 1, 2, 1),
(503, MD5(UUID()), 500, 'inventory:outbound:list', '出库管理', 2, 'inventory', '/inventory/outbound', 1, 3, 1),
(504, MD5(UUID()), 500, 'inventory:count:list', '盘点管理', 2, 'inventory', '/inventory/counts', 1, 4, 1),
(505, MD5(UUID()), 500, 'inventory:movement:list', '库存流水', 2, 'inventory', '/inventory/movements', 1, 5, 1),

(601, MD5(UUID()), 600, 'production:workOrder:list', '生产工单', 2, 'production', '/production/workOrders', 1, 1, 1),
(602, MD5(UUID()), 600, 'production:report:list', '生产报工', 2, 'production', '/production/reports', 1, 2, 1),
(603, MD5(UUID()), 600, 'production:completion:list', '完工入库', 2, 'production', '/production/completions', 1, 3, 1),
(604, MD5(UUID()), 600, 'production:equipment:list', '设备管理', 2, 'production', '/production/equipment', 1, 4, 1),
(605, MD5(UUID()), 600, 'production:statistics:list', '生产统计', 2, 'production', '/production/statistics', 1, 5, 1),

(701, MD5(UUID()), 700, 'finance:receivable:list', '应收管理', 2, 'finance', '/finance/receivables', 1, 1, 1),
(702, MD5(UUID()), 700, 'finance:payable:list', '应付管理', 2, 'finance', '/finance/payables', 1, 2, 1),
(703, MD5(UUID()), 700, 'finance:payment:list', '收付款', 2, 'finance', '/finance/payments', 1, 3, 1),
(704, MD5(UUID()), 700, 'finance:workOrderCost:list', '工单成本', 2, 'finance', '/finance/workOrderCosts', 1, 4, 1),
(705, MD5(UUID()), 700, 'finance:salesOrderCost:list', '订单成本', 2, 'finance', '/finance/salesOrderCosts', 1, 5, 1),
(706, MD5(UUID()), 700, 'finance:inventoryCost:list', '库存价值', 2, 'finance', '/finance/inventoryCost', 1, 6, 1),
(707, MD5(UUID()), 700, 'finance:transaction:list', '经营收支', 2, 'finance', '/finance/transactions', 1, 7, 1),
(708, MD5(UUID()), 700, 'finance:report:list', '财务报表', 2, 'finance', '/finance/reports', 1, 8, 1),

(801, MD5(UUID()), 800, 'sales:customer:list', '客户管理', 2, 'sales', '/sales/customers', 1, 1, 1),
(802, MD5(UUID()), 800, 'sales:order:list', '销售订单', 2, 'sales', '/sales/orders', 1, 2, 1);

-- 权限：系统管理按钮
INSERT INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `visible`, `sort_order`, `status`) VALUES
(1011, MD5(UUID()), 101, 'system:user:add', '新增用户', 3, 'system', 0, 1, 1),
(1012, MD5(UUID()), 101, 'system:user:edit', '编辑用户', 3, 'system', 0, 2, 1),
(1013, MD5(UUID()), 101, 'system:user:delete', '删除用户', 3, 'system', 0, 3, 1),
(1014, MD5(UUID()), 101, 'system:user:resetPwd', '重置密码', 3, 'system', 0, 4, 1),
(1015, MD5(UUID()), 101, 'system:user:audit', '审核用户', 3, 'system', 0, 5, 1),
(1021, MD5(UUID()), 102, 'system:role:add', '新增角色', 3, 'system', 0, 1, 1),
(1022, MD5(UUID()), 102, 'system:role:edit', '编辑角色', 3, 'system', 0, 2, 1),
(1023, MD5(UUID()), 102, 'system:role:delete', '删除角色', 3, 'system', 0, 3, 1),
(1024, MD5(UUID()), 102, 'system:role:grant', '角色授权', 3, 'system', 0, 4, 1),
(1031, MD5(UUID()), 103, 'system:permission:add', '新增权限', 3, 'system', 0, 1, 1),
(1032, MD5(UUID()), 103, 'system:permission:edit', '编辑权限', 3, 'system', 0, 2, 1),
(1033, MD5(UUID()), 103, 'system:permission:delete', '删除权限', 3, 'system', 0, 3, 1),
(1041, MD5(UUID()), 104, 'system:dept:add', '新增部门', 3, 'system', 0, 1, 1),
(1042, MD5(UUID()), 104, 'system:dept:edit', '编辑部门', 3, 'system', 0, 2, 1),
(1043, MD5(UUID()), 104, 'system:dept:delete', '删除部门', 3, 'system', 0, 3, 1);

-- 权限：基础数据按钮
INSERT INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `visible`, `sort_order`, `status`) VALUES
(2011, MD5(UUID()), 201, 'masterdata:category:add', '新增物料分类', 3, 'masterdata', 0, 1, 1),
(2012, MD5(UUID()), 201, 'masterdata:category:edit', '编辑物料分类', 3, 'masterdata', 0, 2, 1),
(2013, MD5(UUID()), 201, 'masterdata:category:delete', '删除物料分类', 3, 'masterdata', 0, 3, 1),
(2021, MD5(UUID()), 202, 'masterdata:item:add', '新增物料', 3, 'masterdata', 0, 1, 1),
(2022, MD5(UUID()), 202, 'masterdata:item:edit', '编辑物料', 3, 'masterdata', 0, 2, 1),
(2023, MD5(UUID()), 202, 'masterdata:item:delete', '删除物料', 3, 'masterdata', 0, 3, 1),
(2024, MD5(UUID()), 202, 'masterdata:item:import', '导入物料', 3, 'masterdata', 0, 4, 1),
(2031, MD5(UUID()), 203, 'masterdata:bom:add', '新增 BOM', 3, 'masterdata', 0, 1, 1),
(2032, MD5(UUID()), 203, 'masterdata:bom:edit', '编辑 BOM', 3, 'masterdata', 0, 2, 1),
(2033, MD5(UUID()), 203, 'masterdata:bom:delete', '删除 BOM', 3, 'masterdata', 0, 3, 1),
(2041, MD5(UUID()), 204, 'masterdata:process:add', '新增工序', 3, 'masterdata', 0, 1, 1),
(2042, MD5(UUID()), 204, 'masterdata:process:edit', '编辑工序', 3, 'masterdata', 0, 2, 1),
(2043, MD5(UUID()), 204, 'masterdata:process:delete', '删除工序', 3, 'masterdata', 0, 3, 1),
(2051, MD5(UUID()), 205, 'masterdata:route:add', '新增工艺路线', 3, 'masterdata', 0, 1, 1),
(2052, MD5(UUID()), 205, 'masterdata:route:edit', '编辑工艺路线', 3, 'masterdata', 0, 2, 1),
(2053, MD5(UUID()), 205, 'masterdata:route:delete', '删除工艺路线', 3, 'masterdata', 0, 3, 1),
(2061, MD5(UUID()), 206, 'masterdata:workCenter:add', '新增工作中心', 3, 'masterdata', 0, 1, 1),
(2062, MD5(UUID()), 206, 'masterdata:workCenter:edit', '编辑工作中心', 3, 'masterdata', 0, 2, 1),
(2063, MD5(UUID()), 206, 'masterdata:workCenter:delete', '删除工作中心', 3, 'masterdata', 0, 3, 1),
(2071, MD5(UUID()), 207, 'masterdata:supplier:add', '新增供应商', 3, 'masterdata', 0, 1, 1),
(2072, MD5(UUID()), 207, 'masterdata:supplier:edit', '编辑供应商', 3, 'masterdata', 0, 2, 1),
(2073, MD5(UUID()), 207, 'masterdata:supplier:delete', '删除供应商', 3, 'masterdata', 0, 3, 1),
(2081, MD5(UUID()), 208, 'masterdata:warehouse:add', '新增仓库', 3, 'masterdata', 0, 1, 1),
(2082, MD5(UUID()), 208, 'masterdata:warehouse:edit', '编辑仓库', 3, 'masterdata', 0, 2, 1),
(2083, MD5(UUID()), 208, 'masterdata:warehouse:delete', '删除仓库', 3, 'masterdata', 0, 3, 1),
(2091, MD5(UUID()), 209, 'masterdata:location:add', '新增库位', 3, 'masterdata', 0, 1, 1),
(2092, MD5(UUID()), 209, 'masterdata:location:edit', '编辑库位', 3, 'masterdata', 0, 2, 1),
(2093, MD5(UUID()), 209, 'masterdata:location:delete', '删除库位', 3, 'masterdata', 0, 3, 1),
(2111, MD5(UUID()), 211, 'masterdata:codingRule:add', '新增编码规则', 3, 'masterdata', 0, 1, 1),
(2112, MD5(UUID()), 211, 'masterdata:codingRule:edit', '编辑编码规则', 3, 'masterdata', 0, 2, 1),
(2113, MD5(UUID()), 211, 'masterdata:codingRule:delete', '删除编码规则', 3, 'masterdata', 0, 3, 1);

-- 权限：员工与排班按钮
INSERT INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `visible`, `sort_order`, `status`) VALUES
(3011, MD5(UUID()), 301, 'hr:position:add', '新增职位', 3, 'hr', 0, 1, 1),
(3012, MD5(UUID()), 301, 'hr:position:edit', '编辑职位', 3, 'hr', 0, 2, 1),
(3013, MD5(UUID()), 301, 'hr:position:delete', '删除职位', 3, 'hr', 0, 3, 1),
(3021, MD5(UUID()), 302, 'hr:employee:add', '新增员工', 3, 'hr', 0, 1, 1),
(3022, MD5(UUID()), 302, 'hr:employee:edit', '编辑员工', 3, 'hr', 0, 2, 1),
(3023, MD5(UUID()), 302, 'hr:employee:delete', '删除员工', 3, 'hr', 0, 3, 1),
(3031, MD5(UUID()), 303, 'hr:shift:add', '新增班次', 3, 'hr', 0, 1, 1),
(3032, MD5(UUID()), 303, 'hr:shift:edit', '编辑班次', 3, 'hr', 0, 2, 1),
(3033, MD5(UUID()), 303, 'hr:shift:delete', '删除班次', 3, 'hr', 0, 3, 1),
(3041, MD5(UUID()), 304, 'hr:team:add', '新增班组', 3, 'hr', 0, 1, 1),
(3042, MD5(UUID()), 304, 'hr:team:edit', '编辑班组', 3, 'hr', 0, 2, 1),
(3043, MD5(UUID()), 304, 'hr:team:delete', '删除班组', 3, 'hr', 0, 3, 1),
(3051, MD5(UUID()), 305, 'hr:schedule:add', '新增排班计划', 3, 'hr', 0, 1, 1),
(3052, MD5(UUID()), 305, 'hr:schedule:edit', '编辑排班计划', 3, 'hr', 0, 2, 1),
(3053, MD5(UUID()), 305, 'hr:schedule:delete', '删除排班计划', 3, 'hr', 0, 3, 1),
(3054, MD5(UUID()), 305, 'hr:schedule:generate', '智能排班生成', 3, 'hr', 0, 4, 1),
(3061, MD5(UUID()), 306, 'hr:attendance:add', '新增考勤', 3, 'hr', 0, 1, 1),
(3062, MD5(UUID()), 306, 'hr:attendance:edit', '编辑考勤', 3, 'hr', 0, 2, 1),
(3063, MD5(UUID()), 306, 'hr:attendance:delete', '删除考勤', 3, 'hr', 0, 3, 1),
(3071, MD5(UUID()), 307, 'hr:salary:add', '新增工资', 3, 'hr', 0, 1, 1),
(3072, MD5(UUID()), 307, 'hr:salary:edit', '编辑工资', 3, 'hr', 0, 2, 1),
(3073, MD5(UUID()), 307, 'hr:salary:delete', '删除工资', 3, 'hr', 0, 3, 1);

-- 用户（employee_id 在 employees 数据插入后回填）
INSERT INTO `sys_user` (`id`, `record_id`, `username`, `password_hash`, `real_name`, `employee_id`, `dept_id`, `email`, `status`, `must_change_password`) VALUES
(1, MD5(UUID()), 'admin', '$2b$10$pL4U0P5bGVwH7WFFwr2aluQae6QQAB0ecvv7eYHIA6200c8P0sGya', '系统管理员', NULL, 1, 'admin@erp.local', 1, 0),
(2, MD5(UUID()), 'sales_li', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '李娜', NULL, 2, 'sales@erp.local', 1, 0),
(3, MD5(UUID()), 'purchase_wang', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '王强', NULL, 3, 'purchase@erp.local', 1, 0),
(4, MD5(UUID()), 'warehouse_zhang', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '赵敏', NULL, 4, 'warehouse@erp.local', 1, 0),
(5, MD5(UUID()), 'worker_zhao', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '刘洋', NULL, 5, 'worker@erp.local', 1, 0),
(6, MD5(UUID()), 'finance_chen', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '周静', NULL, 6, 'finance@erp.local', 1, 0),
(7, MD5(UUID()), 'hr_liu', '$2b$10$bu7Re8cPE.UZ3r9atee9ve65xtKR/WI71/uwOKH27esKkEhWSz9xG', '孙丽', NULL, 7, 'hr@erp.local', 1, 0);

-- 角色权限模板
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`;
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `id` BETWEEN 100 AND 199;
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, `id` FROM `sys_permission` WHERE `permission_type` IN (1, 2);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, `id` FROM `sys_permission` WHERE `permission_type` IN (1, 2);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 5, `id` FROM `sys_permission` WHERE `permission_type` IN (1, 2);

-- 系统管理员额外拥有基础数据按钮权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `id` BETWEEN 2011 AND 2113;

-- 系统管理员额外拥有员工与排班按钮权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `id` BETWEEN 3011 AND 3073;

-- 编码规则菜单补充给超级管理员/系统管理员
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 211), (2, 211);

-- 用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`, `source_type`, `granted_by`) VALUES
(1, 1, 1, 1),
(2, 4, 1, 1),
(3, 4, 1, 1),
(4, 4, 1, 1),
(5, 4, 1, 1),
(6, 3, 1, 1),
(7, 3, 1, 1);

-- 示例登录日志
INSERT INTO `sys_operation_log` (`log_type`, `user_id`, `username`, `module`, `action`, `status`, `ip`, `created_at`) VALUES
(1, 1, 'admin', '系统管理', '登录系统', 1, '127.0.0.1', '2026-12-13 08:30:00');
