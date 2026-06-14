# backend-comments — 后端注释规范

> 本文件规定 Claude Code 在本项目生成 / 修改后端代码时**必须遵守的注释要求**。
> 与本文件冲突的产物视为不合规，须补齐后再视为完成。
>
> **核心立场：** 本项目要求"全员注释"，覆盖类、字段、方法、SQL、配置。注释的目标读者是
> "三个月后回来的自己" 与 "刚接手的同事"，要让他们不读上下游也能看懂。

---

## 1. 总则

### 1.1 必须

- **所有 public / package-private 的类、接口、record、enum 必须有 Javadoc 类注释**。
- **所有 public 方法必须有 Javadoc 方法注释**（构造器视情况，纯字段赋值可省略）。
- **所有 Entity / DTO / VO / Properties / record 字段必须有字段注释**。
- **所有自定义 SQL（@Select / @Update / @Insert / XML）必须在方法上写明用途、SQL 方言、关键 join / where**。
- **所有 yml 配置项必须有行注释或同段块注释**。
- **所有新增 DDL 必须在同迁移文件中写 PG `COMMENT ON TABLE` / `COMMENT ON COLUMN`**（参见 §6）。
- **所有 pom.xml 依赖必须说明引入原因**。

### 1.2 注释语言

- **统一使用中文**；少量纯英文术语（HMAC-SHA、JWT、access_token、openid、unionid、DISTINCT ON 等）保留原文。
- 错误码 / 模板字段名等 ASCII 标识用反引号或 `{@code …}` 包裹。

### 1.3 WHY > WHAT

- 注释解释 **为什么这样写**（业务约束、历史决策、降级原因），不解释 **代码在做什么**（命名应已表达）。
- 反例：`// 自增 i` ❌；正例：`// 与上月对比时跳过 31 号，避免月份长度差影响 delta 解读` ✅。

---

## 2. Java 类 / 接口 / 枚举 / record

### 2.1 类级 Javadoc 模板

```java
/**
 * <一句话职责描述>。
 *
 * <p><背景 / 关键约束 / 与外部系统的关系>，例如：
 * - 对应表名 / 接口路径 / 配置前缀
 * - 隔离规则（按 user_id / 按租户）
 * - 关键依赖（依赖哪些 Service / Client）
 * - 降级行为（缓存失败 / 三方接口失败时的兜底）
 *
 * <p><使用者需要知道的"坑">，例如：
 * - 老用户 unionid 缺失需在首次拿到时回填
 * - Redis 不可用时进程内缓存的失效窗口
 * - 删除前必须满足的前置条件
 */
```

### 2.2 必须覆盖的类型

| 文件类型 | 类注释必须说明 |
|---|---|
| `entity/*.java` | 对应表名（含 `@TableName` 选用原因，如避关键字）、隔离主体、唯一约束、CHECK 约束 |
| `mapper/*.java` | 是否仅 BaseMapper、自定义 SQL 用途、是否使用方言 |
| `dto/*.java` | 对应接口（HTTP 方法 + 路径）、校验规则总览 |
| `vo/*.java` | 对应接口、字段语义、是否带 join 字段 |
| `service/*.java` | 业务能力、抛出的业务异常码、跨实体聚合时的"主实体" 选择理由 |
| `service/impl/*.java` | 关键决策、事务边界、降级路径、并发注意点 |
| `controller/*.java` | URL 前缀、鉴权范围（excludePath 列表）、限流 / 缓存策略（若有） |
| `config/*.java` | 用途、关键 Bean 装配理由、yml 前缀（Properties 类） |
| `common/util/*.java` | 工具用途、线程安全说明（ThreadLocal 必须强调 clear） |
| `common/client/*.java` | 三方接口职责、失败 / 重试 / 降级路径、关键 errcode 列表 |
| `common/exception/*.java` | 异常分类、HTTP 状态码约定、对前端展示规则 |
| `common/enums/*.java` | 编码规则（如 5 位数字按 HTTP 大类）、新增枚举的约定 |

### 2.3 字段注释

```java
/** 主键，BIGSERIAL 自增。 */
@TableId(value = "id", type = IdType.AUTO)
private Long id;

/** 计费模式：{@code PER_SESSION} 按次 / {@code PER_HOUR} 按小时。受 DB CHECK 约束。 */
@TableField("fee_mode")
private String feeMode;
```

**字段注释必须覆盖：**
- 业务含义（不重复字段名）
- 是否必填、默认值、长度 / 范围
- 枚举取值范围
- 与其它字段的关系（外键、级联条件）
- 敏感性提示（如"绝不能在响应体或日志输出"）

### 2.4 方法注释

```java
/**
 * <一句话方法职责>。
 *
 * <p><调用前置条件 / 副作用 / 事务边界 / 并发注意点>
 *
 * @param userId 必填的用户 ID（来自 JWT）
 * @param request 请求体，{@link XxxRequest#getName()} 必填
 * @return <返回值含义；尤其是何时返回 null / 空集合>
 * @throws BizException NOT_FOUND —— 资源不存在或不属于当前用户
 * @throws BizException NAME_DUPLICATE —— 重名（DB 唯一键兜底）
 */
```

**方法注释必须覆盖：**
- 业务用途（一句话）
- 关键参数（@param）：尤其是有约束 / 可选 / 必填的
- 返回值（@return）：复杂返回必须说明结构、空值语义
- 抛出的业务异常（@throws）：每个 BizException 错误码列出
- 副作用：是否写 DB / Redis / 三方接口、是否触发事务

---

## 3. 行内注释

### 3.1 何时写

- 隐式约束 / 业务决策（"占比按课时数不按金额，避免高单价班级失真"）
- 已知坑位 / 工作环绕（"Spring Data Redis pipeline 下 hasKey 返回 null，需用 Boolean.TRUE.equals 兜底"）
- 性能 / 安全考量（"用 LinkedHashMap 保持插入顺序便于前端展示"、"统一返回 NOT_FOUND 避免侧信道"）
- 短期 TODO（必须带 owner + 触发条件，参见 §8）

### 3.2 何时不写

- 代码在做什么（命名 / 类型已经表达）
- 重复 commit 信息 / PR 号 / issue 链接
- 显然的循环边界（`// i 从 0 到 len-1`）

---

## 4. SQL 相关

### 4.1 自定义 SQL 注解

任何 `@Select` / `@Update` / `@Insert` 方法必须在 **方法 Javadoc** 中写明：
- SQL 用途（"按指定日期扫描每用户首课"）
- 使用了哪些 PG 方言（`DISTINCT ON`、`ON CONFLICT`、`EXTRACT(EPOCH FROM ...)`、`BIGSERIAL`）
- 关键 join / where 语义
- 排序 / 去重的业务理由
- 返回 record 类型时的字段含义（紧贴 record 写 Javadoc）

### 4.2 SQL 字符串

复杂 SQL 在文本块内部可加 `-- 中文说明`，但优先放在方法 Javadoc，避免污染 SQL 体。

---

## 5. Flyway 迁移文件

### 5.1 文件头注释

每个 `V*__name.sql` 文件**头部必须**用 `-- ` 开头的注释块说明：
- 本次迁移的目的（建表 / 加字段 / 清理 / 修复）
- 是否破坏性（删表 / 删字段 / 改类型）
- 与既有迁移的依赖关系
- 是否幂等可重跑（只 COMMENT 的迁移、IF NOT EXISTS 等）

示例：

```sql
-- 为现存业务表 / 列追加 PostgreSQL COMMENT，方便直接连库的运维 / DBA 读懂结构。
-- 注意：本迁移仅 COMMENT，无 DDL 变更，幂等可重跑（PG 的 COMMENT ON 会直接覆盖）。
-- 不要修改 V1 / V2 / V3 已有迁移，否则 Flyway checksum 校验会失败。
```

### 5.2 已应用过的迁移

**禁止修改已经在生产或 dev 库执行过的 V*.sql 内容**（Flyway 会用 checksum 兜底报错）。
如需修订表结构或语义说明，**新增 V{n+1}__xxx.sql** 而非修改旧文件。

---

## 6. 数据库表 / 列注释（PG `COMMENT ON`）

### 6.1 必须

- **每张业务表必须有 `COMMENT ON TABLE`**：用途 + 隔离规则 + 关键约束。
- **每个业务字段必须有 `COMMENT ON COLUMN`**：业务含义 + 取值范围 + 与外键关系。
- 新建表的迁移文件必须**同时**写 `CREATE TABLE` 和对应 `COMMENT ON`。
- 既有表后续追加字段时，同迁移文件追加 `COMMENT ON COLUMN`。

### 6.2 模板

```sql
COMMENT ON TABLE  app_user IS '应用用户。来源于微信小程序 jscode2session 的 openid，所有业务数据按 user_id 隔离。';
COMMENT ON COLUMN app_user.openid IS '微信小程序用户唯一标识（当前 appid 维度），登录时按此查/建。';
```

### 6.3 何时新增 COMMENT 迁移

- 新建表 → 同迁移内写
- 字段语义变化 → 新迁移 `COMMENT ON COLUMN ... IS '...'`
- 给历史无注释的表 / 字段补注释 → 新建一个专门的 `V*__schema_comments.sql`

---

## 7. 配置文件（application.yml / pom.xml）

### 7.1 application.yml

- 按业务/技术分段，用 `# =====` 大段分隔。
- 每个配置组顶部加 1-3 行块注释说明该组用途。
- 每个 key 加单行 `# ` 行注释，说明：单位（毫秒 / 秒）、默认行为、覆盖优先级（环境变量名）。
- **凭证类（DB 密码、appid/secret、apiKey、JWT secret）必须标注"绝不能输出到日志 / 响应体"以及"生产环境通过环境变量覆盖"**。
- cron 表达式必须解释字段（"6 字段：秒 分 时 日 月 星期"）。

### 7.2 pom.xml

- 顶部加 XML 注释说明项目栈（Boot / Java 版本 / ORM / 关键三方）。
- 每个 `<dependency>` 上方加 `<!-- 用途 + 作用域选择理由 -->`。
- `<properties>` 集中维护版本号，必须有注释说明各版本的来源（Spring Boot 父 POM / 显式管理）。

---

## 8. TODO / FIXME / XXX

### 8.1 必须

- 必须包含 **owner**（issue / 责任人 / 触发条件）：
  - 正例：`// TODO: 接入 DeepSeek 后移除 demo 实现（依赖 T09 完成）`
  - 反例：`// TODO: fix later` ❌
- 必须能在 `.claude/todo/TODO.md` 找到对应条目或 issue。
- 完成后必须**同时**删除注释和 TODO 条目，避免代码 / TODO 漂移。

### 8.2 禁止

- 不要把 TODO 当"占位"留在生产路径上（如假数据、绕过鉴权、跳过校验）。
- 不要在 TODO 中堆砌方案讨论（应放 PR 描述或 `.claude/todo/`）。

---

## 9. 禁止事项

- ❌ 任何 public 类 / public 方法 / Entity 字段没有 Javadoc。
- ❌ 自定义 SQL 没有方法 Javadoc 描述用途。
- ❌ 新建表迁移没有同步写 `COMMENT ON TABLE` / `COMMENT ON COLUMN`。
- ❌ yml 凭证项没有"绝不输出日志"提示。
- ❌ 修改已应用过的 V*.sql 文件内容（即便只是加注释）。
- ❌ 注释解释 WHAT 而非 WHY（"i 自增"、"调用 save"）。
- ❌ 注释 / 代码漂移：注释说的与代码做的不一致（修改逻辑必须同步修改注释）。
- ❌ TODO 没有 owner / 触发条件。
- ❌ 用注释屏蔽代码（保留"屏蔽未使用"的死代码块，删干净即可）。

---

## 10. 工作流

### 10.1 生成 / 修改代码时

- 新建类 / record / enum → 同时写类级 Javadoc。
- 新建字段 → 同时写字段注释。
- 新建 public 方法 → 同时写方法 Javadoc（含 @param / @return / @throws）。
- 新建自定义 SQL → 同时写方法 Javadoc 与 record 字段注释。
- 新建 Flyway V*.sql → 同时写文件头说明 + 表 / 字段 COMMENT。
- 新建 yml key → 同时写行注释。
- 新建 pom 依赖 → 同时写 `<!-- 用途 -->`。

### 10.2 校验时

参见 [`.claude/rules/backend-validation.md`](./backend-validation.md) 的 "注释覆盖检查"。
注释缺失视为不合规，禁止以"功能能跑就行"为由跳过。

### 10.3 协作约定

- 用户提供新需求时，若涉及新增字段 / 新接口 / 新表，**必须**主动产出对应注释，无需用户再次提醒。
- 用户提供决策时（"选 ①"、"用方案 B"），**必须**在受影响代码的注释里写明该决策与触发时间，方便回溯。
