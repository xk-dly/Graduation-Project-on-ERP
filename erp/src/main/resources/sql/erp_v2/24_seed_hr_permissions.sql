-- ============================================================
-- erp_v2 24 员工与排班权限补充（阶段 5）
-- 新增 HR 按钮与智能排班生成权限；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(3011, MD5(UUID()), 301, 'hr:position:add', '新增职位', 3, 'hr', NULL, 0, 1, 1),
(3012, MD5(UUID()), 301, 'hr:position:edit', '编辑职位', 3, 'hr', NULL, 0, 2, 1),
(3013, MD5(UUID()), 301, 'hr:position:delete', '删除职位', 3, 'hr', NULL, 0, 3, 1),
(3021, MD5(UUID()), 302, 'hr:employee:add', '新增员工', 3, 'hr', NULL, 0, 1, 1),
(3022, MD5(UUID()), 302, 'hr:employee:edit', '编辑员工', 3, 'hr', NULL, 0, 2, 1),
(3023, MD5(UUID()), 302, 'hr:employee:delete', '删除员工', 3, 'hr', NULL, 0, 3, 1),
(3031, MD5(UUID()), 303, 'hr:shift:add', '新增班次', 3, 'hr', NULL, 0, 1, 1),
(3032, MD5(UUID()), 303, 'hr:shift:edit', '编辑班次', 3, 'hr', NULL, 0, 2, 1),
(3033, MD5(UUID()), 303, 'hr:shift:delete', '删除班次', 3, 'hr', NULL, 0, 3, 1),
(3041, MD5(UUID()), 304, 'hr:team:add', '新增班组', 3, 'hr', NULL, 0, 1, 1),
(3042, MD5(UUID()), 304, 'hr:team:edit', '编辑班组', 3, 'hr', NULL, 0, 2, 1),
(3043, MD5(UUID()), 304, 'hr:team:delete', '删除班组', 3, 'hr', NULL, 0, 3, 1),
(3051, MD5(UUID()), 305, 'hr:schedule:add', '新增排班计划', 3, 'hr', NULL, 0, 1, 1),
(3052, MD5(UUID()), 305, 'hr:schedule:edit', '编辑排班计划', 3, 'hr', NULL, 0, 2, 1),
(3053, MD5(UUID()), 305, 'hr:schedule:delete', '删除排班计划', 3, 'hr', NULL, 0, 3, 1),
(3054, MD5(UUID()), 305, 'hr:schedule:generate', '智能排班生成', 3, 'hr', NULL, 0, 4, 1),
(3061, MD5(UUID()), 306, 'hr:attendance:add', '新增考勤', 3, 'hr', NULL, 0, 1, 1),
(3062, MD5(UUID()), 306, 'hr:attendance:edit', '编辑考勤', 3, 'hr', NULL, 0, 2, 1),
(3063, MD5(UUID()), 306, 'hr:attendance:delete', '删除考勤', 3, 'hr', NULL, 0, 3, 1),
(3071, MD5(UUID()), 307, 'hr:salary:add', '新增工资', 3, 'hr', NULL, 0, 1, 1),
(3072, MD5(UUID()), 307, 'hr:salary:edit', '编辑工资', 3, 'hr', NULL, 0, 2, 1),
(3073, MD5(UUID()), 307, 'hr:salary:delete', '删除工资', 3, 'hr', NULL, 0, 3, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission` WHERE `id` BETWEEN 3011 AND 3073;

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `id` BETWEEN 3011 AND 3073;
