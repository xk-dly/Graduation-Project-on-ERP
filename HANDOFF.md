# HANDOFF — ERP 毕业设计项目续接说明

> **下一轮对话先读本文件。** 这里汇总了跨上下文必须保留的信息：需求决策、当前进度、运行方式、数据库/代码状态、已知问题和下一步。
> 最后更新：2026-12-13 · 分支：`claude/db-schema-requirements-4d09f7` · 最新提交：`1f9a044`

---

## 1. 当前状态（最重要）

- 阶段 1（`erp_v2` 数据库）已完成。
- 阶段 2（系统管理后端）已完成。
- 阶段 3（系统管理前端）已完成。
- 阶段 4（基础数据：分类、物料、BOM、工序、工艺路线、工作中心、供应商、仓库、库位、编码规则、Excel 导入）已完成。
- 阶段 5（员工与排班：职位、员工、班次、班组/成员、排班计划/明细、智能排班、考勤、工资）已完成并验收。
- 阶段 6（采购管理：采购申请/审批、采购订单/变更、到货验收、历史价格）已完成并验收。
- 阶段 7（库存管理：库存查询/预警、入库、出库、盘点、库存流水、采购验收生成入库单）已完成并验收。
- 阶段 8（生产管理：工单/BOM 展开领料、报工、完工入库、设备、生产统计）已完成并验收。
- 阶段 9（成本与财务：应收/应付/收付款、工单成本、订单成本、库存价值、经营收支、财务报表）已完成并验收。
- 阶段 10（销售附加模块：客户/销售订单/明细 + 生成应收）已完成并验收。
- 第二轮使用体验优化（2026-12-14，分支 `feature/ux-experience`）已完成并合并 main（`a4a0e77`）。
- 第 19 节剩余细节优化（2026-12-14，同分支继续）：日志详情/导出、角色筛选、变更差异、价格趋势、排班日期筛选、工资按月生成、导入错误下载、BOM 复制、库存/财务导出；全量 47 页回归 0 错误，**待合并**。
- 用户约定：筛选功能暂不处理，全部阶段完成后再统一优化（见 README 第 19 节）。
- 后续：合并本轮细节优化到 main；README 第 19 节剩余项（BOM 版本对比、批量操作、账龄分析、销售发货、权限树拖拽、智能排班增强）按需继续。

---

## 2. 已确认的需求决策（Q1-Q25 摘要）

| 决策 | 内容 |
|------|------|
| Q1 | 先做“数据库 + 系统管理”，其余模块按阶段推进 |
| Q2 | 新建 `erp_v2` 并行，旧 `erp` 库保持不动 |
| Q3 | 允许删除无用表/重构字段，并同步前后端 |
| Q4 | 本机实际建库、启动后端/前端、逐模块联调 |
| Q5 | 最终只做根目录 `README.md`，每模块介绍，未完成留空 |
| Q6 | 先出完整方案文档并确认，再分阶段实施、每阶段停下验收 |
| Q7 | 系统管理阶段做任务书模块 1+2+3 |
| Q8 | 一次性设计九大模块完整目标模型（65 张表） |
| Q9 | 自研 JWT + 拦截器 + AOP 日志，不用 Spring Security |
| Q10 | `erp_v2` 重新生成演示数据；旧 `erp` 不动 |
| Q11 | BIGINT 主键 + 审计字段 + 主数据软删除 + `sys_*` 系统表；另加 `record_id` |
| Q12 | 严格 MVC：Controller → IService → ServiceImpl → Mapper；自动化优先 Service 层 |
| Q13 | **A**：内部外键用 `id`，对外 API/前端用 `record_id` |
| Q14 | **B**：五级数据权限（全部/本部门/本部门及以下/本人/自定义） |
| Q15 | **A**：后端菜单树 + 前端动态路由 + `v-permission` + 接口注解 |
| Q16 | **A**：销售模块保留为附加模块，暂不优先开发 |
| Q17 | **A**：单据简单审批（status + audited_by/audited_at/audit_remark） |
| Q18 | JWT 双 token 无感认证（access 30min + refresh 7d + 轮换 + `sys_user_token`，无 Redis） |
| Q19 | 65 张表（保留 `bom_item`、`work_centers`、`purchase_order_changes`、`production_equipment`、销售 3 张） |
| Q20 | 阶段一验收清单全部真实可用 |
| Q21 | 新建 Mermaid ER 图 `erp/docs/ER_DIAGRAM.md`，不更新旧图 |
| Q22 | 尽量用 MyBatis-Plus 减少代码；严格 MVC；必须使用 VO/DTO |
| Q23 | 不做截图；README 用文字写操作路径 |
| Q24 | 非必要不产出图片 |
| Q25 | `application.yaml` 允许明文，但从 git 取消追踪；本地指向 `erp_v2`，不新建 profile |

---

## 3. 运行环境与当前进程

| 项目 | 说明 |
|------|------|
| 后端 | `http://localhost:8084`，当前后台任务 id `bu1n8p1v4`（运行 HR 版本 jar） |
| 前端 | `http://localhost:5174`，后台任务 id `bj597d2f1`（worktree 的 Vite） |
| 用户自己的前端 | `http://localhost:5173`，来自主目录旧前端，**未动** |
| 数据库 | 本机 MySQL 8.0.42，库 `erp_v2`；账号 `root/****`（口令见本地 `application.yaml`，不要写进仓库） |
| JDK | 编译/启动必须 JDK 17：`export JAVA_HOME="/c/Program Files/Java/jdk-17.0.2"`（本机默认 `JAVA_HOME` 是 JDK 8） |

### 启动命令

```bash
export JAVA_HOME="/c/Program Files/Java/jdk-17.0.2"
export PATH="$JAVA_HOME/bin:$PATH"
cd erp
./mvnw -q clean package -Dmaven.test.skip=true
java -jar target/erp-0.0.1-SNAPSHOT.jar
```

```bash
cd erpVue
npm run dev -- --port 5174 --strictPort
```

> 前端 `node_modules` 位于 worktree 的 `erpVue/node_modules`，已安装。

---

## 4. 数据库状态

- 库：`erp_v2`，**65 张表 + 4 个视图**。
- 建库脚本：`erp/src/main/resources/sql/erp_v2/`
  - `00_database.sql` ~ `11_constraints.sql`
  - `20_seed_system.sql`、`21_seed_demo.sql`
  - `22_seed_masterdata_permissions.sql`、`23_active_code_unique.sql`
  - `24_seed_hr_permissions.sql`、`25_active_code_hr.sql`、`26_seed_purchase_permissions.sql`、`27_seed_inventory_permissions.sql`、`28_seed_production_permissions.sql`、`29_seed_finance_permissions.sql`、`30_seed_sales_permissions.sql`
  - `23b_active_code_unique_remaining.sql` 只用于修复“执行 23 时在 BOM 外键处中断”的已有库，新库不需要。
  - `99_drop_all.sql`
- 种子数据：9 部门、7 用户、5 角色、**123 权限**、10 员工、10 职位、10 物料、4 BOM、5 工序、10 工艺路线、3 工作中心、3 供应商、3 仓库、5 库位、4 编码规则、3 班次、3 班组、5 班组成员、1 排班计划/3 明细、3 考勤、3 工资。
- 主数据软删除编码复用：`active_*` 生成列 + 唯一索引（`23`、`25`）。
- 旧 `erp` 库未写入、未删除。

### 关键表/模块

- 系统：11 张（user/role/permission/dept/token/log 等）。
- 基础数据：11 张（分类/编码规则/物料/BOM/工序/路线/工作中心/供应商/仓库/库位）。
- HR：9 张（职位/员工/班次/班组/成员/排班计划/明细/考勤/工资）。
- 全部模块（系统、基础数据、HR、采购 6、库存 7、生产 8、财务 9、销售 10）均已实现，等待最终验收。

---

## 5. 后端代码状态

技术栈：Spring Boot **4.0.5**、Java 17、MyBatis-Plus 3.5.16、MySQL 8、Lombok、POI 4.1.2、spring-security-crypto、aspectjweaver、mybatis-plus-jsqlparser。

### 包结构

- `com.sistaaa.erp.common`：Result 辅助、分页、record_id、token hash、MyBatis 填充/分页、WebMvc、BCrypt。
- `com.sistaaa.erp.security`：JWT、LoginUser/Context、AuthInterceptor、@RequiresPermission、@OperationLog + AOP、DataScopeHelper。
- `com.sistaaa.erp.system`：系统管理（用户/角色/权限/部门/授权/日志）。
- `com.sistaaa.erp.masterdata`：基础数据（10 个 Controller）。
- `com.sistaaa.erp.hr`：员工与排班（7 个 Controller）。
- `com.sistaaa.erp.purchase`：采购管理（4 个 Controller，申请/订单/变更/验收/历史价格）。
- `com.sistaaa.erp.inventory`：库存管理（5 个 Controller，库存/流水/入库/出库/盘点）。
- `com.sistaaa.erp.production`：生产管理（5 个 Controller，工单/报工/完工/设备/统计）。
- `com.sistaaa.erp.finance`：成本与财务（9 个 Controller，应收/应付/收付款/成本/库存价值/收支/报表）。
- `com.sistaaa.erp.sales`：销售附加模块（2 个 Controller，客户/销售订单）。
- 旧的 `com.sistaaa.erp.controller/service/mapper/entity` 仍保留但属于旧版，未适配 `erp_v2`，不要使用。

### 已实现能力

- 登录/退出/refresh/me/menus/改密；JWT 双 token。
- 用户/角色/权限/部门/授权/数据权限/操作日志。
- 基础数据 CRUD、BOM 主表+明细、Excel 模板/导入。
- HR CRUD、班组/成员、排班计划/明细、智能排班建议/应用/冲突校验、考勤、工资自动实发计算。

### 重要坑/约定

- 新 Controller/Service/Mapper 如与旧类同名，必须显式命名或改名；已处理 `BomController`、`BomServiceImpl`、`MasterBomMapper`、`HrSalaryMapper`、`hrSalaryController` 等。
- Excel 导入错误消息必须清洗换行并 JSON 转义，否则 `import_batches.error_detail` JSON 列会失败。
- `application.yaml` 已 gitignore；本地指向 `erp_v2`，含 JWT 配置与 multipart 10MB。
- 所有新表沿用 `record_id` + `BaseEntity` 审计/软删除约定；无软删除的表（bom_item/排班明细/考勤/工资）使用普通 Entity。

---

## 6. 前端代码状态

- Vue3 + Vite + Element Plus + Pinia + Vue Router + axios。
- 登录页、注册页、动态菜单/路由、`v-permission`、401 自动 refresh、403/404、ComingSoon。
- 系统管理页面：用户/角色/权限/部门/日志。
- 基础数据页面：分类/物料/BOM/工序/路线/工作中心/供应商/仓库/库位/编码规则/导入。
- HR 页面：员工/职位/班次/班组/排班/考勤/工资。
- 通用 CRUD 组件：`src/components/masterdata/SimpleCrudPage.vue`（支持 input/number/select/treeSelect/switch/textarea/date/time/datetime）。
- API：`src/api/auth.ts`、`system.ts`、`masterdata.ts`、`hr.ts`。
- 动态路由映射：`src/router/dynamic.js`。
- 未实现模块（采购/库存/生产/财务）显示 ComingSoon。

---

## 7. Git

- 分支：`claude/db-schema-requirements-4d09f7`
- 远程：`git@github.com:xk-dly/Graduation-Project-on-ERP.git`（SSH 已配置）
- 关键提交：
  - `db0bf0d` 数据库设计/决策笔记
  - `6506554` 表清单必要性
  - `d2e5f21` 表清单确认
  - `5bc05d8` v1.0 方案
  - `f9d02de` 方案补充约定
  - `b1c88bf` application.yaml 取消追踪 + erp_v2
  - `26f4d10` 系统管理后端
  - `8a468c4` 系统管理前端
  - `ee48c11` 基础数据
  - `1f9a044` 员工与排班
  - `362b76a` 阶段 6 采购管理
  - `1ec3d02` 阶段 7 库存管理
  - `d97a28e` 阶段 8 生产管理
  - `f6b26d4` 阶段 9 成本与财务
  - `62fac90` 阶段 10 销售模块
  - `4ca8c8b` 筛选修复（已合并 main）
  - `f9e06ab` 销售预估收益
  - `e3e82cb` 采购转单/应付/自动入库
  - `569a3c7` 首页待办与看板
  - `6efca78` 财务盈亏图
  - `ce3594b` 生产统计增强

---

## 8. 阶段验收记录（摘要）

- 阶段 3：登录/动态菜单/用户角色权限部门日志页面/按钮权限/数据权限，Playwright 通过。
- 阶段 4：11 个基础数据页面、Excel 模板/导入（成功 1 失败 1）、BOM 主明细、供应商/物料 UI 增删，无控制台错误。
- 阶段 5：7 个 HR 页面、智能排班生成 8 条建议、应用计划、员工同日冲突校验、班组成员、排班详情保存，无控制台错误。

---

## 9. 收尾：最终验收与细节优化（等用户最终验收）

### 状态

- 九大模块 + 销售附加模块全部完成，README 已补全；
- 全系统接口冒烟 48 个 GET 全部 200；
- UI 全量回归 47 个页面，0 控制台错误。

### 最终验收建议路径

1. 系统管理：登录 → 用户/角色/权限/部门/日志；
2. 基础数据：分类/物料/BOM/工序/路线/工作中心/供应商/仓库/库位/编码规则/Excel 导入；
3. 员工与排班：员工/职位/班次/班组/排班/智能排班/考勤/工资；
4. 采购：申请审批 → 订单 → 确认 → 变更 → 到货验收 → 历史价格；
5. 库存：入库 → 出库 → 盘点 → 库存查询/预警 → 流水 → 采购验收生成入库单；
6. 生产：工单/BOM 展开 → 下达/开始 → 报工 → 领料 → 完工入库 → 统计；
7. 财务：应收/收款 → 应付/付款 → 工单成本核算 → 订单成本 → 库存价值 → 收支 → 报表；
8. 销售：客户 → 销售订单 → 确认 → 生成应收。

### 验收后的细节优化（README 第 19 节）

- 全局：修复 `request.get(url, params)` 筛选失效（P0）；
- 各模块筛选、分页、批量操作、报表导出；
- 智能排班算法增强、BOM 多层展开、价格趋势图等。

---

## 10. 续接检查清单

1. 读本文件 + `NOTES.md`（最新进度）+ `README.md`（模块/API）+ `PLAN.md`。
2. `git status` / `git log` 确认分支和最新提交。
3. 确认用户是否已完成最终验收；验收后再开始第 19 节细节优化。
4. 若后端/前端进程已停止，按第 3 节命令重启（JDK 17）。
5. 开始细节优化前，先更新 `NOTES.md` 记录最终验收结论。
6. 不要提交 `application.yaml`；不要把数据库口令写进仓库。
