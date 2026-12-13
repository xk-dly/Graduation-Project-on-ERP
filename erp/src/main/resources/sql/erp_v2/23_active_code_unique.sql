-- ============================================================
-- erp_v2 23 主数据编码软删除后复用
-- 为唯一业务编码增加 active_* 生成列 + 唯一索引：
--   is_deleted=0 时参与唯一约束；已删除行生成 NULL，可重复删除/重新创建
-- 首次执行；重跑前请先恢复旧索引或跳过已执行部分
-- ============================================================

USE `erp_v2`;

-- 物料分类
ALTER TABLE `item_categories`
    ADD COLUMN `active_category_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `category_code`, NULL)) STORED;
ALTER TABLE `item_categories` DROP INDEX `uk_cat_code`;
ALTER TABLE `item_categories` ADD UNIQUE KEY `uk_cat_active_code` (`active_category_code`);
ALTER TABLE `item_categories` ADD KEY `idx_cat_code` (`category_code`);

-- 编码规则
ALTER TABLE `coding_rules`
    ADD COLUMN `active_rule_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `rule_code`, NULL)) STORED;
ALTER TABLE `coding_rules` DROP INDEX `uk_rule_code`;
ALTER TABLE `coding_rules` ADD UNIQUE KEY `uk_rule_active_code` (`active_rule_code`);
ALTER TABLE `coding_rules` ADD KEY `idx_rule_code` (`rule_code`);

-- 物料
ALTER TABLE `items`
    ADD COLUMN `active_item_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `item_code`, NULL)) STORED;
ALTER TABLE `items` DROP INDEX `uk_item_code`;
ALTER TABLE `items` ADD UNIQUE KEY `uk_item_active_code` (`active_item_code`);
ALTER TABLE `items` ADD KEY `idx_item_code` (`item_code`);

-- BOM
ALTER TABLE `bom`
    ADD COLUMN `active_bom_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `bom_code`, NULL)) STORED,
    ADD COLUMN `active_parent_item_id` BIGINT UNSIGNED
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `parent_item_id`, NULL)) STORED,
    ADD COLUMN `active_version` VARCHAR(20)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `version`, NULL)) STORED;
-- 先补普通索引，供外键 fk_bom_parent 使用，再删除旧的复合唯一索引
ALTER TABLE `bom` ADD KEY `idx_bom_parent` (`parent_item_id`);
ALTER TABLE `bom` DROP INDEX `uk_bom_parent_version`;
ALTER TABLE `bom` DROP INDEX `uk_bom_code`;
ALTER TABLE `bom` ADD UNIQUE KEY `uk_bom_active_code` (`active_bom_code`);
ALTER TABLE `bom` ADD UNIQUE KEY `uk_bom_active_parent_version` (`active_parent_item_id`, `active_version`);
ALTER TABLE `bom` ADD KEY `idx_bom_code` (`bom_code`);

-- 工序
ALTER TABLE `process`
    ADD COLUMN `active_process_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `process_code`, NULL)) STORED;
ALTER TABLE `process` DROP INDEX `uk_process_code`;
ALTER TABLE `process` ADD UNIQUE KEY `uk_process_active_code` (`active_process_code`);
ALTER TABLE `process` ADD KEY `idx_process_code` (`process_code`);

-- 工作中心
ALTER TABLE `work_centers`
    ADD COLUMN `active_center_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `center_code`, NULL)) STORED;
ALTER TABLE `work_centers` DROP INDEX `uk_wc_code`;
ALTER TABLE `work_centers` ADD UNIQUE KEY `uk_wc_active_code` (`active_center_code`);
ALTER TABLE `work_centers` ADD KEY `idx_wc_code` (`center_code`);

-- 供应商
ALTER TABLE `suppliers`
    ADD COLUMN `active_supplier_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `supplier_code`, NULL)) STORED;
ALTER TABLE `suppliers` DROP INDEX `uk_supplier_code`;
ALTER TABLE `suppliers` ADD UNIQUE KEY `uk_supplier_active_code` (`active_supplier_code`);
ALTER TABLE `suppliers` ADD KEY `idx_supplier_code` (`supplier_code`);

-- 仓库
ALTER TABLE `warehouses`
    ADD COLUMN `active_warehouse_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `warehouse_code`, NULL)) STORED;
ALTER TABLE `warehouses` DROP INDEX `uk_wh_code`;
ALTER TABLE `warehouses` ADD UNIQUE KEY `uk_wh_active_code` (`active_warehouse_code`);
ALTER TABLE `warehouses` ADD KEY `idx_wh_code` (`warehouse_code`);

-- 库位
ALTER TABLE `warehouse_locations`
    ADD COLUMN `active_location_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `location_code`, NULL)) STORED;
ALTER TABLE `warehouse_locations` DROP INDEX `uk_loc_code`;
ALTER TABLE `warehouse_locations` ADD UNIQUE KEY `uk_loc_active_code` (`warehouse_id`, `active_location_code`);
ALTER TABLE `warehouse_locations` ADD KEY `idx_loc_code` (`location_code`);
