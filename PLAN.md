# ERP 毕业设计完整方案（实施计划）v1.0

> **状态：方案已确认；阶段 1（数据库）、阶段 2（系统管理后端）、阶段 3（系统管理前端）、阶段 4（基础数据）、阶段 5（员工与排班）、阶段 6（采购管理）、阶段 7（库存管理）、阶段 8（生产管理）、阶段 9（成本与财务）、阶段 10（销售适配 + 总验收）已完成（2026-12-13，等待最终验收）。** 后续阶段按本文档推进，每阶段结束等待用户验收。
> 相关文档：[NOTES.md](NOTES.md)（工作笔记）｜[DB_DESIGN.md](DB_DESIGN.md)（数据库设计）｜[TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)（逐表必要性）
> 日期：2026-12-13

---

## 1. 目标与范围

在现有半成品 ERP 基础上升级为满足 `taskList.txt` 九大模块要求的系统：

- 后端：Java 17 + Spring Boot 4 + MyBatis-Plus + MySQL 8；
- 前端：Vue 3 + Element Plus + axios；
- 数据库：新建 `erp_v2`，旧 `erp` 库保持不动；
- **第一阶段只实现“数据库 + 系统管理（任务书模块 1+2+3）”**；其余模块按本方案阶段推进，每个阶段开始前再与你确认（Q1=D、Q6）；
- 最终交付以根目录 `README.md` 为模块说明文档，未完成模块保留章节、内容留空（Q5）。

---

## 2. 已确认决策汇总（Q1-Q20）

| 编号 | 决策 |
|------|------|
| Q1 | 先做“数据库 + 系统管理”，其余模块视时间再定 |
| Q2 | 新建 `erp_v2` 并行，不直接覆盖旧 `erp` |
| Q3 | 允许删除无用表、重构字段，并同步修改前后端 |
| Q4 | 本机实际建库、启动后端/前端、逐模块联调 |
| Q5 | 只做 `README.md`；每模块介绍；未完成模块留空 |
| Q6 | 先出完整方案文档并确认，再分阶段实施、每阶段确认 |
| Q7 | 系统管理阶段做模块 1+2+3（登录/密码/日志 + 用户/角色/授权 + 权限/数据权限/接口鉴权） |
| Q8 | 一次性设计九大模块完整模型（本文档 + DB_DESIGN 供审核） |
| Q9 | 自研 JWT + 拦截器 + AOP 日志，不引入 Spring Security |
| Q10 | 重新生成演示数据；旧 `erp` 库不动 |
| Q11 | BIGINT 自增主键 + 审计字段 + 主数据软删除 + `sys_*` 系统表；另加 `record_id` |
| Q12 | 严格 MVC：Controller → Service 接口 → ServiceImpl → Mapper；自动化优先 Service 层，触发器次选 |
| Q13 | **A**：内部外键用自增 `id`，对外 API/前端用 `record_id` |
| Q14 | **B**：五级数据权限（全部/本部门/本部门及以下/本人/自定义） |
| Q15 | **A**：后端菜单树 + 前端动态路由 + `v-permission` + 接口注解鉴权 |
| Q16 | **A**：销售模块保留为附加模块，暂不优先开发 |
| Q17 | **A**：单据用 `status + audited_by/audited_at/audit_remark` 简单审批 |
| Q18 | **JWT 双 token 无感认证**（简单版）：access + refresh、轮换、`sys_user_token`、无 Redis |
| Q19 | **65 张表**：保留 `bom_item`、`work_centers`、`purchase_order_changes`、`production_equipment`、销售 3 张；删除一人多职等 11 张 |
| Q20 | **A**：阶段一验收清单全部真实可用 |

### 2.1 补充约定（2026-12-13 用户追加）

| 编号 | 约定 |
|------|------|
| Q21 | **新建 ER 图**，不更新旧图；采用 **Mermaid Markdown**（GitHub/浏览器可直接查看），放在 `erp/docs/ER_DIAGRAM.md`，不生成无意义图片 |
| Q22 | 尽量用 **MyBatis-Plus** 减少代码量：`ServiceImpl`、`updateById`、`lambdaQuery`、`saveBatch` 等；严格 MVC，**必须使用 VO/DTO 层** |
| Q23 | 不做截图；浏览器演示后，在 `README.md` 用文字写清“在『某菜单 → 某页面』点击『某按钮』”的路径与操作 |
| Q24 | 非必要不产出图片/图表，节省时间与算力 |

---

## 3. 最终数据库模型（erp_v2）

- **65 张表 + 4 个统计视图**，明细见 [DB_DESIGN.md](DB_DESIGN.md) 第 3 节：

| 模块 | 表数 | 内容 |
|------|------|------|
| 系统管理 | 11 | 部门、用户、角色、权限、用户角色、角色权限、用户权限微调、角色/用户数据范围、双 token、统一日志 |
| 基础数据 | 11 | 物料分类、编码规则、物料、BOM 主表/明细、工序、工艺路线、工作中心、供应商、仓库、库位 |
| 员工与排班 | 9 | 员工、职位、班次、班组、班组成员、排班计划/明细、考勤、工资 |
| 采购 | 8 | 采购申请/明细、采购订单/明细、订单变更、到货验收/明细、历史价格 |
| 库存 | 8 | 库存、流水、入库/明细、出库/明细、盘点/明细 |
| 生产 | 5 | 工单、工单物料、报工、完工入库、设备 |
| 成本财务 | 9 | 应收、应付、收付款、销售订单成本、工单成本、费率、制造费用、库存价值、经营收支 |
| 销售附加 | 3 | 客户、销售订单、销售明细 |
| 批量导入 | 1 | 导入批次（含错误明细 JSON） |

**关键规范：**

- 主键 `id BIGINT UNSIGNED AUTO_INCREMENT`；业务表另有 `record_id CHAR(32)`；
- `record_id = MD5(名称/单号 + "|" + 创建时间 yyyyMMddHHmmssSSS)`，唯一索引兜底，碰撞重试；
- 内部外键用 `id`；对外 API/前端用 `record_id`；
- 审计字段：`created_at/updated_at/created_by/updated_by`；主数据 `is_deleted` 软删除；
- 金额 `DECIMAL(18,2)`、单价 `DECIMAL(18,4)`、数量 `DECIMAL(18,4)`、工时 `DECIMAL(10,2)`；
- 数据权限：`sys_role.data_scope` + `sys_user.data_scope_override` + `sys_role_dept`/`sys_user_dept_scope`；
- 日志：统一 `sys_operation_log`，`log_type` 区分登录/退出/授权/数据变更/非法访问；
- 审批：单据 `status + audited_by/audited_at/audit_remark`；
- 统计：`v_work_order_progress`、`v_production_daily`、`v_inventory_alert`、`v_financial_summary` 四个视图。

---

## 4. 工程改造方案

### 4.1 后端（继续使用现有 `erp` 工程）

- **数据源**：直接修改本地 `application.yaml`（已从 git 取消追踪并写入 `.gitignore`）：注释旧 `erp` 的 `url` 行，新增 `erp_v2` 的 `url` 行；不新建 profile 文件；旧 `erp` 库不再写入；
- **包结构**（按模块分包，保持现有 MVC）：

```
com.sistaaa.erp
├── common/        Result、PageResult、异常、分页、校验、审计字段填充
├── security/      JWT、双 token、登录拦截器、密码编码、@RequiresPermission、@DataScope
├── system/        dept / user / role / permission / auth / log
├── masterdata/    itemCategory / codingRule / item / bom / process / workCenter / supplier / warehouse
├── hr/            employee / position / shift / team / schedule / attendance / salary
├── purchase/      requisition / order / change / receipt / supplierPrice
├── inventory/     inventory / movement / inbound / outbound / count
├── production/    workOrder / material / report / completion / equipment
├── finance/       receivable / payable / payment / cost / overhead / transaction
└── sales/         customer / salesOrder / soItem（附加模块）
```

- 每个模块保持：`Controller → IService → ServiceImpl → Mapper`；**DTO/VO 与 Entity 分离，必须使用 VO/DTO 层**；
- **尽量用 MyBatis-Plus 减少样板代码**：继承 `ServiceImpl`，更新用 `updateById`，查询用 `lambdaQuery()`，批量用 `saveBatch`；复杂查询写 XML；
- 统一：`Result<T>`、`PageResult<T>`、参数校验、全局异常、事务、逻辑删除、审计字段自动填充。

### 4.2 前端（继续使用现有 `erpVue`）

- 保留 Vue3 + Element Plus 视觉风格与现有页面；
- 新增：登录页、用户 store、动态路由、菜单树渲染、`v-permission` 指令、403/404 页面；
- `utils/request.ts`：
  - 请求头自动带 `Authorization: Bearer <accessToken>`；
  - 401 时调用 `/api/auth/refresh`，成功后重放原请求；失败跳登录；
  - 刷新并发用队列，避免多次刷新；
- 系统管理页面：部门、用户、角色、权限树、角色授权、用户授权微调、操作日志、个人中心/改密；
- 现有业务页面逐步适配新 API 与 `record_id`。

### 4.3 API 约定

| 前缀 | 用途 |
|------|------|
| `/api/auth/*` | 登录、退出、刷新、当前用户、菜单树、改密 |
| `/api/system/*` | 部门、用户、角色、权限、授权、日志 |
| `/api/items`、`/api/bom`、`/api/suppliers`、`/api/warehouses` 等 | 沿用现有业务路径，减少前端改动 |
| `/api/purchaseRequisitions`、`/api/goodsReceipts`、`/api/inventoryCounts`、`/api/productionReports`、`/api/costs`、`/api/finance` | 新增模块 |

- 统一返回 `{code, msg, data}`；分页返回 `{list, total, page, pageSize}`；
- 接口鉴权：`@RequiresPermission("system:user:add")` + 拦截器；非法访问 403 并写日志。

### 4.4 SQL 脚本组织

```
erp/src/main/resources/sql/erp_v2/
├── 00_database.sql          -- 建库、字符集
├── 01_system.sql            -- 11 张系统表
├── 02_masterdata.sql        -- 11 张基础数据
├── 03_hr.sql                -- 9 张人事
├── 04_purchase.sql          -- 8 张采购
├── 05_inventory.sql         -- 8 张库存
├── 06_production.sql        -- 5 张生产
├── 07_finance.sql           -- 9 张财务
├── 08_sales.sql             -- 3 张销售
├── 09_import.sql            -- 1 张导入
├── 10_views.sql             -- 4 个视图
├── 20_seed_system.sql       -- 管理员/角色/权限/部门
├── 21_seed_demo.sql         -- 演示业务数据
└── 99_drop_all.sql          -- 仅开发环境使用
```

- 脚本可重复执行：建库 `IF NOT EXISTS`；开发期 `99_drop_all.sql` 先清理；
- DDL 全部带中文 `COMMENT`；执行后在 MySQL 8.0.42 验证外键、索引、演示数据。

---

## 5. 阶段计划（每个阶段结束：更新笔记/README → git commit+push → 你确认）

| 阶段 | 内容 | 交付物 | 验收 |
|------|------|--------|------|
| **0（当前）** | 需求与设计确认 | NOTES、DB_DESIGN、TABLE_JUSTIFICATION、本方案 | 你确认本方案与 Q8-A |
| **1** | `erp_v2` 建库 + 65 表 + 4 视图 + 系统演示数据 + 新建 Mermaid ER 图 + README 骨架 | SQL 脚本、`erp/docs/ER_DIAGRAM.md`、README 骨架 | SQL 在 MySQL 8.0.42 执行通过；表数/索引/外键核对 |
| **2** | 系统管理后端（模块 1+2+3） | 登录/刷新/退出、用户/角色/权限/部门/授权/数据权限/日志 API | 接口联调通过；权限/数据权限用例通过 |
| **3** | 系统管理前端 | 登录页、动态菜单/路由、系统管理页面、按钮权限 | 浏览器可演示；README 文字记录操作路径 |
| **4** | 基础数据（模块 4） | 物料分类/编码/物料/BOM/工序/工艺/工作中心/供应商/仓库/库位 + Excel 导入 | 页面 + API + 导入校验 |
| **5** | 员工与排班（模块 5） | 员工/职位/班次/班组/排班/考勤/工资 + 智能排班 | 排班建议/冲突校验可演示 |
| **6** | 采购（模块 6） | 申请审批、订单/变更、到货验收、历史价格 | 采购全流程可演示 |
| **7** | 库存（模块 7） | 入库/出库/盘点/查询预警 | 库存流水与预警可演示 |
| **8** | 生产（模块 8） | 工单/BOM 展开领料/报工/完工入库/统计 | 工单全流程可演示 |
| **9** | 成本财务（模块 9） | 材料/人工/制造费用、订单成本、库存价值、经营收支 | 成本报表可演示 |
| **10** | 销售适配 + 总验收 | 销售页面适配、README 补全、演示数据、测试记录 | 全系统验收 |

> 阶段 4-10 按 Q1=D “其余模块视时间再定”；每个阶段开始前我会再次与你确认，不一次性全部开工。

---

## 6. README 结构（最终交付文档）

根目录 `README.md`，按模块分节；未完成模块保留标题、内容留空（Q5）：

1. 项目简介与技术栈
2. 环境要求与启动步骤（MySQL / 后端 / 前端）
3. 数据库说明（erp_v2、65 张表、ER 图链接）
4. 系统管理（模块 1-3）
5. 用户与角色（模块 2）
6. 权限管理（模块 3）
7. 基础数据（模块 4）
8. 员工与排班（模块 5）
9. 采购管理（模块 6）
10. 库存管理（模块 7）
11. 生产管理（模块 8）
12. 成本与财务（模块 9）
13. 销售附加模块
14. 账号与权限说明（初始管理员、角色模板）
15. 未完成/待办

每个已完成模块写：功能清单、页面路径、主要 API、相关表、演示账号/数据；未完成模块留空。

---

## 7. 阶段一验收清单（Q20=A）

### 数据库

- [ ] `erp_v2` 建库成功；65 张表 + 4 视图；外键/索引/注释齐全；
- [ ] 系统表 + 角色/权限模板 + 部门 + 演示用户数据可查询；
- [ ] `record_id` 唯一索引生效；内部外键为 `id`。

### 后端

- [ ] 登录、退出、refresh、`/me`、菜单树、改密；
- [ ] access/refresh 双 token；刷新轮换；退出/改密吊销；
- [ ] 用户 CRUD、注册审核、启停用、部门归属；
- [ ] 角色 CRUD、角色权限模板；
- [ ] 角色授予、多角色、权限增量清单、授权边界；
- [ ] 权限树 CRUD（目录/菜单/按钮/接口）；
- [ ] 数据权限（五级；至少本部门+本人可演示）；
- [ ] 接口鉴权（`@RequiresPermission`），403 记录日志；
- [ ] 统一操作日志（登录/授权/数据变更/非法访问）。

### 前端

- [ ] 登录页、Token 存储、401 自动刷新、失败跳登录；
- [ ] 动态菜单与动态路由；按钮 `v-permission`；
- [ ] 部门/用户/角色/权限/授权/日志页面可用；
- [ ] 个人中心改密；403 页面；
- [ ] 浏览器实际演示通过。

### 交付

- [ ] `README.md` 模块 1-3 内容完整；其余模块标题留空；
- [ ] 演示数据可登录、可操作；
- [ ] git 提交并推送；笔记同步。

---

## 8. 验证与质量门禁

| 检查 | 方式 |
|------|------|
| SQL | 本机 MySQL 8.0.42 执行；`SHOW TABLES`、`information_schema` 核对表/索引/外键 |
| 后端编译/启动 | `erp/mvnw.cmd clean package`；`mvnw spring-boot:run`（8084） |
| 接口 | curl/Postman 覆盖登录、权限、数据权限、日志 |
| 前端 | `npm install` + `npm run dev`；浏览器实际操作；README 用文字描述页面路径与操作，不截图 |
| 回归 | 每阶段结束跑关键接口 + 页面；旧 `erp` 库不写入 |
| 代码规范 | 严格 MVC 分层；DTO/VO/Entity 分离且必须使用 VO/DTO；优先 MyBatis-Plus 减少样板代码；事务；参数校验；统一异常 |
| 安全 | 密码 BCrypt；JWT 密钥环境变量；数据库口令环境变量；不提交密钥 |

---

## 9. Git 与回档

- 分支：`claude/db-schema-requirements-4d09f7`；远程已切换 SSH；
- 每完成一个小进度：`git add` → `git commit` → `git push`；
- 需要回档：未推送用 `git reset --hard <commit>`；已推送用 `git revert <commit>` 或新建修复分支；
- 每个阶段开始前打一个 tag/记录 commit，便于对比。

---

## 10. 风险与应对

| 风险 | 应对 |
|------|------|
| Spring Boot 4 + MyBatis-Plus 兼容性 | 先用最小示例验证启动；必要时降级到 Spring Boot 3.x（需你确认） |
| 双 token 刷新并发 | axios 刷新队列；服务端 refresh 轮换 + 唯一索引 |
| 数据权限复杂 | 先实现本部门/本人，再补本部门及以下/自定义；每步用例验证 |
| 动态路由 | 后端菜单树固定结构；前端先静态兜底再动态注册 |
| 65 张表维护 | 模块分包、代码生成、统一 CRUD、视图报表、阶段门禁 |
| 旧前端页面不兼容 | 逐模块适配；旧页面暂保留，不一次性删除 |
| 公开仓库曾是明文口令 | 改用环境变量；轮换数据库口令；不提交密钥 |

---

## 11. 请你最终确认

1. **确认 Q8-A**：采用本方案 + [DB_DESIGN.md](DB_DESIGN.md) 的 65 张表完整模型；
2. **确认本方案**：阶段划分、API 约定、README 结构、验收清单；
3. **确认阶段 1 可以开始**：先建 `erp_v2` + 65 表 + 4 视图 + 系统演示数据 + 新建 `erp/docs/ER_DIAGRAM.md`（Mermaid）+ README 骨架（仍不改业务代码）；
4. 如果同意，我会把本文件提交并推送，然后按阶段 1 开始执行；每完成一步同步 `NOTES.md`。
