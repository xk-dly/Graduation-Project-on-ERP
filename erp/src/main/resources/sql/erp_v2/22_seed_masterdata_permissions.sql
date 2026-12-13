-- ============================================================
-- erp_v2 22 基础数据权限补充（阶段 4）
-- 新增编码规则菜单 + 基础数据按钮权限；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(211, MD5(UUID()), 200, 'masterdata:codingRule:list', '编码规则', 2, 'masterdata', '/masterdata/codingRules', 1, 11, 1),
(2011, MD5(UUID()), 201, 'masterdata:category:add', '新增物料分类', 3, 'masterdata', NULL, 0, 1, 1),
(2012, MD5(UUID()), 201, 'masterdata:category:edit', '编辑物料分类', 3, 'masterdata', NULL, 0, 2, 1),
(2013, MD5(UUID()), 201, 'masterdata:category:delete', '删除物料分类', 3, 'masterdata', NULL, 0, 3, 1),
(2021, MD5(UUID()), 202, 'masterdata:item:add', '新增物料', 3, 'masterdata', NULL, 0, 1, 1),
(2022, MD5(UUID()), 202, 'masterdata:item:edit', '编辑物料', 3, 'masterdata', NULL, 0, 2, 1),
(2023, MD5(UUID()), 202, 'masterdata:item:delete', '删除物料', 3, 'masterdata', NULL, 0, 3, 1),
(2024, MD5(UUID()), 202, 'masterdata:item:import', '导入物料', 3, 'masterdata', NULL, 0, 4, 1),
(2031, MD5(UUID()), 203, 'masterdata:bom:add', '新增 BOM', 3, 'masterdata', NULL, 0, 1, 1),
(2032, MD5(UUID()), 203, 'masterdata:bom:edit', '编辑 BOM', 3, 'masterdata', NULL, 0, 2, 1),
(2033, MD5(UUID()), 203, 'masterdata:bom:delete', '删除 BOM', 3, 'masterdata', NULL, 0, 3, 1),
(2041, MD5(UUID()), 204, 'masterdata:process:add', '新增工序', 3, 'masterdata', NULL, 0, 1, 1),
(2042, MD5(UUID()), 204, 'masterdata:process:edit', '编辑工序', 3, 'masterdata', NULL, 0, 2, 1),
(2043, MD5(UUID()), 204, 'masterdata:process:delete', '删除工序', 3, 'masterdata', NULL, 0, 3, 1),
(2051, MD5(UUID()), 205, 'masterdata:route:add', '新增工艺路线', 3, 'masterdata', NULL, 0, 1, 1),
(2052, MD5(UUID()), 205, 'masterdata:route:edit', '编辑工艺路线', 3, 'masterdata', NULL, 0, 2, 1),
(2053, MD5(UUID()), 205, 'masterdata:route:delete', '删除工艺路线', 3, 'masterdata', NULL, 0, 3, 1),
(2061, MD5(UUID()), 206, 'masterdata:workCenter:add', '新增工作中心', 3, 'masterdata', NULL, 0, 1, 1),
(2062, MD5(UUID()), 206, 'masterdata:workCenter:edit', '编辑工作中心', 3, 'masterdata', NULL, 0, 2, 1),
(2063, MD5(UUID()), 206, 'masterdata:workCenter:delete', '删除工作中心', 3, 'masterdata', NULL, 0, 3, 1),
(2071, MD5(UUID()), 207, 'masterdata:supplier:add', '新增供应商', 3, 'masterdata', NULL, 0, 1, 1),
(2072, MD5(UUID()), 207, 'masterdata:supplier:edit', '编辑供应商', 3, 'masterdata', NULL, 0, 2, 1),
(2073, MD5(UUID()), 207, 'masterdata:supplier:delete', '删除供应商', 3, 'masterdata', NULL, 0, 3, 1),
(2081, MD5(UUID()), 208, 'masterdata:warehouse:add', '新增仓库', 3, 'masterdata', NULL, 0, 1, 1),
(2082, MD5(UUID()), 208, 'masterdata:warehouse:edit', '编辑仓库', 3, 'masterdata', NULL, 0, 2, 1),
(2083, MD5(UUID()), 208, 'masterdata:warehouse:delete', '删除仓库', 3, 'masterdata', NULL, 0, 3, 1),
(2091, MD5(UUID()), 209, 'masterdata:location:add', '新增库位', 3, 'masterdata', NULL, 0, 1, 1),
(2092, MD5(UUID()), 209, 'masterdata:location:edit', '编辑库位', 3, 'masterdata', NULL, 0, 2, 1),
(2093, MD5(UUID()), 209, 'masterdata:location:delete', '删除库位', 3, 'masterdata', NULL, 0, 3, 1),
(2111, MD5(UUID()), 211, 'masterdata:codingRule:add', '新增编码规则', 3, 'masterdata', NULL, 0, 1, 1),
(2112, MD5(UUID()), 211, 'masterdata:codingRule:edit', '编辑编码规则', 3, 'masterdata', NULL, 0, 2, 1),
(2113, MD5(UUID()), 211, 'masterdata:codingRule:delete', '删除编码规则', 3, 'masterdata', NULL, 0, 3, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission` WHERE `id` BETWEEN 2011 AND 2113;

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `id` BETWEEN 2011 AND 2113;

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 211), (2, 211);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 211), (4, 211), (5, 211);
