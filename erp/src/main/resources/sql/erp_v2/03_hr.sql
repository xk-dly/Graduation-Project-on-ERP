-- ============================================================
-- erp_v2 03 员工与排班（9 张）
-- positions / employees / shifts / teams / team_members
-- schedule_plans / schedule_details / employee_attendance / salary
-- ============================================================

USE `erp_v2`;

-- 职位/岗位主数据
CREATE TABLE IF NOT EXISTS `positions` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `position_code`   VARCHAR(32) NOT NULL COMMENT '职位编码',
    `position_name`   VARCHAR(64) NOT NULL COMMENT '职位名称',
    `position_level`  VARCHAR(20) NULL COMMENT '薪级',
    `base_hour_rate`  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '基础工时单价',
    `work_scope`      VARCHAR(255) NULL COMMENT '工作范围',
    `dept_id`         BIGINT UNSIGNED NULL COMMENT '所属部门',
    `status`          TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`      TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pos_record` (`record_id`),
    UNIQUE KEY `uk_pos_code` (`position_code`),
    KEY `idx_pos_dept` (`dept_id`),
    KEY `idx_pos_status` (`status`),
    CONSTRAINT `fk_pos_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位/岗位表';

-- 员工档案（单主职）
CREATE TABLE IF NOT EXISTS `employees` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `employee_no`   VARCHAR(32) NOT NULL COMMENT '员工编号',
    `name`          VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender`        TINYINT NOT NULL DEFAULT 1 COMMENT '1男 0女',
    `id_card`       VARCHAR(20) NULL COMMENT '身份证号',
    `birth_date`    DATE NULL COMMENT '出生日期',
    `phone`         VARCHAR(20) NULL COMMENT '手机号',
    `email`         VARCHAR(100) NULL COMMENT '邮箱',
    `dept_id`       BIGINT UNSIGNED NULL COMMENT '部门ID',
    `position_id`   BIGINT UNSIGNED NULL COMMENT '主职位ID',
    `hire_date`     DATE NULL COMMENT '入职日期',
    `leave_date`    DATE NULL COMMENT '离职日期',
    `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '1在职 0离职',
    `work_scope`    VARCHAR(255) NULL COMMENT '工作范围',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`    TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_record` (`record_id`),
    UNIQUE KEY `uk_emp_no` (`employee_no`),
    KEY `idx_emp_dept` (`dept_id`),
    KEY `idx_emp_position` (`position_id`),
    KEY `idx_emp_status` (`status`),
    CONSTRAINT `fk_emp_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_emp_position` FOREIGN KEY (`position_id`) REFERENCES `positions` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- 班次
CREATE TABLE IF NOT EXISTS `shifts` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`    CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `shift_code`   VARCHAR(32) NOT NULL COMMENT '班次编码',
    `shift_name`   VARCHAR(64) NOT NULL COMMENT '班次名称',
    `start_time`   TIME NOT NULL COMMENT '开始时间',
    `end_time`     TIME NOT NULL COMMENT '结束时间',
    `rest_minutes` INT NOT NULL DEFAULT 0 COMMENT '休息分钟',
    `is_cross_day` TINYINT NOT NULL DEFAULT 0 COMMENT '是否跨天',
    `status`       TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`       VARCHAR(255) NULL COMMENT '备注',
    `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`   BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`   BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`   TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shift_record` (`record_id`),
    UNIQUE KEY `uk_shift_code` (`shift_code`),
    KEY `idx_shift_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班次表';

-- 班组
CREATE TABLE IF NOT EXISTS `teams` (
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`  CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `team_code`  VARCHAR(32) NOT NULL COMMENT '班组编码',
    `team_name`  VARCHAR(64) NOT NULL COMMENT '班组名称',
    `dept_id`    BIGINT UNSIGNED NULL COMMENT '所属部门',
    `leader_id`  BIGINT UNSIGNED NULL COMMENT '组长(员工ID，约束后加)',
    `status`     TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`     VARCHAR(255) NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by` BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by` BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_team_record` (`record_id`),
    UNIQUE KEY `uk_team_code` (`team_code`),
    KEY `idx_team_dept` (`dept_id`),
    KEY `idx_team_leader` (`leader_id`),
    CONSTRAINT `fk_team_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班组表';

-- 班组成员
CREATE TABLE IF NOT EXISTS `team_members` (
    `team_id`      BIGINT UNSIGNED NOT NULL COMMENT '班组ID',
    `employee_id`  BIGINT UNSIGNED NOT NULL COMMENT '员工ID',
    `role_in_team` VARCHAR(50) NULL COMMENT '组内角色',
    `join_date`    DATE NULL COMMENT '加入日期',
    `leave_date`   DATE NULL COMMENT '退出日期',
    `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`team_id`, `employee_id`),
    KEY `idx_tm_emp` (`employee_id`),
    CONSTRAINT `fk_tm_team` FOREIGN KEY (`team_id`) REFERENCES `teams` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_tm_emp` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班组成员表';

-- 排班计划
CREATE TABLE IF NOT EXISTS `schedule_plans` (
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`  CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `plan_code`  VARCHAR(32) NOT NULL COMMENT '计划编号',
    `plan_name`  VARCHAR(100) NOT NULL COMMENT '计划名称',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date`   DATE NOT NULL COMMENT '结束日期',
    `dept_id`    BIGINT UNSIGNED NULL COMMENT '部门ID',
    `status`     TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1已确认 2已执行 3已取消',
    `remark`     VARCHAR(255) NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by` BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by` BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plan_record` (`record_id`),
    UNIQUE KEY `uk_plan_code` (`plan_code`),
    KEY `idx_plan_dept` (`dept_id`),
    KEY `idx_plan_dates` (`start_date`, `end_date`),
    CONSTRAINT `fk_plan_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排班计划表';

-- 排班明细
CREATE TABLE IF NOT EXISTS `schedule_details` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `plan_id`        BIGINT UNSIGNED NOT NULL COMMENT '排班计划ID',
    `employee_id`    BIGINT UNSIGNED NOT NULL COMMENT '员工ID',
    `shift_id`       BIGINT UNSIGNED NOT NULL COMMENT '班次ID',
    `work_order_id`  BIGINT UNSIGNED NULL COMMENT '关联工单(约束后加)',
    `schedule_date`  DATE NOT NULL COMMENT '排班日期',
    `planned_hours`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '计划工时',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 2调整 3冲突',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sched_record` (`record_id`),
    UNIQUE KEY `uk_sched_emp_date_shift` (`employee_id`, `schedule_date`, `shift_id`),
    KEY `idx_sched_plan` (`plan_id`),
    KEY `idx_sched_shift` (`shift_id`),
    KEY `idx_sched_wo` (`work_order_id`),
    CONSTRAINT `fk_sched_plan` FOREIGN KEY (`plan_id`) REFERENCES `schedule_plans` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sched_emp` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sched_shift` FOREIGN KEY (`shift_id`) REFERENCES `shifts` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排班明细表';

-- 出勤/实际工时
CREATE TABLE IF NOT EXISTS `employee_attendance` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `employee_id`     BIGINT UNSIGNED NOT NULL COMMENT '员工ID',
    `schedule_id`     BIGINT UNSIGNED NULL COMMENT '排班明细ID',
    `work_date`       DATE NOT NULL COMMENT '工作日期',
    `check_in_time`   DATETIME NULL COMMENT '签到时间',
    `check_out_time`  DATETIME NULL COMMENT '签退时间',
    `actual_hours`    DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '实际工时',
    `overtime_hours`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '加班工时',
    `status`          TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 2迟到 3早退 4缺勤 5请假 6加班',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_att_record` (`record_id`),
    UNIQUE KEY `uk_att_emp_date` (`employee_id`, `work_date`),
    KEY `idx_att_sched` (`schedule_id`),
    KEY `idx_att_date` (`work_date`),
    CONSTRAINT `fk_att_emp` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_att_sched` FOREIGN KEY (`schedule_id`) REFERENCES `schedule_details` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工出勤表';

-- 工资单
CREATE TABLE IF NOT EXISTS `salary` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `employee_id`    BIGINT UNSIGNED NOT NULL COMMENT '员工ID',
    `salary_month`   DATE NOT NULL COMMENT '工资月份(当月1日)',
    `base_salary`    DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '基本工资',
    `work_hours`     DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '计薪工时',
    `hour_rate`      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '工时单价',
    `piece_amount`   DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '计件金额',
    `overtime_amount` DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '加班费',
    `bonus`          DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '奖金',
    `deduction`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '扣款',
    `tax`            DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '个税',
    `actual_amount`  DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '实发金额',
    `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0未发放 1已发放',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_salary_record` (`record_id`),
    UNIQUE KEY `uk_salary_emp_month` (`employee_id`, `salary_month`),
    KEY `idx_salary_month` (`salary_month`),
    CONSTRAINT `fk_salary_emp` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工资表';
