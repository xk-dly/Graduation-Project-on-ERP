-- ============================================================
-- erp_v2 11 延迟外键（跨模块/循环依赖）
-- 说明：首次建库时在所有表创建后执行；重跑请先执行 99_drop_all.sql
-- ============================================================

USE `erp_v2`;

ALTER TABLE `sys_dept`
    ADD CONSTRAINT `fk_dept_leader` FOREIGN KEY (`leader_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL;

ALTER TABLE `sys_user`
    ADD CONSTRAINT `fk_user_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL;

ALTER TABLE `warehouses`
    ADD CONSTRAINT `fk_wh_manager` FOREIGN KEY (`manager_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL;

ALTER TABLE `teams`
    ADD CONSTRAINT `fk_team_leader` FOREIGN KEY (`leader_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL;

ALTER TABLE `schedule_details`
    ADD CONSTRAINT `fk_sched_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`) ON DELETE SET NULL;
