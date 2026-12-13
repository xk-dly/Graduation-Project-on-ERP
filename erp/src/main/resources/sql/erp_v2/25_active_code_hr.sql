-- ============================================================
-- erp_v2 25 HR 主数据编码软删除后复用
-- positions / employees / shifts / teams / schedule_plans
-- 首次执行；新库在 24 之后执行
-- ============================================================

USE `erp_v2`;

-- 职位
ALTER TABLE `positions`
    ADD COLUMN `active_position_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `position_code`, NULL)) STORED;
ALTER TABLE `positions` DROP INDEX `uk_pos_code`;
ALTER TABLE `positions` ADD UNIQUE KEY `uk_pos_active_code` (`active_position_code`);
ALTER TABLE `positions` ADD KEY `idx_pos_code` (`position_code`);

-- 员工
ALTER TABLE `employees`
    ADD COLUMN `active_employee_no` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `employee_no`, NULL)) STORED;
ALTER TABLE `employees` DROP INDEX `uk_emp_no`;
ALTER TABLE `employees` ADD UNIQUE KEY `uk_emp_active_no` (`active_employee_no`);
ALTER TABLE `employees` ADD KEY `idx_emp_no` (`employee_no`);

-- 班次
ALTER TABLE `shifts`
    ADD COLUMN `active_shift_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `shift_code`, NULL)) STORED;
ALTER TABLE `shifts` DROP INDEX `uk_shift_code`;
ALTER TABLE `shifts` ADD UNIQUE KEY `uk_shift_active_code` (`active_shift_code`);
ALTER TABLE `shifts` ADD KEY `idx_shift_code` (`shift_code`);

-- 班组
ALTER TABLE `teams`
    ADD COLUMN `active_team_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `team_code`, NULL)) STORED;
ALTER TABLE `teams` DROP INDEX `uk_team_code`;
ALTER TABLE `teams` ADD UNIQUE KEY `uk_team_active_code` (`active_team_code`);
ALTER TABLE `teams` ADD KEY `idx_team_code` (`team_code`);

-- 排班计划
ALTER TABLE `schedule_plans`
    ADD COLUMN `active_plan_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `plan_code`, NULL)) STORED;
ALTER TABLE `schedule_plans` DROP INDEX `uk_plan_code`;
ALTER TABLE `schedule_plans` ADD UNIQUE KEY `uk_plan_active_code` (`active_plan_code`);
ALTER TABLE `schedule_plans` ADD KEY `idx_plan_code` (`plan_code`);
