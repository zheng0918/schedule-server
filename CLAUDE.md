# CLAUDE.md — 项目级 AI 协作入口规则

本文件是 Claude Code 在本项目中工作的**最高优先级入口规则**。
所有后端代码生成、修改、审查必须遵循本文件以及 `.claude/rules/` 下的全部规则文档。

---

## 1. 项目基本信息（由扫描得出）

| 项 | 值 |
|---|---|
| 项目类型 | Spring Boot 后端服务 |
| Spring Boot 版本 | 3.2.5 |
| Java 版本 | 17 |
| 构建工具 | Maven |
| basePackage | `com.schedule` |
| 启动类 | `com.schedule.ScheduleApplication` |
| 数据库（实际） | PostgreSQL（默认规则按 "MySQL 兼容" 编写，本项目以 PostgreSQL 为准） |
| 迁移工具 | Flyway |
| 当前 ORM | 尚未引入；存在 `spring-boot-starter-jdbc`，需按规则迁移到 MyBatis-Plus |

---

## 2. 规则优先级

后端开发**必须优先遵守** `.claude/rules/` 下的规则文档，依次为：

1. [`.claude/rules/java-backend-mybatis-plus.md`](./.claude/rules/java-backend-mybatis-plus.md) — 技术栈与目录结构强约束
2. [`.claude/rules/backend-code-generation.md`](./.claude/rules/backend-code-generation.md) — 代码生成规则
3. [`.claude/rules/backend-comments.md`](./.claude/rules/backend-comments.md) — 注释规范（类 / 方法 / 字段 / SQL / DDL / 配置）
4. [`.claude/rules/backend-logging.md`](./.claude/rules/backend-logging.md) — 日志规范（logback / traceId / 访问日志 / 分层职责 / 级别 / 脱敏）
5. [`.claude/rules/backend-validation.md`](./.claude/rules/backend-validation.md) — 生成后必须执行的校验

冲突解决顺序：**用户明确指令 > spec 文档 > 本 CLAUDE.md > `.claude/rules/` 规则文档 > 默认行为**。

---

## 3. 技术栈强约束（摘要）

**默认且必须使用：**
- Spring Boot 3.x
- **MyBatis-Plus**（作为唯一 ORM）
- Lombok
- Bean Validation（`jakarta.validation`）
- MySQL 兼容数据库（本项目实际为 PostgreSQL）

**严禁使用：**
- Spring Data JPA
- Hibernate ORM
- `JpaRepository`
- `EntityManager`
- `jakarta.persistence.*`
- `javax.persistence.*`
- JPA Criteria API

详细约束见 [`.claude/rules/java-backend-mybatis-plus.md`](./.claude/rules/java-backend-mybatis-plus.md)。

---

## 4. 工作流强制要求

### 4.1 生成代码前
- **必须先阅读 spec 文档**（如有 `docs/`、`spec/`、README 中的接口设计）
- **必须先阅读** `.claude/rules/` 下全部规则文档
- 必须确认 basePackage 与目标目录，使用 `com.schedule` 作为根包

### 4.2 修改代码后
- **必须执行 `.claude/rules/backend-validation.md` 中的全部校验命令**
- 校验包括：
  - 禁止项扫描（JPA/Hibernate 等关键字）
  - 必须项检查（`BaseMapper`、`IService`、`@MapperScan` 等）
  - **注释覆盖检查**（依据 [`.claude/rules/backend-comments.md`](./.claude/rules/backend-comments.md)：类 / public 方法 / 实体字段 / 自定义 SQL / 新增表的 PG `COMMENT ON` / yml 凭证项等都必须有注释）
  - **日志覆盖检查**（依据 [`.claude/rules/backend-logging.md`](./.claude/rules/backend-logging.md)：`logback-spring.xml` 存在、traceId、写操作/外部调用日志、禁止 `System.out`/`printStackTrace`、敏感字段不落日志）
- 校验未通过禁止结束任务

### 4.3 冲突处理
当 **用户需求、spec 文档、规则文档** 三者出现冲突时：
1. **必须先以清单形式列出冲突点**（"X 处与 Y 规则不一致"）
2. **必须等待用户确认**，禁止擅自选择一方静默执行
3. 用户确认后再开始改动

---

## 5. 本项目已知偏离 / 待办

> 以下偏离是当前仓库现状，未来代码生成应**逐步收敛至规则**，禁止扩大偏离。

- 数据库为 **PostgreSQL**，而非规则默认的 MySQL 兼容。涉及 SQL 方言（如 `ON CONFLICT`、`EXTRACT(EPOCH FROM ...)`、`BIGSERIAL`）按 PostgreSQL 处理。
- `StatsService` 与 `AiService` 跨多个实体聚合，按规则强制 `extends IService<...>` 时选用 `Schedule` 作为主聚合体（非真正的 CRUD 主体）。这是与规则模板的语义性偏差，但保持了规则字面合规。
- **遗留 TODO（造假数据 / demo 实现，需后续替换）**：
  - `service/impl/AuthServiceImpl.login`：openid 用 `"demo_" + code.hashCode()` 伪造，需替换为微信 `jscode2session`；新用户昵称 `"课表老师"` / 空头像为占位，需用 wx 用户信息回填。
  - `service/impl/AiServiceImpl.parse`：通过中文关键字（"下午"、"周三"、"春熙" 等）伪造识别结果，未调用 DeepSeek，需替换为真实模型调用。
  - `service/impl/NotifyServiceImpl.scanAndSend`：空实现，需接入微信 `subscribeMessage.send`。
  - `application.yml` 中 `wx.appid/secret`、`ai.deepseek.api-key` 仍为 `placeholder`，需注入真实凭证。

---

## 6. 禁止事项（兜底）

- 禁止在未阅读规则文档的情况下生成 Java 代码
- 禁止 Controller 直接注入 Mapper
- 禁止返回敏感字段（`password`、`token`、`secret`、`salt`、`deleted` 等）
- 禁止生成无边界的全表查询
- 禁止把 Entity 当作复杂请求体，除非用户明确要求
- **禁止新增类 / public 方法 / Entity 字段 / 自定义 SQL / 新表 / yml 配置项时不写注释**（详见 [`.claude/rules/backend-comments.md`](./.claude/rules/backend-comments.md)）
- **禁止修改已应用过的 Flyway V*.sql 文件**（即便只是加注释；需补注释时新增 `V{n+1}__schema_comments.sql`）
