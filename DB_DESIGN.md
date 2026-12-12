# erp_v2 数据库设计方案（草案 v0.1）

> **状态：待用户审核，尚未执行任何 SQL，也未修改任何代码。**
> 本文用于回答 Q8 的顾虑：先给出“合适的数据库结构”，你审核通过后，再确认 A 方案（一次性设计九大模块完整模型）并进入实施。
> 相关决策记录见 [NOTES.md](NOTES.md)。
> 表数量与逐表必要性说明见 [TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)（最终 65 张）。

---

## 0. 结论先行

- **A 方案可行，但分两步走**：先定“完整表清单 + 通用规范 + 系统管理详细模型”，你审核；通过后再写全量 DDL、ER 图、演示数据。
- **质量不是口头保证，而是 7 道检查**：
  1. 任务书逐条覆盖矩阵（每个功能点都能找到表/字段/视图）；
  2. 3NF 与冗余审查（派生字段只允许生成列或服务层缓存）；
  3. 约束清单（主键、唯一键、外键、非空、默认值、状态枚举）；
  4. 索引清单（外键、业务编码、常用查询组合）；
  5. 在本机 MySQL 8.0.42 实际执行 DDL 与演示数据，验证外键和查询；
  6. 每个模块开发前再评审一次该模块的表结构（阶段门禁）；
  7. git 小步提交，每个模块可独立回档。
- **最终规模（v1.0）**：**65 张表 + 4 个统计视图**（系统 11、基础数据 11、人事 9、采购 8、库存 8、生产 5、财务 9、销售附加 3、导入 1），覆盖任务书九大模块与现有销售模块。不会保留“无用表”。

---

## 1. 设计范围与边界

| 项目 | 约定 |
|------|------|
| 新库 | `erp_v2`（MySQL 8.0，utf8mb4，InnoDB） |
| 旧库 | `erp` 保持不动，作为备份/对照；不迁移旧数据 |
| 当前代码阶段 | 只实现系统管理（任务书模块 1+2+3）；其余模块先建表，代码分阶段实现 |
| 自动化逻辑 | 优先 Service 层 `@Transactional`；只有确实不方便时才用 MySQL 触发器（Q12） |
| 代码结构 | 严格沿用现有 `Controller → Service 接口 → ServiceImpl → Mapper` 分层 |
| 交付文档 | 最终只保留根目录 `README.md`；每模块一节，未完成模块留空 |

---

## 2. 通用规范

### 2.1 主键与 `record_id`

- 每张业务表：`id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY`（自增主键，内部关联用）。
- 主数据/单据主表：增加 `record_id CHAR(32) NOT NULL`，唯一索引；作为对外业务唯一标识。
- 生成规则（Java `RecordIdGenerator`，按用户要求）：
  - `record_id = MD5(业务名称/单号 + "|" + 创建时间(yyyyMMddHHmmssSSS))`；
  - 生成后**不可变**，名称修改不重算；
  - 唯一索引兜底；若碰撞，追加重试序号（`名称|时间|1`、`名称|时间|2`…）直到唯一；
  - 没有“名称”的表用单号/编码；关联表、日志表不生成 `record_id`。
- **MD5 是哈希，不是加密**；密码必须用 BCrypt，不能用 MD5。
- 关联策略（**待你确认，见第 10 节 Q13**）：
  - 推荐：内部外键用 `id`（BIGINT，索引小、关联快），API/跨模块对外暴露 `record_id`；
  - 备选：外键也统一用 `record_id`（CHAR(32) 关联，彻底按 recordId 绑定，但索引更大、写入更慢）。
- 已确认：明细表加 `record_id`；关联表、日志表不加。

### 2.2 审计字段与软删除

| 表类型 | 字段 |
|--------|------|
| 主数据/单据 | `created_at`、`updated_at`、`created_by`、`updated_by` |
| 主数据 | 增加 `is_deleted TINYINT NOT NULL DEFAULT 0`，软删除 |
| 业务单据 | 不做软删除，用 `status` 作废/取消 |
| 日志/流水 | 只保留 `created_at`（必要时加业务日期） |

所有表、字段写中文 `COMMENT`；时间统一 `DATETIME`，日期用 `DATE`。

### 2.3 数据类型与命名

| 类型 | 约定 |
|------|------|
| 主键/外键 | `BIGINT UNSIGNED` |
| 金额 | `DECIMAL(18,2)` |
| 单价/单位成本 | `DECIMAL(18,4)` |
| 数量 | `DECIMAL(18,4)`（支持小数计量，避免 BOM 小数被 INT 截断） |
| 工时 | `DECIMAL(10,2)` |
| 编码/单号 | `VARCHAR(32~50)`，唯一索引 |
| 状态 | `TINYINT` + 注释枚举（不用 MySQL ENUM，便于扩展） |
| 表名 | 系统表 `sys_*`；业务表沿用现有域名（`items`、`warehouses`、`sales_orders` 等） |
| 外键删除策略 | 主数据 `RESTRICT`；明细 `CASCADE`（随主单）；操作人/负责人 `SET NULL`；业务流水禁止 `CASCADE` |
| 索引 | 每个外键、每个业务编码；常用组合：`status+date`、`dept_id+status`、`item_id+warehouse_id` |

### 2.4 并发与一致性

- 单据号：唯一索引 + 服务层生成（日期 + 序列），冲突重试。
- 库存扣减：`SELECT ... FOR UPDATE` 行锁 + 事务；库存唯一键 `(item_id, warehouse_id, location_id, batch_no)`。
- 库存价值/成本：服务层重算 + 期间快照，不用触发器。
- 已被引用的主数据禁止删除（`RESTRICT` + 服务层校验 + 软删除）。

---

## 3. 全模块表清单（草案）

> **2026-12-13 更新（v1.0）**：用户已确认**不要一人多职**（`employee_positions` 删除，改用 `employees.position_id`），**保留 BOM 明细分离**（`bom_item` 保留），并**保留 `work_centers` 与 `purchase_order_changes`**。最终表数为 **65 张**。最终表清单以 [TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md) 为准。

> “核心”= 任务书要求或必要支撑；“可选”= 质量增强，可在实施时裁剪。

### 3.1 系统管理（11 张）

| 表名 | 用途 | 关键关系 | 备注 |
|------|------|----------|------|
| `sys_dept` | 部门树 | 自关联 `parent_id`；`leader_id`→员工 | 支持公司/部门/班组 |
| `sys_user` | 登录账号 | `dept_id`→部门；`employee_id`→员工 | BCrypt、状态、锁定、注册审核字段 |
| `sys_role` | 角色 | — | `role_level` 授权边界；`data_scope` 数据范围 |
| `sys_permission` | 权限项 | 自关联 `parent_id` | 目录/菜单/按钮/接口四类 |
| `sys_user_role` | 用户-角色 | 多对多 | 支持多角色 |
| `sys_role_permission` | 角色-权限模板 | 多对多 | 角色模板维护 |
| `sys_user_permission` | 用户权限微调/增量 | 多对多 | grant/deny；记录来源角色 |
| `sys_role_dept` | 角色自定义数据范围 | 角色↔部门 | `data_scope=自定义` 时使用 |
| `sys_user_dept_scope` | 用户自定义数据范围 | 用户↔部门 | 用户级覆盖 |
| `sys_user_token` | 登录令牌 | 用户↔Token | access/refresh 双 token |
| `sys_operation_log` | 统一日志 | 用户/目标 | `log_type` 区分登录/退出/授权/数据变更/非法访问 |

### 3.2 基础数据（11 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `item_categories` | 物料分类树 | 自关联；物料引用 |
| `coding_rules` | 编码规则 | 按模块/分类定义前缀、日期、流水号 |
| `items` | 物料主数据 | 分类、单位字符串；安全库存 |
| `bom` | BOM 主表 | 父件、版本、生效日期 |
| `bom_item` | BOM 明细 | BOM↔子件、用量、损耗、工序 |
| `process` | 工序主数据 | 标准工时、产能参数、设备类型 |
| `process_route` | 工艺路线 | 父件/BOM↔工序、顺序、工时 |
| `work_centers` | 工作中心/产能 | 车间、设备、可用工时、机器费率 |
| `suppliers` | 供应商档案 | — |
| `warehouses` | 仓库 | 负责人、地址 |
| `warehouse_locations` | 库位 | 仓库↔库位 |

### 3.3 员工与排班（9 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `employees` | 员工档案 | 部门、`position_id` 主职位、薪级、工作范围 |
| `positions` | 职位/岗位主数据 | 岗位、薪级、基础工时单价 |
| `shifts` | 班次 | 起止时间、休息时长、跨天 |
| `teams` | 班组 | 部门、组长 |
| `team_members` | 班组成员 | 班组↔员工 |
| `schedule_plans` | 排班计划 | 日期范围、状态 |
| `schedule_details` | 排班明细 | 计划↔员工/班次/工单 |
| `employee_attendance` | 出勤/实际工时 | 员工、日期、排班、工时 |
| `salary` | 工资单 | 员工、月份、工时/计件、实发 |

### 3.4 采购（8 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `purchase_requisitions` | 采购申请 | 部门、申请人、状态 |
| `purchase_requisition_items` | 申请明细 | 申请↔物料 |
| `purchase_orders` | 采购订单 | 供应商、申请单、状态、审批 |
| `po_items` | 采购明细 | 订单↔物料、单价、已收数量 |
| `purchase_order_changes` | 订单变更记录 | 订单、变更前后 JSON |
| `goods_receipts` | 到货/验收单 | 采购订单、仓库、验收人 |
| `goods_receipt_items` | 验收明细 | 验收单↔物料、合格/不合格数量 |
| `supplier_prices` | 供应商历史价格 | 供应商↔物料、生效日期 |

### 3.5 库存（8 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `inventory` | 实时库存 | 物料、仓库、库位、批次 |
| `stock_movements` | 库存流水 | 物料、仓库、库位、来源单据 |
| `inbound_orders` | 入库单 | 采购/生产/其他入库 |
| `inbound_order_items` | 入库明细 | 入库单↔物料 |
| `outbound_orders` | 出库单 | 生产领料/销售/其他出库 |
| `outbound_order_items` | 出库明细 | 出库单↔物料 |
| `inventory_counts` | 盘点单 | 仓库、盘点日期、状态 |
| `inventory_count_items` | 盘点明细 | 盘点单↔物料、账面/实盘/差异 |

### 3.6 生产（5 张 + 2 视图）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `work_orders` | 生产工单 | 产品、BOM、销售订单、状态 |
| `work_order_materials` | 工单物料需求/领料 | 工单↔物料、需求量/已领/已耗 |
| `production_reports` | 生产报工 | 工单、工序、员工、良品/废品、工时 |
| `work_order_completions` | 完工入库 | 工单、产品、数量、仓库 |
| `production_equipment` | 生产设备 | 设备编码、工作中心、状态 |
| `v_work_order_progress` | 工单进度视图 | 由 `production_reports` 按工序聚合 |
| `v_production_daily` | 每日产量/工时视图 | 按日期汇总 |

### 3.7 成本与财务（9 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `receivables` | 应收账款 | 销售订单、客户、已收/余额 |
| `payables` | 应付账款 | 采购订单、供应商、已付/余额 |
| `payment_records` | 收付款流水 | 应收/应付、收付方式 |
| `sales_order_costs` | 销售订单成本/毛利 | 销售订单、收入、成本、毛利 |
| `work_order_costs` | 工单成本 | 工单、材料/人工/制造费用、单位成本 |
| `cost_rates` | 成本费率参数 | 工时单价、制造费用率、生效日期 |
| `manufacturing_overheads` | 制造费用池 | 期间、费用类型、金额、分摊基础 |
| `inventory_cost` | 库存均价/价值 | 物料、仓库、数量、均价、总成本 |
| `financial_transactions` | 经营收支流水 | 收入/支出、类别、关联单据 |

### 3.8 销售附加模块（3 张，已确认保留）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `customers` | 客户档案 | — |
| `sales_orders` | 销售订单 | 客户、部门、状态 |
| `so_items` | 销售明细 | 订单↔物料、单价、已发数量 |

> 任务书九大模块没有“销售管理”，但现有项目已有完整的销售订单页面，且应收、生产、毛利都依赖它。建议保留为“附加模块”，README 中单独介绍，暂不投入第一阶段开发（见 Q16）。

### 3.9 批量导入（1 张）

| 表名 | 用途 | 关键关系 |
|------|------|----------|
| `import_batches` | 导入批次（含 `error_detail JSON`） | 模块、文件名、成功/失败行数、错误明细 |

### 3.10 统计视图（4 个）

| 视图 | 用途 |
|------|------|
| `v_work_order_progress` | 工单进度（计划/完成/进度%） |
| `v_production_daily` | 每日产量、良品/废品、工时 |
| `v_inventory_alert` | 低于安全库存的物料/仓库预警 |
| `v_financial_summary` | 月度收入、成本、毛利、费用、净利 |

### 3.11 最终表数（v1.0）

| 模块 | 表数 |
|------|------|
| 系统管理 | 11 |
| 基础数据 | 11 |
| 员工与排班 | 9 |
| 采购 | 8 |
| 库存 | 8 |
| 生产 | 5 |
| 成本与财务 | 9 |
| 销售附加 | 3 |
| 批量导入 | 1 |
| **合计** | **65** |

---

## 4. 系统管理核心表 DDL（模块 1+2+3）

> 以下为草案，字段/索引可在你审核后调整。`employees` 相关外键在 HR 表建好后再追加，避免建表顺序循环。

### 4.1 `sys_dept` 部门表

```sql
CREATE TABLE sys_dept (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  record_id    CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
  parent_id    BIGINT UNSIGNED NULL COMMENT '上级部门，NULL 为根',
  dept_code    VARCHAR(32)  NOT NULL COMMENT '部门编码',
  dept_name    VARCHAR(64)  NOT NULL COMMENT '部门名称',
  dept_type    TINYINT      NOT NULL DEFAULT 1 COMMENT '1公司 2部门 3班组',
  leader_id    BIGINT UNSIGNED NULL COMMENT '负责人(员工ID，HR表建好后加FK)',
  sort_order   INT          NOT NULL DEFAULT 0 COMMENT '排序',
  status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  remark       VARCHAR(255) NULL COMMENT '备注',
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by   BIGINT UNSIGNED NULL,
  updated_by   BIGINT UNSIGNED NULL,
  is_deleted   TINYINT      NOT NULL DEFAULT 0 COMMENT '1已删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dept_record (record_id),
  UNIQUE KEY uk_dept_code (dept_code),
  KEY idx_dept_parent (parent_id),
  KEY idx_dept_status (status),
  CONSTRAINT fk_dept_parent FOREIGN KEY (parent_id) REFERENCES sys_dept(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';
```

### 4.2 `sys_user` 用户表

```sql
CREATE TABLE sys_user (
  id                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  record_id            CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
  username             VARCHAR(50)  NOT NULL COMMENT '登录账号',
  password_hash        VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  real_name            VARCHAR(50)  NOT NULL COMMENT '姓名',
  employee_id          BIGINT UNSIGNED NULL COMMENT '关联员工(HR表建好后加FK)',
  dept_id              BIGINT UNSIGNED NULL COMMENT '所属部门',
  email                VARCHAR(100) NULL COMMENT '邮箱',
  phone                VARCHAR(20)  NULL COMMENT '手机号',
  avatar               VARCHAR(255) NULL COMMENT '头像',
  status               TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1启用 2停用 3审核拒绝',
  apply_reason         VARCHAR(255) NULL COMMENT '注册申请理由',
  audit_user_id        BIGINT UNSIGNED NULL COMMENT '审核人',
  audit_at             DATETIME     NULL COMMENT '审核时间',
  audit_remark         VARCHAR(255) NULL COMMENT '审核备注',
  must_change_password TINYINT      NOT NULL DEFAULT 0 COMMENT '1下次登录必须改密',
  data_scope_override  TINYINT      NULL COMMENT '用户数据范围覆盖：1全部 2本部门 3本部门及以下 4本人 5自定义',
  login_fail_count     INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
  locked_until         DATETIME     NULL COMMENT '锁定截止时间',
  password_updated_at  DATETIME     NULL COMMENT '密码最后修改时间',
  last_login_at        DATETIME     NULL COMMENT '最后登录时间',
  remark               VARCHAR(255) NULL,
  created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by           BIGINT UNSIGNED NULL,
  updated_by           BIGINT UNSIGNED NULL,
  is_deleted           TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_record (record_id),
  UNIQUE KEY uk_user_username (username),
  UNIQUE KEY uk_user_employee (employee_id),
  UNIQUE KEY uk_user_email (email),
  KEY idx_user_dept (dept_id),
  KEY idx_user_status (status),
  KEY idx_user_phone (phone),
  CONSTRAINT fk_user_dept FOREIGN KEY (dept_id) REFERENCES sys_dept(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

### 4.3 `sys_role` 角色表

```sql
CREATE TABLE sys_role (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  record_id    CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  role_code    VARCHAR(50)  NOT NULL COMMENT '角色编码',
  role_name    VARCHAR(64)  NOT NULL COMMENT '角色名称',
  description  VARCHAR(255) NULL COMMENT '描述',
  role_level   INT          NOT NULL DEFAULT 1 COMMENT '授权边界层级，越大越高；超管=99',
  data_scope   TINYINT      NOT NULL DEFAULT 1 COMMENT '1全部 2本部门 3本部门及以下 4本人 5自定义',
  status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  is_builtin   TINYINT      NOT NULL DEFAULT 0 COMMENT '1内置角色不可删除',
  sort_order   INT          NOT NULL DEFAULT 0,
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by   BIGINT UNSIGNED NULL,
  updated_by   BIGINT UNSIGNED NULL,
  is_deleted   TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_record (record_id),
  UNIQUE KEY uk_role_code (role_code),
  KEY idx_role_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';
```

### 4.4 `sys_permission` 权限项表

```sql
CREATE TABLE sys_permission (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  record_id        CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  parent_id        BIGINT UNSIGNED NULL COMMENT '上级权限项',
  permission_code  VARCHAR(100) NOT NULL COMMENT '权限编码，如 system:user:add',
  permission_name  VARCHAR(64)  NOT NULL COMMENT '权限名称',
  permission_type  TINYINT      NOT NULL COMMENT '1目录 2菜单 3按钮 4接口',
  module           VARCHAR(50)  NULL COMMENT '所属模块',
  path             VARCHAR(255) NULL COMMENT '前端路由',
  component        VARCHAR(255) NULL COMMENT '前端组件',
  icon             VARCHAR(64)  NULL COMMENT '图标',
  api_method       VARCHAR(10)  NULL COMMENT '接口方法 GET/POST/...',
  api_path         VARCHAR(255) NULL COMMENT '接口路径',
  visible          TINYINT      NOT NULL DEFAULT 1 COMMENT '菜单是否可见',
  sort_order       INT          NOT NULL DEFAULT 0,
  status           TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by       BIGINT UNSIGNED NULL,
  updated_by       BIGINT UNSIGNED NULL,
  is_deleted       TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_perm_record (record_id),
  UNIQUE KEY uk_perm_code (permission_code),
  KEY idx_perm_parent (parent_id),
  KEY idx_perm_type (permission_type),
  KEY idx_perm_module (module),
  CONSTRAINT fk_perm_parent FOREIGN KEY (parent_id) REFERENCES sys_permission(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限项表';
```

### 4.5 `sys_user_role` 用户-角色

```sql
CREATE TABLE sys_user_role (
  user_id     BIGINT UNSIGNED NOT NULL,
  role_id     BIGINT UNSIGNED NOT NULL,
  source_type TINYINT NOT NULL DEFAULT 1 COMMENT '1手动 2职位变动',
  granted_by  BIGINT UNSIGNED NULL COMMENT '授予人',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, role_id),
  KEY idx_ur_role (role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';
```

### 4.6 `sys_role_permission` 角色-权限模板

```sql
CREATE TABLE sys_role_permission (
  role_id       BIGINT UNSIGNED NOT NULL,
  permission_id BIGINT UNSIGNED NOT NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by    BIGINT UNSIGNED NULL,
  PRIMARY KEY (role_id, permission_id),
  KEY idx_rp_perm (permission_id),
  CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
  CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限模板表';
```

### 4.7 `sys_user_permission` 用户权限微调

```sql
CREATE TABLE sys_user_permission (
  user_id        BIGINT UNSIGNED NOT NULL,
  permission_id  BIGINT UNSIGNED NOT NULL,
  effect         TINYINT NOT NULL DEFAULT 1 COMMENT '1额外授予 2显式拒绝',
  source_role_id BIGINT UNSIGNED NULL COMMENT '来源角色(微调时记录)',
  expires_at     DATETIME NULL COMMENT '临时权限到期时间',
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by     BIGINT UNSIGNED NULL,
  PRIMARY KEY (user_id, permission_id),
  KEY idx_up_perm (permission_id),
  CONSTRAINT fk_up_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_up_perm FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户权限微调/增量表';
```

### 4.8 数据范围关联表

```sql
CREATE TABLE sys_role_dept (
  role_id BIGINT UNSIGNED NOT NULL,
  dept_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (role_id, dept_id),
  KEY idx_rd_dept (dept_id),
  CONSTRAINT fk_rd_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
  CONSTRAINT fk_rd_dept FOREIGN KEY (dept_id) REFERENCES sys_dept(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色自定义数据范围';

CREATE TABLE sys_user_dept_scope (
  user_id BIGINT UNSIGNED NOT NULL,
  dept_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (user_id, dept_id),
  KEY idx_uds_dept (dept_id),
  CONSTRAINT fk_uds_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_uds_dept FOREIGN KEY (dept_id) REFERENCES sys_dept(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户自定义数据范围';
```

### 4.9 注册审核（已合并到 `sys_user`）

> v1.0 不再单独建 `sys_user_apply` 表：注册申请直接写入 `sys_user`（`status=0待审核/3审核拒绝`），审核字段为 `apply_reason`、`audit_user_id`、`audit_at`、`audit_remark`；审核通过改为 `status=1`。这样少一张表，同时保留申请/审核信息。

### 4.10 `sys_user_token` 登录令牌

```sql
CREATE TABLE sys_user_token (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  token_id   CHAR(36) NOT NULL COMMENT 'JWT jti (UUID)',
  user_id    BIGINT UNSIGNED NOT NULL,
  token_type TINYINT NOT NULL DEFAULT 1 COMMENT '1 access 2 refresh',
  token_hash CHAR(64) NOT NULL COMMENT 'SHA-256(token)',
  issued_at  DATETIME NOT NULL COMMENT '签发时间',
  expires_at DATETIME NOT NULL COMMENT '过期时间',
  revoked_at DATETIME NULL COMMENT '吊销时间',
  ip         VARCHAR(50) NULL,
  user_agent VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_token_id (token_id),
  KEY idx_token_user (user_id),
  KEY idx_token_expires (expires_at),
  CONSTRAINT fk_token_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录令牌表';
```

### 4.11 统一日志表 `sys_operation_log`

> v1.0 将登录日志、授权日志、数据变更日志合并为一张表，用 `log_type` 区分；满足任务书“记录登录、授权、数据变更等关键操作”。

```sql
CREATE TABLE sys_operation_log (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  log_type       TINYINT NOT NULL COMMENT '1登录 2退出 3授权 4数据变更 5非法访问',
  user_id        BIGINT UNSIGNED NULL,
  username       VARCHAR(50) NULL,
  module         VARCHAR(50) NULL COMMENT '模块',
  action         VARCHAR(100) NULL COMMENT '操作',
  target_type    TINYINT NULL COMMENT '1用户 2角色 3权限 4业务单据',
  target_id      BIGINT UNSIGNED NULL,
  before_data    JSON NULL COMMENT '变更前',
  after_data     JSON NULL COMMENT '变更后',
  request_method VARCHAR(10) NULL,
  request_uri    VARCHAR(255) NULL,
  request_params TEXT NULL COMMENT '脱敏后的参数JSON',
  response_code  INT NULL,
  status         TINYINT NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  error_msg      VARCHAR(1000) NULL,
  ip             VARCHAR(50) NULL,
  user_agent     VARCHAR(255) NULL,
  duration_ms    BIGINT NULL,
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_op_type_time (log_type, created_at),
  KEY idx_op_user (user_id, created_at),
  KEY idx_op_module (module, created_at),
  KEY idx_op_target (target_type, target_id),
  KEY idx_op_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='统一操作日志表';
```

### 4.12 `sys_config`（已删除）

> v1.0 不建 `sys_config` 表：JWT 时长、密码策略等放 `application.yaml` / 环境变量。

---

## 5. 系统管理 ER 关系（核心）

```mermaid
erDiagram
  sys_dept ||--o{ sys_dept : parent
  sys_dept ||--o{ sys_user : has
  sys_user ||--o{ sys_user_role : has
  sys_role ||--o{ sys_user_role : assigned
  sys_role ||--o{ sys_role_permission : has
  sys_permission ||--o{ sys_role_permission : granted
  sys_user ||--o{ sys_user_permission : override
  sys_permission ||--o{ sys_user_permission : grants
  sys_role ||--o{ sys_role_dept : scope
  sys_dept ||--o{ sys_role_dept : scope
  sys_user ||--o{ sys_user_dept_scope : scope
  sys_dept ||--o{ sys_user_dept_scope : scope
  sys_user ||--o{ sys_user_token : tokens
  sys_user ||--o{ sys_operation_log : logs
```

---

## 6. 权限与数据权限设计

### 6.1 登录与令牌（双 token 无感认证）

- 登录：`POST /api/auth/login`，BCrypt 校验；签发 **access token**（JWT，30 分钟）和 **refresh token**（随机不透明字符串，7 天）；两者都写入 `sys_user_token`（`token_type`：1=access，2=refresh）。
- 无感刷新：`POST /api/auth/refresh`，校验 refresh token 未过期/未吊销；**轮换**（吊销旧 access + refresh，签发新的一对）；前端 axios 收到 401 时只重试一次刷新，失败则跳登录页。
- 退出：`POST /api/auth/logout`，吊销当前 access/refresh token；改密/管理员重置密码时吊销该用户全部 token。
- 拦截器：校验 access token 签名、过期时间、`jti` 未吊销、用户状态启用；权限不写进 JWT，每次从缓存/数据库读取最新权限。
- 密码：BCrypt；管理员重置为临时密码 + `must_change_password=1`；连续失败 5 次锁定 15 分钟。
- 不使用 Redis：`sys_user_token` 一张表即可支撑刷新、退出、吊销，保持实现简单。

### 6.2 权限计算

- 用户最终权限 = 所有启用角色的权限并集
  - `+ sys_user_permission.effect=1`（额外授予）
  - `- sys_user_permission.effect=2`（显式拒绝）
  - `+` 未过期的临时权限。
- 角色模板：`sys_role_permission`；用户微调：`sys_user_permission`。
- 权限变更后，前端重新拉取 `/api/auth/me`；服务端每次请求按最新权限校验。

### 6.3 数据权限

- 范围枚举：`1 全部`、`2 本部门`、`3 本部门及以下`、`4 本人`、`5 自定义`。
- 角色默认范围 `sys_role.data_scope`；用户可覆盖 `sys_user.data_scope_override`；多角色取**最宽**范围（并集）；如需最严，改 `DataScope` 合并策略。
- 自定义范围：`sys_role_dept` / `sys_user_dept_scope`。
- 落地方式：`@DataScope` 注解 + AOP，在 Mapper 查询前追加条件：
  - 本部门：`dept_id = 当前用户部门`；
  - 本部门及以下：MySQL 8 递归 CTE 或 `dept_path` 前缀匹配；
  - 本人：`created_by = 当前用户`（或 `employee_id = 当前员工`）；
  - 自定义：`dept_id IN (自定义部门集合)`。
- 因此所有业务单据/主数据都要有 `dept_id` 和 `created_by` 字段；明细表从主表继承。

### 6.4 授权边界

- `sys_role.role_level`：超管 99，普通角色 1~98。
- 操作人可授予的最高角色层级 = 其所有角色中的最大 `role_level`。
- 规则：
  - 不能授予 `role_level` 高于自己的角色；
  - 不能授予自己没有的权限；
  - 不能重置/停用层级不低于自己的用户；
  - 不能删除自己或内置角色；
  - 违规操作返回 403，并写入 `sys_operation_log`。
- 多角色/职位变动：新增角色时计算“新增权限清单”，前端确认后写入 `sys_user_role`，必要时写 `sys_user_permission`，并记录 `sys_operation_log`（`log_type=授权`）。

### 6.5 菜单与按钮

- `sys_permission` 四类：目录、菜单、按钮、接口。
- 登录后：
  - `/api/auth/me` 返回用户、角色、权限编码集合；
  - `/api/auth/menus` 返回当前用户可见的菜单树；
  - 前端用菜单树 `router.addRoute` 动态注册路由，侧边栏按树渲染；
  - 按钮用 `v-permission="'system:user:add'"` 指令控制显示；
  - 接口用 `@RequiresPermission("system:user:add")` + 拦截器校验，非法访问返回 403 并记录。

---

## 7. 任务书覆盖矩阵（初版）

| 任务书条目 | 对应表/视图 |
|------------|-------------|
| 1.1 登录与退出 | `sys_user`、`sys_user_token`、`sys_operation_log` |
| 1.2 密码管理 | `sys_user.password_hash`、`must_change_password`、`sys_operation_log` |
| 1.3 操作日志 | `sys_operation_log` |
| 2.1 用户管理 | `sys_user`（含注册审核字段）、`sys_dept`、`employees` |
| 2.2 角色管理 | `sys_role`、`sys_role_permission` |
| 2.3 角色授予 | `sys_user_role`、`sys_user_permission`、`sys_operation_log` |
| 2.4 多角色与权限增量 | `sys_user_role`、`sys_user_permission`、`sys_operation_log` |
| 3.1 权限项维护/动态路由 | `sys_permission` |
| 3.2 数据权限（部门/本人） | `sys_role.data_scope`、`sys_role_dept`、`sys_user.data_scope_override`、`sys_user_dept_scope` |
| 3.3 授权边界 | `sys_role.role_level`、`sys_operation_log` |
| 3.4 接口鉴权 | `sys_permission`（type=4）、`@RequiresPermission`、`sys_operation_log` |
| 4.1 物料与 BOM | `item_categories`、`coding_rules`、`items`、`bom`、`bom_item`、`process`、`process_route` |
| 4.2 供应商与仓库 | `suppliers`、`warehouses`、`warehouse_locations` |
| 4.3 工序与工时定额 | `process`、`process_route`、`work_centers` |
| 4.4 批量导入 | `import_batches`（`error_detail JSON`） |
| 5.1 员工与职位 | `employees`（`position_id`）、`positions` |
| 5.2 班次与班组 | `shifts`、`teams`、`team_members` |
| 5.3 智能排班 | `schedule_plans`、`schedule_details`、`work_orders`、`process_route`、`employee_attendance` |
| 5.4 出勤与工时 | `employee_attendance`、`production_reports` |
| 6.1 采购申请 | `purchase_requisitions`、`purchase_requisition_items` |
| 6.2 采购订单 | `purchase_orders`、`po_items`、`purchase_order_changes` |
| 6.3 到货与入库 | `goods_receipts`、`goods_receipt_items`、`inbound_orders` |
| 6.4 历史价格 | `supplier_prices` |
| 7.1 入库管理 | `inbound_orders`、`inbound_order_items`、`inventory`、`stock_movements` |
| 7.2 出库管理 | `outbound_orders`、`outbound_order_items`、`inventory`、`stock_movements` |
| 7.3 盘点管理 | `inventory_counts`、`inventory_count_items` |
| 7.4 查询与预警 | `inventory`、`items.safety_stock`、`v_inventory_alert` |
| 8.1 生产工单 | `work_orders`、`work_order_materials`、`bom` |
| 8.2 生产报工 | `production_reports` |
| 8.3 完工入库 | `work_order_completions`、`inbound_orders` |
| 8.4 生产统计 | `v_work_order_progress`、`v_production_daily` |
| 9.1 材料成本 | `bom`、`supplier_prices`、`inventory_cost`、`work_order_costs` |
| 9.2 人工成本 | `production_reports.work_hours`、`cost_rates`、`salary` |
| 9.3 制造费用 | `manufacturing_overheads`、`work_order_costs` |
| 9.4 成本核算 | `work_order_costs`、`sales_order_costs`、`inventory_cost` |
| 9.5 经营收支 | `financial_transactions`（报表按需聚合） |

---

## 8. 质量校验清单（实施时逐项打勾）

- [ ] 任务书 9 大模块每个条目都有对应表/字段/视图（见第 7 节）。
- [ ] 每张表都有主键；业务编码有唯一索引；`record_id` 有唯一索引。
- [ ] 每个外键都有索引；删除策略明确（RESTRICT/CASCADE/SET NULL）。
- [ ] 主数据满足 3NF；1:N 用明细表；无重复组、无逗号分隔多值字段。
- [ ] 金额/数量/工时使用 DECIMAL；不用 FLOAT/DOUBLE。
- [ ] 状态字段有注释枚举；关键状态有索引。
- [ ] 业务单据有 `dept_id`、`created_by`，支持数据权限。
- [ ] 库存唯一键 `(item_id, warehouse_id, location_id, batch_no)`；库存扣减有行锁/事务。
- [ ] 单据号唯一；单号生成有并发保护。
- [ ] 主数据软删除；业务单据状态作废；查询默认过滤已删除。
- [ ] 每个模块的统计需求有视图或服务层聚合方案。
- [ ] DDL 在 MySQL 8.0.42 实际执行通过；演示数据可插入。
- [ ] 关键查询 `EXPLAIN` 命中索引；无全表扫描的列表查询。
- [ ] 无“无人使用”的表；每张表都能在第 7 节找到用途。
- [ ] `erp` 旧库不被修改；`erp_v2` 可重复初始化（脚本可重跑）。
- [ ] 每个模块完成后 git 提交，可回档。

---

## 9. 分阶段实施建议

| 阶段 | 内容 | 交付 |
|------|------|------|
| 0 | 本文档审核、表清单定稿 | 你确认 A 方案 |
| 1 | `erp_v2` 全量 DDL + 系统管理演示数据 + ER 图/数据字典 | SQL 脚本、ER 图、README 系统管理章节 |
| 2 | 系统管理后端：登录/令牌/拦截器/密码/用户/角色/权限/授权/数据权限/日志 | 可调用 API + 联调记录 |
| 3 | 系统管理前端：登录页、动态菜单/路由、用户/角色/权限/日志页面 | 可演示界面 |
| 4 | 基础数据 → 员工排班 → 采购 → 库存 → 生产 → 成本财务（逐模块） | 每模块 API + 页面 + README 章节 |
| 5 | 联调、演示数据、统计视图、导入导出、验收 | 完整演示 + README |

> 每个阶段结束：更新 `NOTES.md`、更新 `README.md` 对应章节、git 提交并推送；你确认后再进入下一阶段。

---

## 10. 最终决策汇总（v1.0）

| 编号 | 决策 |
|------|------|
| Q13 | **A**：内部外键用 `id`，对外 API/前端用 `record_id` |
| Q14 | **B**：五级数据权限（全部/本部门/本部门及以下/本人/自定义） |
| Q15 | **A**：后端菜单树 + 前端动态路由 + `v-permission` + 接口注解 |
| Q16 | **A**：销售模块保留为附加模块 |
| Q17 | **A**：单据简单审批（`status + audited_by/audited_at/audit_remark`） |
| Q18 | **JWT 双 token 无感认证（简单版）**：access 30 分钟 + refresh 7 天 + 轮换 + `sys_user_token`，无 Redis |
| Q19 | **65 张表**：保留 `bom_item`、`work_centers`、`purchase_order_changes`、`production_equipment`、销售 3 张；删除一人多职等 11 张 |
| Q20 | **A**：阶段一验收清单全部真实可用 |

多角色数据范围默认取**最宽**（并集）；如需改成“最严”，在实现时调整 `DataScope` 合并策略。