-- ============================================================
-- erp_v2 27 库存管理权限与编码规则补充（阶段 7）
-- 新增入库/出库/盘点按钮权限与单号规则；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(5021, MD5(UUID()), 502, 'inventory:inbound:add', '新增入库单', 3, 'inventory', NULL, 0, 1, 1),
(5022, MD5(UUID()), 502, 'inventory:inbound:edit', '编辑入库单', 3, 'inventory', NULL, 0, 2, 1),
(5023, MD5(UUID()), 502, 'inventory:inbound:delete', '删除入库单', 3, 'inventory', NULL, 0, 3, 1),
(5024, MD5(UUID()), 502, 'inventory:inbound:complete', '完成/取消入库', 3, 'inventory', NULL, 0, 4, 1),
(5031, MD5(UUID()), 503, 'inventory:outbound:add', '新增出库单', 3, 'inventory', NULL, 0, 1, 1),
(5032, MD5(UUID()), 503, 'inventory:outbound:edit', '编辑出库单', 3, 'inventory', NULL, 0, 2, 1),
(5033, MD5(UUID()), 503, 'inventory:outbound:delete', '删除出库单', 3, 'inventory', NULL, 0, 3, 1),
(5034, MD5(UUID()), 503, 'inventory:outbound:complete', '完成/取消出库', 3, 'inventory', NULL, 0, 4, 1),
(5041, MD5(UUID()), 504, 'inventory:count:add', '新增盘点单', 3, 'inventory', NULL, 0, 1, 1),
(5042, MD5(UUID()), 504, 'inventory:count:edit', '编辑盘点单', 3, 'inventory', NULL, 0, 2, 1),
(5043, MD5(UUID()), 504, 'inventory:count:delete', '删除盘点单', 3, 'inventory', NULL, 0, 3, 1),
(5044, MD5(UUID()), 504, 'inventory:count:complete', '完成/取消盘点', 3, 'inventory', NULL, 0, 4, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`
WHERE `id` BETWEEN 5021 AND 5044 AND `module` = 'inventory';

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission`
WHERE `id` BETWEEN 5021 AND 5044 AND `module` = 'inventory';

INSERT IGNORE INTO `coding_rules` (`id`, `record_id`, `rule_code`, `rule_name`, `module`, `target_type`, `prefix`, `date_pattern`, `seq_length`, `seq_current`, `reset_cycle`, `status`) VALUES
(8, MD5(UUID()), 'RULE-IN', '入库单号规则', 'inventory', 'inbound_orders', 'IN', 'yyyyMMdd', 3, 0, 2, 1),
(9, MD5(UUID()), 'RULE-OUT', '出库单号规则', 'inventory', 'outbound_orders', 'OUT', 'yyyyMMdd', 3, 0, 2, 1),
(10, MD5(UUID()), 'RULE-IC', '盘点单号规则', 'inventory', 'inventory_counts', 'COUNT', 'yyyyMMdd', 3, 0, 2, 1);
