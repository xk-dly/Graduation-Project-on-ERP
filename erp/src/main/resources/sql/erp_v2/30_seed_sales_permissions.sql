-- ============================================================
-- erp_v2 30 销售模块权限补充（阶段 10）
-- 新增客户/销售订单按钮权限；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(8011, MD5(UUID()), 801, 'sales:customer:add', '新增客户', 3, 'sales', NULL, 0, 1, 1),
(8012, MD5(UUID()), 801, 'sales:customer:edit', '编辑客户', 3, 'sales', NULL, 0, 2, 1),
(8013, MD5(UUID()), 801, 'sales:customer:delete', '删除客户', 3, 'sales', NULL, 0, 3, 1),
(8021, MD5(UUID()), 802, 'sales:order:add', '新增销售订单', 3, 'sales', NULL, 0, 1, 1),
(8022, MD5(UUID()), 802, 'sales:order:edit', '编辑销售订单', 3, 'sales', NULL, 0, 2, 1),
(8023, MD5(UUID()), 802, 'sales:order:delete', '删除销售订单', 3, 'sales', NULL, 0, 3, 1),
(8024, MD5(UUID()), 802, 'sales:order:confirm', '确认/取消销售订单', 3, 'sales', NULL, 0, 4, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`
WHERE `id` BETWEEN 8011 AND 8024 AND `module` = 'sales';

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission`
WHERE `id` BETWEEN 8011 AND 8024 AND `module` = 'sales';
