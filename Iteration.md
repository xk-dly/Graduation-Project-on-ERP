# ERP 管理系统（毕业设计）

基于 Spring Boot + MyBatis-Plus + MySQL + Vue 3 + Element Plus 的 ERP 系统，覆盖任务书要求的九大模块，并保留现有销售模块作为附加模块。

> 当前阶段：**阶段 1-10 全部完成**（数据库、系统管理、基础数据、员工与排班、采购、库存、生产、成本财务、销售附加模块）；已完成全系统回归，等待最终验收。
> 第二轮使用体验优化（2026-12-14）：销售订单预估收益、采购申请一键转单、确认订单生成应付/应收、验收自动生成入库草稿、首页待办中心与经营看板、财务报表盈亏叠加图、生产统计增强。
> 后续可执行计划：README 第 19 节“模块细节优化与改进”（按约定逐项确认）。
> 本文档按模块分节；未完成模块保留标题、内容留空。模块细节优化项统一记录在文末 [第 19 节](#19-模块细节优化与改进全部阶段完成后处理)。

---

## 1. 项目简介与技术栈

| 层 | 技术 |
|----|------|
| 后端 | Java 17、Spring Boot 4、MyBatis-Plus 3.5、MySQL 8 |
| 前端 | Vue 3、Vite、Element Plus、axios、Pinia、Vue Router |
| 数据库 | MySQL 8.0，库名 `erp_v2` |
| 鉴权 | 自研 JWT 双 token（access + refresh）+ 拦截器 + AOP 操作日志 |
| 代码规范 | 严格 MVC：Controller → IService → ServiceImpl → Mapper；必须使用 VO/DTO 层；尽量用 MyBatis-Plus 减少样板代码 |

---

## 2. 环境要求与启动步骤

### 2.1 环境

- JDK 17+（注意：本机 `JAVA_HOME` 默认可能是 JDK 8，Maven 编译/启动前需切换到 JDK 17）
- MySQL 8.0+
- Node.js 22+ / npm 10+
- Maven（可使用 `erp/mvnw.cmd` 或 `erp/mvnw`）

### 2.2 初始化数据库

1. 确认本机 MySQL 已启动；
2. 按顺序执行 `erp/src/main/resources/sql/erp_v2/` 下的脚本：

```text
00_database.sql
01_system.sql
02_masterdata.sql
03_hr.sql
04_purchase.sql
05_inventory.sql
06_sales.sql
07_production.sql
08_finance.sql
09_import.sql
10_views.sql
11_constraints.sql
20_seed_system.sql
21_seed_demo.sql
22_seed_masterdata_permissions.sql
23_active_code_unique.sql
24_seed_hr_permissions.sql
25_active_code_hr.sql
26_seed_purchase_permissions.sql
27_seed_inventory_permissions.sql
28_seed_production_permissions.sql
29_seed_finance_permissions.sql
30_seed_sales_permissions.sql
```

> `23b_active_code_unique_remaining.sql` 只用于修复“执行 23 时在 BOM 外键处中断”的已有库；新库不需要执行。

3. `application.yaml` 已从 git 取消追踪（写入 `.gitignore`），本地可明文配置；当前 `url` 已指向 `erp_v2`，旧 `erp` 行保留为注释。

### 2.3 启动后端

```bash
cd erp
./mvnw spring-boot:run
```

默认端口：`8084`。

### 2.4 启动前端

```bash
cd erpVue
npm install
npm run dev
```

开发环境 `/api` 代理到 `http://localhost:8084`。

---

## 3. 数据库说明

- 数据库：`erp_v2`
- 规模：**65 张表 + 4 个统计视图**
- 表清单与字段：`erp/src/main/resources/sql/erp_v2/`
- ER 图：`erp/docs/ER_DIAGRAM.md`（Mermaid，可在 GitHub / VS Code 中查看）
- 设计文档：`DB_DESIGN.md`、`TABLE_JUSTIFICATION.md`
- 关键约定：
  - 每张业务表有 `id BIGINT` 自增主键；主数据/单据/明细有 `record_id CHAR(32)`（MD5(名称+创建时间)）；
  - 内部外键用 `id`，对外 API/前端用 `record_id`；
  - 主数据软删除；业务单据用状态作废；
  - 数据权限五级：全部 / 本部门 / 本部门及以下 / 本人 / 自定义；
  - 统一日志表 `sys_operation_log`，`log_type` 区分登录/退出/授权/数据变更/非法访问。

### 3.1 演示账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `admin123` | 超级管理员 |
| `sales_li` | `123456` | 普通员工（销售部） |
| `purchase_wang` | `123456` | 普通员工（采购部） |
| `warehouse_zhang` | `123456` | 普通员工（仓储部） |
| `worker_zhao` | `123456` | 普通员工（生产部） |
| `finance_chen` | `123456` | 部门经理（财务部） |
| `hr_liu` | `123456` | 部门经理（人事部） |

> 以上账号均可直接登录；管理员拥有全部权限，其他账号按角色授权。

---

## 4. 系统管理（任务书模块 1）

- 登录/退出：`/login` 输入账号密码登录；右上角头像菜单可“退出登录”；令牌失效自动跳转登录页。
- 登录状态：access token 短时 + refresh token 无感刷新；退出、改密、管理员重置密码会吊销令牌。
- 修改密码：右上角头像 → 修改密码；修改成功后需重新登录。
- 操作日志：系统管理 → 操作日志（`/system/logs`），可按类型、关键词、日期查询，记录登录、退出、授权、数据变更、非法访问。
- 登录演示：`admin / admin123`；普通员工 `sales_li / 123456`。

---

## 5. 用户与角色管理（任务书模块 2）

- 用户管理：系统管理 → 用户管理（`/system/users`）。
  - 支持关键词、状态、部门筛选与分页；
  - “新增用户”“编辑”“删除”“启用/停用”“重置密码”“审核”“分配角色”；
  - 注册用户状态为“待审核”，管理员在“审核”中通过或拒绝；
  - 分配角色时先“预览新增权限”，确认后“确认授予”；
  - 数据权限自动生效：`sales_li` 为“本人”，只看到自己的数据。
- 角色管理：系统管理 → 角色管理（`/system/roles`）。
  - 新增/编辑/删除角色，维护角色层级、数据范围、状态；
  - 角色权限模板：树形勾选目录/菜单/按钮/接口权限；
  - 内置角色不可删除；已分配给用户的角色不可删除。
- 操作路径示例：系统管理 → 用户管理 → 新增用户 → 填写用户名/密码/姓名/部门/角色 → 保存。

---

## 6. 权限管理（任务书模块 3）

- 权限项维护：系统管理 → 权限管理（`/system/permissions`）。
  - 目录、菜单、按钮、接口四类权限；
  - 维护权限编码、名称、前端路由、组件、接口路径、图标、排序、状态；
  - 权限树支持新增/编辑/删除（有下级或被角色引用时禁止删除）。
- 动态菜单/路由：登录后调用 `/api/auth/menus`，前端按菜单树动态注册路由；未实现模块显示“该模块将在后续阶段实现”。
- 按钮权限：`v-permission` 指令按权限编码隐藏按钮；普通员工看不到“新增用户”等按钮。
- 接口鉴权：后端 `@RequiresPermission` 校验，无权限返回 403 并写入非法访问日志。
- 数据权限：五级模型（全部/本部门/本部门及以下/本人/自定义）；当前系统用户列表已应用。
- 授权边界：不能授予高于自己层级的角色，不能授予自己没有的权限。

---

## 7. 基础数据管理（任务书模块 4）

- 物料分类：基础数据 → 物料分类（`/masterdata/itemCategories`），树形分类 CRUD。
- 物料管理：基础数据 → 物料管理（`/masterdata/items`）。
  - 支持关键词、分类、类型、状态筛选；
  - 新增/编辑/删除物料；维护编码、名称、分类、类型、规格、单位、价格、安全库存；
  - 批量导入：下载 Excel 模板 → 填写 → 上传，按物料编码新增或更新，逐行校验并返回错误明细；
  - 数据导入页：基础数据 → 数据导入（`/masterdata/import`）。
- BOM 管理：基础数据 → BOM 管理（`/masterdata/bom`）。
  - BOM 主表 + 明细分离；维护父件、版本、产出、状态、生效/失效日期；
  - 明细行维护子件、用量、损耗率、工序；
  - 同一产品同一版本唯一。
- 工序管理：基础数据 → 工序管理（`/masterdata/processes`），工序类型、标准工时、设备类型、默认工作中心。
- 工艺路线：基础数据 → 工艺路线（`/masterdata/processRoutes`），产品、BOM、工序顺序、标准工时、工作中心。
- 工作中心：基础数据 → 工作中心（`/masterdata/workCenters`），车间/产线/工位、日产能、机器工时费率、所属部门。
- 供应商：基础数据 → 供应商管理（`/masterdata/suppliers`），编码、联系人、电话、地址、付款条款。
- 仓库：基础数据 → 仓库管理（`/masterdata/warehouses`），编码、位置、管理员、容量。
- 库位：基础数据 → 库位管理（`/masterdata/locations`），所属仓库、库位编码/名称、库区。
- 编码规则：基础数据 → 编码规则（`/masterdata/codingRules`），规则编码、适用对象、前缀、日期格式、流水号长度/重置周期；支持“生成编码”示例。

> 主数据采用软删除；编码唯一性使用 `active_*` 生成列 + 唯一索引，删除后可以重新创建同一编码，不会被旧软删除记录卡住。

---

## 8. 员工与排班管理（任务书模块 5）

- 职位管理：员工与排班 → 职位管理（`/hr/positions`），岗位、薪级、基础工时单价、工作范围、所属部门。
- 员工管理：员工与排班 → 员工管理（`/hr/employees`），员工编号、姓名、性别、身份证、部门、主职位、入职/离职日期、状态。
- 班次管理：员工与排班 → 班次管理（`/hr/shifts`），起止时间、休息分钟、是否跨天。
- 班组管理：员工与排班 → 班组管理（`/hr/teams`），班组 CRUD、组长、成员添加/移除。
- 排班管理：员工与排班 → 排班管理（`/hr/schedules`）。
  - 排班计划列表、详情、删除；
  - 智能排班：选择日期范围/部门，按“进行中/已下达工单 + 工艺路线标准工时 + 人员可用工时”生成建议；
  - 建议表标记“可排/冲突”，可勾选应用，生成排班计划；
  - 计划详情中可人工添加/移除明细并保存；
  - 冲突校验：同一员工同一天只能有一条排班，日期必须在计划范围内，员工/班次必须启用。
- 考勤管理：员工与排班 → 考勤管理（`/hr/attendance`），工作日期、签到/签退、实际工时、加班工时、状态（正常/迟到/早退/缺勤/请假/加班）。
- 工资管理：员工与排班 → 工资管理（`/hr/salary`），基本工资、计薪工时、工时单价、计件、加班费、奖金、扣款、个税、实发；未填实发金额时按公式自动计算。
- 操作路径示例：员工与排班 → 排班管理 → 智能排班 → 选择日期范围和部门 → 生成建议 → 勾选 → 应用选中建议。

---

## 9. 采购管理（任务书模块 6）

- 采购申请：采购管理 → 采购申请（`/purchase/requisitions`）。
  - 新增/编辑：选择申请部门、申请人、申请/需求日期，维护物料、数量、预估单价、用途；
  - 状态流转：草稿(0) → 提交 → 待审批(1) → 审批通过(2) / 拒绝(3)；
  - 已审批的申请在创建采购订单时可选为来源，申请状态变为“已转订单(4)”；
  - 只有草稿、已拒绝、已取消的申请可以删除；已生成订单的申请禁止删除。
- 采购订单：采购管理 → 采购订单（`/purchase/orders`）。
  - 新增：选择供应商、可选来源采购申请（自动带出申请明细）、下单/预计到货日期、操作员、订单明细；
  - 确认：待确认(0) → 已确认(1)，同时把每条明细的单价写入“历史价格”；
  - 变更：数量/单价/交期/供应商四类变更，生成变更单并审批；通过后自动应用到订单，拒绝则只留记录；
  - 取消：待确认/已确认可取消，已产生到货验收或已收数量时禁止取消；
  - 状态：待确认(0) / 已确认(1) / 部分到货(2) / 已完成(3) / 已取消(4)。
- 到货验收：采购管理 → 到货验收（`/purchase/receipts`）。
  - 只能对“已确认/部分到货”的采购订单登记到货；
  - 明细填写到货数量、合格数量、不合格数量，校验“合格 + 不合格 = 到货”，并校验不得超过订单剩余数量；
  - 完成验收(2) 后累计采购明细“已收数量”，并自动把订单更新为“部分到货/已完成”；取消后不累计。
- 历史价格：采购管理 → 历史价格（`/purchase/supplierPrices`）。
  - 采购订单确认时自动写入（来源=采购订单）；
  - 支持手工新增/编辑/删除（来源=手工录入）；
  - 可按供应商、物料筛选，并在行内“历史”查看该供应商+物料的历次价格。
- 操作路径示例：采购管理 → 采购申请 → 新增采购申请 → 添加物料与数量 → 保存 → 提交 → 审批通过 → 采购管理 → 采购订单 → 新增采购订单 → 选择来源申请 → 保存 → 确认 → 到货验收 → 登记到货 → 完成验收。

---

## 10. 库存管理（任务书模块 7）

- 库存查询：库存管理 → 库存查询（`/inventory/stock`）。
  - 按物料编码/名称、仓库筛选；
  - 显示库存数量、预留数量、可用数量、安全库存；
  - “仅看预警”过滤可用数量低于安全库存的记录，并标记“低于安全库存”。
- 入库管理：库存管理 → 入库管理（`/inventory/inbound`）。
  - 入库类型：采购入库、生产完工入库、其他入库；
  - 维护仓库、入库日期、操作员、来源单号，以及明细（物料、库位、批次、数量、单位成本）；
  - “完成入库”后自动增加对应库位库存并写入库存流水；
  - 采购到货验收完成后，可在采购 → 到货验收页点击“生成入库单”，自动生成采购入库草稿（带出验收合格数量与采购单价）。
- 出库管理：库存管理 → 出库管理（`/inventory/outbound`）。
  - 出库类型：生产领料、销售出库、其他出库；
  - 明细行显示所选物料/库位的可用库存；
  - “完成出库”前校验可用库存，不足时提示；完成后扣减库存并写入流水。
- 盘点管理：库存管理 → 盘点管理（`/inventory/counts`）。
  - 新建盘点单：选择仓库和盘点日期，保存后自动带出该仓库全部库存明细与账面数量；
  - 编辑盘点明细：录入实盘数量，实时显示差异数量与差异金额；
  - “开始盘点”进入盘点中；“完成盘点”按差异调整库存，并写入盘盈/盘亏流水；
  - 支持取消、删除草稿或已取消的盘点单。
- 库存流水：库存管理 → 库存流水（`/inventory/movements`）。
  - 覆盖采购入库、生产入库、其他入库、生产领料、销售出库、其他出库、盘盈、盘亏、调整九类；
  - 显示变动前后数量、成本、来源单号、操作人与时间，支持类型/仓库/日期筛选。
- 操作路径示例：库存管理 → 入库管理 → 新增入库单 → 选择仓库/库位/物料/数量 → 保存 → 完成入库 → 库存管理 → 库存查询 查看库存增加；库存管理 → 盘点管理 → 新增盘点单 → 编辑实盘数量 → 完成盘点 查看盘盈/盘亏流水。

---

## 11. 生产管理（任务书模块 8）

- 生产工单：生产管理 → 生产工单（`/production/workOrders`）。
  - 新增工单：选择产品、可选 BOM（不选自动取产品启用的 BOM）、计划产量、计划起止日期、优先级、生产部门、负责人；
  - 保存后按 BOM 自动展开工单物料需求（按 BOM 产出比例与损耗率计算，单位成本取物料成本价/采购价）；
  - 状态流转：待下达(0) → 下达 → 已下达(1) → 开始 → 生产中(2) → 完工入库后自动“已完工(3)”；可取消(4)；
  - 工单详情展示物料需求、已领数量、可用库存、库存缺口与完工进度；
  - “领料”按剩余未领数量生成生产领料出库草稿，并回写已领数量；
  - 只有待下达的工单可编辑/删除，已下达或生产中可开始/领料，完工数量达到计划产量自动完工。
- 生产报工：生产管理 → 生产报工（`/production/reports`）。
  - 按工单、工序、员工、设备登记良品/废品数量与实际工时；
  - 工时单价未填时自动取员工职位的基础工时单价，人工成本 = 工时 × 单价；
  - 报工后工单自动进入“生产中”，实际开始日期自动写入。
- 完工入库：生产管理 → 完工入库（`/production/completions`）。
  - 选择已下达/生产中的工单，填写完工数量、合格数量、入库仓库/库位；
  - 保存时自动创建并完成“生产完工入库”，增加库存并写库存流水；
  - 自动回写工单完工数量与状态，完工数量达到计划产量时标记已完工并写实际结束日期；超量完工会被拒绝。
- 设备管理：生产管理 → 设备管理（`/production/equipment`），设备编码、名称、型号、制造商、购买日期、存放位置、工作中心、状态（正常/维修中/报废）。
- 生产统计：生产管理 → 生产统计（`/production/statistics`）。
  - 工单总数、计划产量、完工数量、生产中/已完工数量；
  - 每日产量趋势图（良品/废品柱状 + 工时折线）；
  - 工单进度表、每日产量与人工成本明细。
- 操作路径示例：生产管理 → 生产工单 → 新增生产工单 → 选择产品/BOM/产量 → 保存 → 下达 → 开始 → 报工 → 领料 → 完工入库 → 生产统计查看进度与产量。

---

## 12. 成本与财务管理（任务书模块 9）

- 应收管理：成本财务 → 应收管理（`/finance/receivables`）。
  - 关联销售订单与客户，维护应收金额、到期日期、部门；
  - 支持收款核销：收款金额不得超过应收余额，自动更新已收金额与状态（未收/部分收款/已收清/逾期）；
  - 已有收款的应收账禁止修改/删除。
- 应付管理：成本财务 → 应付管理（`/finance/payables`）。
  - 关联采购订单与供应商，新增时自动带出供应商与订单金额、默认到期日 +30 天；
  - 支持付款核销，规则与应收一致；
  - 支持按采购订单生成应付（后端接口 `/api/finance/payables/from-purchase-order/{id}`）。
- 收付款流水：成本财务 → 收付款（`/finance/payments`）。
  - 展示收款/付款记录、方式、日期、操作员与外部流水号；
  - 删除收付款会回滚应收/应付金额，并删除关联的自动收支记录。
- 工单成本：成本财务 → 工单成本（`/finance/workOrderCosts`）。
  - 材料成本 = 工单物料耗用（无耗用按已领）× 单位成本；
  - 人工成本 = 报工人工成本合计；
  - 制造费用 = 当月制造费用池 × 工单工时 / 当月总工时；
  - 总成本、单位成本（总成本 / 完工数量）、完工数量；
  - 支持单个工单重新核算与批量核算。
- 销售订单成本：成本财务 → 订单成本（`/finance/salesOrderCosts`）。
  - 维护收入、材料成本、人工成本、制造费用，自动计算总成本、毛利与毛利率；
  - 销售订单收入可自动带出。
- 库存价值：成本财务 → 库存价值（`/finance/inventoryCost`）。
  - 按物料 + 仓库汇总库存数量，平均成本取物料成本价，计算库存总成本；
  - 支持“重新核算”，列表显示合计金额。
- 经营收支：成本财务 → 经营收支（`/finance/transactions`）。
  - 收入/支出流水的手工登记与维护；
  - 收付款自动生成的收支记录不可手工修改/删除（需在收付款流水中处理）。
- 财务报表：成本财务 → 财务报表（`/finance/reports`）。
  - 卡片：应收余额、应付余额、期间收入/支出/净额；
  - 月度收入/支出/净额 ECharts 柱线图；
  - 月度收支明细、类别收支明细（收入、支出、净额）。
- 操作路径示例：成本财务 → 应收管理 → 新增应收（选销售订单/客户）→ 收款；成本财务 → 工单成本 → 批量核算；成本财务 → 财务报表 查看应收应付与经营收支。

---

## 13. 销售附加模块

- 客户管理：销售管理 → 客户管理（`/sales/customers`）。
  - 客户编码、名称、联系人、电话、邮箱、地址、信用额度、状态；
  - 支持新增/编辑/删除，客户编码唯一，采用软删除。
- 销售订单：销售管理 → 销售订单（`/sales/orders`）。
  - 新增/编辑：选择客户、下单/预计发货日期、销售部门、销售员，维护物料明细（数量、单价、金额）；
  - 订单金额按明细自动合计，单号按编码规则生成；
  - 状态流转：待确认(0) → 确认 → 已确认(1) → 部分发货(2) / 已完成(3)；可取消(4)；
  - 只有待确认订单可编辑，待确认/已取消可删除；
  - “生成应收”可把订单金额一键生成应收账款（需财务权限），应收管理中立即可见并收款。
- 操作路径示例：销售管理 → 客户管理 → 新增客户 → 销售管理 → 销售订单 → 新增销售订单 → 选择客户/添加明细 → 保存 → 确认 → 生成应收 → 成本财务 → 应收管理 → 收款。

---

## 14. 账号与权限说明

- 超级管理员：全部权限，`role_level=99`；
- 系统管理员：系统管理模块权限，`role_level=90`；
- 部门经理：本部门数据范围，`role_level=50`；
- 普通员工：本部门业务操作，`role_level=10`；
- 只读用户：只读查询，`role_level=5`；
- 授权边界：只能授予不高于自身层级的角色/权限；违规操作写日志。

---

## 15. 未完成 / 待办

- [x] 阶段 1：数据库 `erp_v2`（65 表 + 4 视图）、演示数据、ER 图、README 骨架
- [x] 阶段 2：系统管理后端（模块 1+2+3）
- [x] 阶段 3：系统管理前端（登录页、动态菜单/路由、用户/角色/权限/部门/日志页面、按钮权限）
- [x] 阶段 4：基础数据（模块 4）
- [x] 阶段 5：员工与排班（模块 5）
- [x] 阶段 6：采购（模块 6）
- [x] 阶段 7：库存（模块 7）
- [x] 阶段 8：生产（模块 8）
- [x] 阶段 9：成本与财务（模块 9）
- [x] 阶段 10：销售适配 + 总验收
- [ ] 全部阶段完成后：逐模块处理 [第 19 节](#19-模块细节优化与改进全部阶段完成后处理) 的细节优化项

---

## 16. 阶段 2 系统管理后端 API（已实现）

> 后端已启动在 `8084`；`application.yaml` 为本地文件（已 gitignore），数据源 `erp_v2`。

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| POST | `/api/auth/login` | 公开 | 登录，返回 access + refresh token |
| POST | `/api/auth/refresh` | 公开 | 刷新令牌 |
| POST | `/api/auth/register` | 公开 | 注册申请（待审核） |
| POST | `/api/auth/logout` | 登录 | 退出并吊销令牌 |
| GET | `/api/auth/me` | 登录 | 当前用户、角色、权限 |
| GET | `/api/auth/menus` | 登录 | 当前用户菜单树 |
| POST | `/api/auth/change-password` | 登录 | 修改密码 |
| GET | `/api/system/users` | `system:user:list` | 用户分页（自动应用数据权限） |
| GET | `/api/system/users/{id}` | `system:user:list` | 用户详情 |
| POST | `/api/system/users` | `system:user:add` | 新增用户 |
| PUT | `/api/system/users/{id}` | `system:user:edit` | 编辑用户 |
| DELETE | `/api/system/users/{id}` | `system:user:delete` | 删除用户（软删除） |
| POST | `/api/system/users/{id}/status` | `system:user:edit` | 启用/停用 |
| POST | `/api/system/users/{id}/audit` | `system:user:audit` | 注册审核 |
| POST | `/api/system/users/{id}/reset-password` | `system:user:resetPwd` | 管理员重置密码 |
| POST | `/api/system/users/{id}/grant-roles/preview` | `system:user:edit` | 角色授予前的权限增量预览 |
| POST | `/api/system/users/{id}/grant-roles` | `system:user:edit` | 角色授予 |
| PUT | `/api/system/users/{id}/permissions` | `system:user:edit` | 用户权限微调 |
| GET | `/api/system/users/{id}/roles` | `system:user:list` | 用户角色 |
| GET | `/api/system/roles` | `system:role:list` | 角色列表 |
| POST | `/api/system/roles` | `system:role:add` | 新增角色 |
| PUT | `/api/system/roles/{id}` | `system:role:edit` | 编辑角色 |
| DELETE | `/api/system/roles/{id}` | `system:role:delete` | 删除角色 |
| PUT | `/api/system/roles/{id}/permissions` | `system:role:grant` | 角色权限模板 |
| GET | `/api/system/permissions` | `system:permission:list` | 权限树 |
| POST | `/api/system/permissions` | `system:permission:add` | 新增权限 |
| PUT | `/api/system/permissions/{id}` | `system:permission:edit` | 编辑权限 |
| DELETE | `/api/system/permissions/{id}` | `system:permission:delete` | 删除权限 |
| GET | `/api/system/depts` | `system:dept:list` | 部门树 |
| POST | `/api/system/depts` | `system:dept:add` | 新增部门 |
| PUT | `/api/system/depts/{id}` | `system:dept:edit` | 编辑部门 |
| DELETE | `/api/system/depts/{id}` | `system:dept:delete` | 删除部门 |
| GET | `/api/system/logs` | `system:log:list` | 操作日志分页 |

**登录示例（Git Bash）：**

```bash
curl -s -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**说明：**

- 登录后把 `data.accessToken` 放到 `Authorization: Bearer <token>` 访问其他接口；
- 401 表示未登录/令牌失效/已吊销；403 表示已登录但没有权限；
- 数据权限：`admin` 全部，`sales_li` 为“本人”，因此 `sales_li` 查询用户列表只看到自己；
- 阶段 3 已实现前端登录页、动态菜单/路由和系统管理页面；阶段 4 已实现基础数据模块。

---

## 17. 阶段 4 基础数据 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/masterdata/categories` | `masterdata:category:list` | 物料分类树 |
| POST/PUT/DELETE | `/api/masterdata/categories`、`/{id}` | `masterdata:category:add/edit/delete` | 分类 CRUD |
| GET | `/api/masterdata/coding-rules` | `masterdata:codingRule:list` | 编码规则列表 |
| GET | `/api/masterdata/coding-rules/generate?targetType=items` | `masterdata:codingRule:list` | 按规则生成编码 |
| POST/PUT/DELETE | `/api/masterdata/coding-rules`、`/{id}` | `masterdata:codingRule:add/edit/delete` | 编码规则 CRUD |
| GET | `/api/masterdata/items` | `masterdata:item:list` | 物料分页（keyword/categoryId/itemType/status） |
| POST/PUT/DELETE | `/api/masterdata/items`、`/{id}` | `masterdata:item:add/edit/delete` | 物料 CRUD |
| GET | `/api/masterdata/items/import/template` | `masterdata:item:import` | 下载物料导入模板 |
| POST | `/api/masterdata/items/import` | `masterdata:item:import` | 上传 Excel 批量导入 |
| GET | `/api/masterdata/boms` | `masterdata:bom:list` | BOM 主表分页 |
| GET | `/api/masterdata/boms/{id}` | `masterdata:bom:list` | BOM 详情（含明细） |
| POST/PUT/DELETE | `/api/masterdata/boms`、`/{id}` | `masterdata:bom:add/edit/delete` | BOM CRUD（主表+明细） |
| GET | `/api/masterdata/processes` | `masterdata:process:list` | 工序分页 |
| POST/PUT/DELETE | `/api/masterdata/processes`、`/{id}` | `masterdata:process:add/edit/delete` | 工序 CRUD |
| GET | `/api/masterdata/process-routes` | `masterdata:route:list` | 工艺路线分页 |
| POST/PUT/DELETE | `/api/masterdata/process-routes`、`/{id}` | `masterdata:route:add/edit/delete` | 工艺路线 CRUD |
| GET | `/api/masterdata/work-centers` | `masterdata:workCenter:list` | 工作中心分页 |
| POST/PUT/DELETE | `/api/masterdata/work-centers`、`/{id}` | `masterdata:workCenter:add/edit/delete` | 工作中心 CRUD |
| GET | `/api/masterdata/suppliers` | `masterdata:supplier:list` | 供应商分页 |
| POST/PUT/DELETE | `/api/masterdata/suppliers`、`/{id}` | `masterdata:supplier:add/edit/delete` | 供应商 CRUD |
| GET | `/api/masterdata/warehouses` | `masterdata:warehouse:list` | 仓库分页 |
| POST/PUT/DELETE | `/api/masterdata/warehouses`、`/{id}` | `masterdata:warehouse:add/edit/delete` | 仓库 CRUD |
| GET | `/api/masterdata/warehouse-locations` | `masterdata:location:list` | 库位分页（warehouseId） |
| POST/PUT/DELETE | `/api/masterdata/warehouse-locations`、`/{id}` | `masterdata:location:add/edit/delete` | 库位 CRUD |

**Excel 导入格式（物料）：**

| 列 | 必填 | 说明 |
|----|------|------|
| 物料编码 | 是 | 唯一；重复时更新该物料 |
| 物料名称 | 是 | |
| 分类编码 | 否 | 必须已存在，如 `CAT-STEEL` |
| 物料类型 | 否 | 原材料/半成品/成品/包装材料/其他，或 1-5 |
| 规格型号 | 否 | |
| 单位 | 是 | |
| 参考采购价 | 否 | 数字 |
| 参考销售价 | 否 | 数字 |
| 安全库存 | 否 | 数字 |
| 状态 | 否 | 启用/停用，或 1/0 |

---

## 18. 阶段 5 员工与排班 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/hr/positions` | `hr:position:list` | 职位分页 |
| POST/PUT/DELETE | `/api/hr/positions`、`/{id}` | `hr:position:add/edit/delete` | 职位 CRUD |
| GET | `/api/hr/employees` | `hr:employee:list` | 员工分页（keyword/deptId/positionId/status） |
| POST/PUT/DELETE | `/api/hr/employees`、`/{id}` | `hr:employee:add/edit/delete` | 员工 CRUD |
| GET | `/api/hr/shifts` | `hr:shift:list` | 班次分页 |
| POST/PUT/DELETE | `/api/hr/shifts`、`/{id}` | `hr:shift:add/edit/delete` | 班次 CRUD |
| GET | `/api/hr/teams` | `hr:team:list` | 班组分页 |
| POST/PUT/DELETE | `/api/hr/teams`、`/{id}` | `hr:team:add/edit/delete` | 班组 CRUD |
| GET | `/api/hr/teams/{id}/members` | `hr:team:list` | 班组成员 |
| POST | `/api/hr/teams/{id}/members` | `hr:team:edit` | 添加成员 |
| DELETE | `/api/hr/teams/{id}/members/{employeeId}` | `hr:team:edit` | 移除成员 |
| GET | `/api/hr/schedules/plans` | `hr:schedule:list` | 排班计划分页 |
| GET | `/api/hr/schedules/plans/{id}` | `hr:schedule:list` | 计划详情（含明细） |
| POST/PUT/DELETE | `/api/hr/schedules/plans`、`/{id}` | `hr:schedule:add/edit/delete` | 计划 CRUD（含明细调整） |
| POST | `/api/hr/schedules/generate` | `hr:schedule:generate` | 智能排班建议 |
| POST | `/api/hr/schedules/apply` | `hr:schedule:generate` | 应用建议生成计划 |
| GET | `/api/hr/attendance` | `hr:attendance:list` | 考勤分页 |
| POST/PUT/DELETE | `/api/hr/attendance`、`/{id}` | `hr:attendance:add/edit/delete` | 考勤 CRUD |
| GET | `/api/hr/salaries` | `hr:salary:list` | 工资分页 |
| POST/PUT/DELETE | `/api/hr/salaries`、`/{id}` | `hr:salary:add/edit/delete` | 工资 CRUD |

---

## 19. 模块细节优化与改进（全部阶段完成后处理）

> 约定（2026-12-13）：先完成九个模块的基础功能，筛选等细节优化推迟到全部阶段完成后，再与用户逐项确认后处理。

### 19.1 全局

- [x] **列表筛选失效（P0）**：已修复系统管理、基础数据、员工与排班的列表接口（改为 `request.get(url, { params })`），并补齐 HR 状态筛选选项；采购/库存/生产/财务/销售模块此前已正确。
- [x] 分页大小记忆（通用 CRUD 页面，localStorage）；首页待办跳转已支持查询条件回填。
- [x] 通用 CRUD 页面查询条件回填 URL（关键词/状态/扩展筛选），刷新和直达链接可恢复；修复路由守卫丢失 query 的问题。
- [ ] 全局加载态、空数据提示、错误提示统一。

### 19.2 系统管理

- [x] 用户/角色/日志页面的筛选与日期范围（角色页新增关键词/状态筛选）。
- [x] 操作日志详情弹窗、CSV 导出。
- [x] 权限排序维护（el-tree 拖拽调整层级与顺序，自动保存）、列表批量启停。
- [x] 角色授权变更历史（按角色查询操作日志）。

### 19.3 基础数据

- [x] 物料/BOM/分类的筛选（分类为树形）。
- [x] 物料批量启用/停用/删除；BOM 批量删除。
- [x] 复制 BOM（带出原明细，自动生成 -COPY 编码）。
- [x] BOM 版本对比（选择两个版本按子件对比用量/损耗率并标记差异）。
- [x] Excel 导入错误明细下载、模板字段说明。

### 19.4 员工与排班

- [x] 排班计划按日期、部门、状态、关键词筛选。
- [ ] 智能排班算法增强：请假/调休、班次容量、多工序并行、技能匹配。
- [x] 工资按月批量生成（自动汇总考勤工时、加班费，跳过已有记录）。

### 19.5 采购

- [x] 采购申请/订单/验收列表筛选（依赖 19.1，已修复）。
- [x] 采购申请按部门/申请人过滤，订单按供应商/日期过滤。
- [x] 采购订单变更前后差异高亮展示（旧值删除线红色、新值绿色）。
- [x] 历史价格趋势图（ECharts）。
- [x] 多供应商比价（按物料取各供应商最新价，标记最低价）。
- [x] 到货验收完成时可生成采购入库草稿（第二轮体验优化）。

### 19.6 库存 / 生产 / 财务 / 销售

- [x] 库存流水 CSV 导出。
- [x] 生产统计增强：良品率、设备产出 TOP5、员工工时 TOP5（第二轮体验优化）。
- [x] 财务月度收支、类别收支 CSV 导出。
- [x] 应收账龄分析（未到期/逾期 1-30/31-60/61-90/90 天以上，柱状图 + 明细）。
- [x] 销售订单发货登记（支持分批发货、已发数量、自动更新部分发货/已完成）与近 6 个月利润趋势图。
- [x] 智能排班增强：排除考勤请假/缺勤日期、工作范围技能匹配优先、多班次并行安排。
- [ ] 班次容量上限、技能字典表。


---

## 20. 阶段 6 采购管理 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/purchase/requisitions` | `purchase:requisition:list` | 采购申请分页（keyword/status/deptId/applicantId/日期） |
| GET | `/api/purchase/requisitions/{id}` | `purchase:requisition:list` | 申请详情（含明细） |
| POST/PUT/DELETE | `/api/purchase/requisitions`、`/{id}` | `add/edit/delete` | 申请 CRUD |
| POST | `/api/purchase/requisitions/{id}/submit` | `purchase:requisition:submit` | 提交审批 |
| POST | `/api/purchase/requisitions/{id}/audit` | `purchase:requisition:audit` | 审批（approved + remark） |
| GET | `/api/purchase/orders` | `purchase:order:list` | 采购订单分页（keyword/status/supplierId/日期） |
| GET | `/api/purchase/orders/{id}` | `purchase:order:list` | 订单详情（含明细与变更记录） |
| POST/PUT/DELETE | `/api/purchase/orders`、`/{id}` | `add/edit/delete` | 订单 CRUD（仅待确认可改/删） |
| POST | `/api/purchase/orders/{id}/confirm` | `purchase:order:confirm` | 确认订单并写入历史价格 |
| POST | `/api/purchase/orders/{id}/cancel` | `purchase:order:confirm` | 取消订单 |
| GET | `/api/purchase/order-changes` | `purchase:order:list` | 变更单分页 |
| POST | `/api/purchase/order-changes` | `purchase:order:change` | 发起变更（changeType/beforeData/afterData） |
| POST | `/api/purchase/order-changes/{id}/audit` | `purchase:order:change` | 审批变更并应用 |
| GET | `/api/purchase/receipts` | `purchase:receipt:list` | 到货验收分页（keyword/status/warehouseId） |
| GET | `/api/purchase/receipts/{id}` | `purchase:receipt:list` | 验收详情（含明细） |
| POST/PUT/DELETE | `/api/purchase/receipts`、`/{id}` | `add/edit/delete` | 验收单 CRUD |
| POST | `/api/purchase/receipts/{id}/complete` | `purchase:receipt:complete` | 完成验收并累计已收数量 |
| POST | `/api/purchase/receipts/{id}/cancel` | `purchase:receipt:complete` | 取消验收 |
| GET | `/api/purchase/supplier-prices` | `purchase:price:list` | 历史价格分页（supplierId/itemId/status） |
| GET | `/api/purchase/supplier-prices/history` | `purchase:price:list` | 指定供应商+物料的历史价格 |
| POST/PUT/DELETE | `/api/purchase/supplier-prices`、`/{id}` | `add/edit/delete` | 手工维护历史价格 |

**变更数据格式（beforeData / afterData 为 JSON 字符串）：**

| changeType | 含义 | afterData 示例 |
|------------|------|----------------|
| 1 | 数量变更 | `{"itemId":1,"quantity":120}` |
| 2 | 单价变更 | `{"itemId":1,"unitPrice":10.8}` |
| 3 | 交期变更 | `{"expectedDate":"2026-12-20"}` |
| 4 | 供应商变更 | `{"supplierId":2}` |
| 5 | 其他变更 | `{"note":"说明"}` |


---

## 21. 阶段 7 库存管理 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/inventory/stock` | `inventory:stock:list` | 库存分页（keyword/itemId/warehouseId/alertOnly） |
| GET | `/api/inventory/stock/list` | `inventory:stock:list` | 指定仓库/物料的库存行（出库选择用） |
| GET | `/api/inventory/movements` | `inventory:movement:list` | 库存流水分页（movementType/warehouseId/日期） |
| GET | `/api/inventory/inbounds` | `inventory:inbound:list` | 入库单分页（keyword/type/status/warehouseId） |
| GET | `/api/inventory/inbounds/{id}` | `inventory:inbound:list` | 入库单详情（含明细） |
| POST/PUT/DELETE | `/api/inventory/inbounds`、`/{id}` | `add/edit/delete` | 入库单 CRUD（仅草稿可改） |
| POST | `/api/inventory/inbounds/{id}/complete` | `inventory:inbound:complete` | 完成入库（增加库存 + 流水） |
| POST | `/api/inventory/inbounds/{id}/cancel` | `inventory:inbound:complete` | 取消入库 |
| POST | `/api/inventory/inbounds/from-receipt/{receiptId}` | `inventory:inbound:add` | 由采购到货验收单生成入库草稿 |
| GET | `/api/inventory/outbounds` | `inventory:outbound:list` | 出库单分页 |
| GET | `/api/inventory/outbounds/{id}` | `inventory:outbound:list` | 出库单详情（含明细） |
| POST/PUT/DELETE | `/api/inventory/outbounds`、`/{id}` | `add/edit/delete` | 出库单 CRUD（仅草稿可改） |
| POST | `/api/inventory/outbounds/{id}/complete` | `inventory:outbound:complete` | 完成出库（校验并扣减库存 + 流水） |
| POST | `/api/inventory/outbounds/{id}/cancel` | `inventory:outbound:complete` | 取消出库 |
| GET | `/api/inventory/counts` | `inventory:count:list` | 盘点单分页 |
| GET | `/api/inventory/counts/{id}` | `inventory:count:list` | 盘点单详情（含明细与差异） |
| POST/PUT/DELETE | `/api/inventory/counts`、`/{id}` | `add/edit/delete` | 盘点单 CRUD（新建自动带出库存明细） |
| POST | `/api/inventory/counts/{id}/start` | `inventory:count:edit` | 开始盘点 |
| POST | `/api/inventory/counts/{id}/complete` | `inventory:count:complete` | 完成盘点（按差异调整库存 + 盘盈/盘亏流水） |
| POST | `/api/inventory/counts/{id}/cancel` | `inventory:count:complete` | 取消盘点 |


---

## 22. 阶段 8 生产管理 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/production/work-orders` | `production:workOrder:list` | 工单分页（keyword/productId/status/priority/日期） |
| GET | `/api/production/work-orders/{id}` | `production:workOrder:list` | 工单详情（含 BOM 展开物料需求与进度） |
| POST/PUT/DELETE | `/api/production/work-orders`、`/{id}` | `add/edit/delete` | 工单 CRUD（仅待下达可改） |
| POST | `/api/production/work-orders/{id}/release` | `production:workOrder:release` | 下达工单 |
| POST | `/api/production/work-orders/{id}/start` | `production:workOrder:release` | 开始生产 |
| POST | `/api/production/work-orders/{id}/cancel` | `production:workOrder:release` | 取消工单 |
| POST | `/api/production/work-orders/{id}/issue?warehouseId=` | `production:workOrder:issue` | 按未领数量生成生产领料出库草稿 |
| GET | `/api/production/reports` | `production:report:list` | 报工分页（keyword/workOrderId/employeeId/日期） |
| GET | `/api/production/reports/{id}` | `production:report:list` | 报工详情 |
| POST/PUT/DELETE | `/api/production/reports`、`/{id}` | `add/edit/delete` | 报工 CRUD（自动算人工成本） |
| GET | `/api/production/completions` | `production:completion:list` | 完工入库分页 |
| GET | `/api/production/completions/{id}` | `production:completion:list` | 完工入库详情 |
| POST | `/api/production/completions` | `production:completion:add` | 完工入库（自动生成并完成生产入库） |
| GET | `/api/production/equipment` | `production:equipment:list` | 设备分页（keyword/workCenterId/status） |
| POST/PUT/DELETE | `/api/production/equipment`、`/{id}` | `add/edit/delete` | 设备 CRUD |
| GET | `/api/production/statistics/overview` | `production:statistics:list` | 工单总览 |
| GET | `/api/production/statistics/progress` | `production:statistics:list` | 工单进度（v_work_order_progress） |
| GET | `/api/production/statistics/daily` | `production:statistics:list` | 每日产量与人工成本（v_production_daily） |


---

## 23. 阶段 9 成本与财务 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/finance/receivables` | `finance:receivable:list` | 应收分页（keyword/status/customerId/日期） |
| GET | `/api/finance/receivables/{id}` | `finance:receivable:list` | 应收详情 |
| POST/PUT/DELETE | `/api/finance/receivables`、`/{id}` | `add/edit/delete` | 应收 CRUD（已有收款禁止改/删） |
| GET | `/api/finance/payables` | `finance:payable:list` | 应付分页 |
| GET | `/api/finance/payables/{id}` | `finance:payable:list` | 应付详情 |
| POST/PUT/DELETE | `/api/finance/payables`、`/{id}` | `add/edit/delete` | 应付 CRUD |
| POST | `/api/finance/payables/from-purchase-order/{id}` | `finance:payable:add` | 采购订单生成应付 |
| GET | `/api/finance/payments` | `finance:payment:list` | 收付款分页（keyword/type/日期） |
| POST | `/api/finance/payments` | `finance:payment:add` | 登记收款/付款并核销、生成收支 |
| DELETE | `/api/finance/payments/{id}` | `finance:payment:delete` | 删除并回滚金额与关联收支 |
| GET | `/api/finance/work-order-costs` | `finance:workOrderCost:list` | 工单成本分页 |
| POST | `/api/finance/work-order-costs/generate/{workOrderId}` | `finance:workOrderCost:generate` | 核算单个工单成本 |
| POST | `/api/finance/work-order-costs/generate-all` | `finance:workOrderCost:generate` | 批量核算工单成本 |
| GET | `/api/finance/sales-order-costs` | `finance:salesOrderCost:list` | 订单成本分页 |
| POST/PUT/DELETE | `/api/finance/sales-order-costs`、`/{id}` | `add/edit/delete` | 订单成本 CRUD |
| GET | `/api/finance/inventory-costs` | `finance:inventoryCost:list` | 库存价值分页 |
| POST | `/api/finance/inventory-costs/generate` | `finance:inventoryCost:generate` | 重新核算库存价值 |
| GET | `/api/finance/transactions` | `finance:transaction:list` | 经营收支分页 |
| POST/PUT/DELETE | `/api/finance/transactions`、`/{id}` | `add/edit/delete` | 手工收支 CRUD |
| GET | `/api/finance/reports/overview` | `finance:report:list` | 应收应付余额与期间收支 |
| GET | `/api/finance/reports/monthly` | `finance:report:list` | 月度收支汇总 |
| GET | `/api/finance/reports/categories` | `finance:report:list` | 类别收支汇总 |
| GET | `/api/finance/refs/sales-orders` | `finance:receivable:list` | 销售订单参照 |
| GET | `/api/finance/refs/customers` | `finance:receivable:list` | 客户参照 |


---

## 24. 阶段 10 销售模块 API（已实现）

| 方法 | 路径 | 权限码 | 说明 |
|------|------|--------|------|
| GET | `/api/sales/customers` | `sales:customer:list` | 客户分页（keyword/status） |
| POST/PUT/DELETE | `/api/sales/customers`、`/{id}` | `sales:customer:add/edit/delete` | 客户 CRUD（软删除） |
| GET | `/api/sales/orders` | `sales:order:list` | 销售订单分页（keyword/status/customerId/日期） |
| GET | `/api/sales/orders/{id}` | `sales:order:list` | 订单详情（含明细） |
| POST/PUT/DELETE | `/api/sales/orders`、`/{id}` | `sales:order:add/edit/delete` | 订单 CRUD（仅待确认可改） |
| POST | `/api/sales/orders/{id}/confirm` | `sales:order:confirm` | 确认销售订单 |
| POST | `/api/sales/orders/{id}/cancel` | `sales:order:confirm` | 取消销售订单 |

> 销售订单生成应收使用财务接口 `POST /api/finance/receivables`（`finance:receivable:add`）。


### 19.7 第二轮使用体验优化（2026-12-14，已完成）

- [x] 销售订单预估收益：后端单层 BOM + 标准工时人工计算，创建/编辑实时显示，详情汇总，毛利分档提示与保存前确认。
- [x] 采购申请转采购订单：审批时可选供应商直接生成订单草稿；已审批申请可事后补转。
- [x] 采购/销售订单确认时可选生成应付/应收；已存在则复用，避免重复。
- [x] 到货验收完成时可同时生成采购入库草稿（默认生成，仍需到库存管理完成入库），已生成则隐藏入口。
- [x] 首页待办中心与经营看板：待办按权限与数据权限过滤，点击跳转并带状态筛选；KPI、近 6 月收支、库存预警 TOP5、工单进度 TOP5。
- [x] 财务报表盈亏叠加图：收入/支出同基线重叠，超出段绿色盈利/红色亏损，柱顶净额；范围近 6 月/本年。
- [x] 生产统计增强：良品率趋势、设备产出 TOP5、员工工时 TOP5。


### 19.8 第三轮使用体验优化（2026-12-19，已完成）

- [x] 全局弹窗规范：明细类弹窗响应式加宽（`min(1100~1200px, 94vw)`），内容区最大高度可滚动；弹窗内数字输入步进按钮靠右并调整列宽；操作列固定右侧；备注列与删除按钮可见。
- [x] 采购订单“入库”按钮：已确认/部分到货订单可按明细剩余未入库数量分批入库，一键完成到货验收并生成采购入库草稿（仍需到入库管理完成入库）；采购订单列表/详情显示累计已入库金额与应付状态。
- [x] 按已入库金额生成应付：`POST /api/finance/payables/from-purchase-inbound/{purchaseOrderId}`，一单一张应付，按已完成采购入库明细金额合计生成，未付款时再次入库可补差更新；确认时已提前生成全额应付的不再重复；已开始付款的差额提示手动新增。
- [x] 出库部分出库与库存对比：迁移脚本 `31_outbound_partial.sql`（`outbound_order_items.shipped_quantity`、`outbound_orders.status` 新增 `4=部分出库`）；完成出库弹窗逐行显示单据/已出/剩余/当前可用库存与本次实出数量（默认 `min(剩余, 可用)`，可改小，超可用库存校验拒绝）；全部出完为已完成，否则为部分出库，剩余留单可多次完成；部分出库不可编辑，可取消剩余，已出记录与流水保留。
- [x] 出库缺料预测：出库管理“缺料预测”按“仓库 + 物料”汇总未完成出库单剩余待出数量对比可用库存，展示在途采购参考（不抵扣），缺口可调整；勾选后跳转采购申请页并预填新增弹窗，保存后才创建草稿。
- [x] 销售订单缺货填充：新增/编辑生产工单弹窗“按销售订单填充”，列出已确认/部分发货订单中建议生产数量 > 0 的行（`订单未发 − 可用成品库存 − 在制未完工`），点选回填产品与建议生产数量。
- [x] 仓库文档整理：`.gitignore` 忽略过程性文档（`NOTES.md`、`HANDOFF.md`、`PLAN.md`、`NEXT_TIPS.md`、`design-system/`、`erpVue/README.md`），保留 README/Iteration/数据库设计/表说明/ER 图跟踪。
