# backend-logging — 后端日志规范

> 本文件规定 Claude Code 在本项目生成 / 修改后端代码时**必须遵守的日志要求**。
> 与本文件冲突的产物视为不合规，须补齐后再视为完成。
>
> **核心立场：** 日志是线上排障的唯一现场。要求"关键路径可追溯、敏感数据不落盘、噪音可控"。
> 目标读者是"凌晨被告警叫起来排障的自己"：仅凭日志（含 traceId）就能复原一次请求发生了什么、卡在哪、为什么失败。

---

## 1. 总则

### 1.1 必须

- **必须存在 `logback-spring.xml`**（`src/main/resources/`），统一配置 appender、滚动策略、profile 装配、日志格式。
- **必须有请求链路 ID（traceId）**：每个 HTTP 请求分配 / 透传 traceId，写入 SLF4J `MDC`，并出现在每行日志（pattern 含 `%X{traceId}`）。
- **必须有统一访问日志**：每个请求进 / 出各一条，记录 method、path、状态码、耗时。
- **关键业务节点必须打日志**（见 §3）：写操作结果、外部调用失败、降级路径、鉴权失败。
- **异常必须带堆栈与上下文**：`log.error("...", e)`，禁止只打 `e.getMessage()` 丢失堆栈。
- **必须脱敏**：日志中禁止出现敏感字段明文（见 §5）。

### 1.2 日志框架与风格

- 统一使用 **SLF4J**（`org.slf4j.Logger` / `LoggerFactory`），底层 Logback（Spring Boot 默认，`spring-boot-starter-web` 已带 `logback-classic`，无需额外依赖）。
- **本项目统一用手写 Logger**：`private static final Logger log = LoggerFactory.getLogger(Xxx.class);`，**不**引入 Lombok `@Slf4j`，保持与既有 `WxApiClient` / `GlobalExceptionHandler` 一致。
- **必须用占位符** `{}` 拼接参数，禁止字符串 `+` 拼接：
  - 正例：`log.info("klass created userId={} klassId={}", userId, id);`
  - 反例：`log.info("klass created " + userId);` ❌
- 日志文案用中文 + 必要英文术语（traceId、openid、access_token、errcode 等保留原文）。

### 1.3 WHY > 噪音

- 日志解释"发生了什么关键业务事件 / 为什么失败 / 走了哪条降级分支"，不是给每行代码加旁白。
- 反例：循环内逐条 `log.info("处理第 i 条")` ❌；正例：循环结束打汇总"共 N 条，成功 X，失败 Y" ✅（见 `NotifyServiceImpl.scanAndSend`）。

---

## 2. 基础设施（强制）

### 2.1 logback-spring.xml（本项目已落地）

必须包含：

- **CONSOLE appender**：本地开发与容器 stdout 收集。
- **APP_FILE（RollingFileAppender + SizeAndTimeBasedRollingPolicy）**：按天 + 50MB 滚动，`maxHistory=30`、`totalSizeCap=2GB`。
- **ERROR_FILE**：`LevelFilter` 仅收 ERROR，独立 `*-error.log`。
- **日志目录环境变量化**：`${LOG_PATH:-./logs}`，镜像里指向挂载卷（如 `/app/logs`）。
- **pattern 含 `%X{traceId}`**。
- **`<springProfile>`**：`default,dev,local` 仅 CONSOLE；`prod` 加 APP_FILE + ERROR_FILE（保留 CONSOLE 供容器收集）。

> 本项目部署方式：本地启动看控制台；镜像化后用 `prod` profile，日志落 `LOG_PATH` 挂载到服务器。

### 2.2 TraceIdFilter（本项目已落地，`config/TraceIdFilter`）

- `OncePerRequestFilter` + `@Order(Ordered.HIGHEST_PRECEDENCE)`，早于 `AuthInterceptor`。
- 优先复用请求头 `X-Trace-Id`，缺失生成 12 位短 ID；回写响应头 `X-Trace-Id`。
- 访问日志：进 `--> METHOD URI`，出 `<-- METHOD URI status costMs`。
- **`finally` 中 `MDC.remove("traceId")`**，与 `UserContext.clear()` 同理防串号。

### 2.3 application.yml

- `logging.level` 仅作级别覆盖入口（appender 由 logback 主导）：root=INFO、`com.schedule`=INFO。
- 业务代码只写 INFO / ERROR；排障需要更细粒度时，临时用环境变量 `LOGGING_LEVEL_COM_SCHEDULE` 覆盖三方/框架日志，不改配置上线、也不在业务代码里写 DEBUG。

---

## 3. 分层日志职责（强制）

| 层 | 日志要求 | 禁止 |
|---|---|---|
| **Filter / Interceptor** | traceId 注入；访问日志；鉴权失败打 **ERROR**（带 path，不带 token） | 打印 Authorization / token 明文 |
| **Controller** | **不**逐方法打日志（访问日志已覆盖出入口） | 在 Controller 打业务细节日志 |
| **ServiceImpl** | 写操作（增 / 删 / 改 / 状态流转）成功打 **INFO**（含 userId + 资源 id）；校验失败 / 降级 / 被拒打 **ERROR** | 打印整个请求 / 响应对象、敏感字段 |
| **Mapper** | 不手写日志（SQL 日志交给 MyBatis-Plus 的 `log-impl`，排障调级别） | 在 Mapper 打业务日志 |
| **外部 client（`common/client`）** | 调用失败 / errcode 非 0 / 重试 / 降级必打 **ERROR**（含 errcode、errmsg） | 打印 appid / secret / api-key / 完整凭证 |

---

## 4. 日志级别规范

> **本项目只使用 INFO 与 ERROR 两个级别，禁止 WARN / DEBUG。**
> 任何 `log.warn(` / `log.debug(` 视为不合规（见 [`backend-validation.md`](./backend-validation.md) §5.2）。

| 级别 | 用途 | 本项目例子 |
|---|---|---|
| **ERROR** | 所有 `catch` 块、校验失败、被拒 / 不合规操作、降级、外部调用失败 / errcode 非 0、未捕获异常 | Redis 不可用降级、重名冲突、鉴权失败、微信 errcode 非 0、`GlobalExceptionHandler.handleAny` 兜底、旁路登录被调用 |
| **INFO** | 入参 / 状态 / 中间值、关键业务节点、写操作结果、定时任务汇总 | 登录成功、课表创建、`notify scan 完成 成功X失败Y` |

- 生产默认 root=INFO；INFO 与 ERROR 全部输出。
- **业务异常与系统异常一律用 ERROR**（异常对象作为最后一个参数带堆栈）；不再区分 WARN。
- 高频 / 可预期失败（如 token 过期、AI 字段解析失败）也走 ERROR——若噪音过大，通过收敛触发条件或抽样解决，**不得降级为 WARN / DEBUG**。

---

## 5. 脱敏（强制）

- **禁止把以下字段明文写入日志**：`password`、`token` / `accessToken` / `refreshToken` / JWT、`secret` / `api-key`、`salt`、`openid` / `unionid`、`session_key`、手机号、wx.login `code`（已有 `WxApiClient` 用 `codeHash` 脱敏）、学员姓名等个人信息。
- **业务日志默认只打非敏感标识**：`userId`、资源 id（campusId / klassId / scheduleId）、数量、`errcode`、布尔标记（"是否修改了手机号"而非手机号值）。
- 确需定位身份时用 `common/util/LogSanitizer`（`maskOpenid` / `maskToken` / `maskMobile`），绝不输出原文。
- 三方请求 URL 含 `secret` / `api-key`（微信、DeepSeek）时禁止整条 URL 打日志。

---

## 6. 禁止事项

- ❌ 没有 `logback-spring.xml`，或日志无文件滚动 / 无 traceId。
- ❌ 用 `System.out.println` / `System.err.println` / `e.printStackTrace()` 代替日志框架。
- ❌ `log.error("msg", e.getMessage())` 丢失堆栈（异常对象必须作为最后一个参数：`log.error("msg", e)`）。
- ❌ 字符串 `+` 拼接日志参数（用占位符 `{}`）。
- ❌ 在日志输出 §5 任何敏感字段明文。
- ❌ 循环内无节制打日志 / 高频路径 INFO 刷屏（应汇总到一条）。
- ❌ 使用 `log.warn(` 或 `log.debug(`（本项目仅 INFO / ERROR 两级，见 §4）。
- ❌ `catch` 后既不打日志也不上抛（吞异常）；`catch` 块必须 `log.error(..., e)`。
- ❌ 引入 Lombok `@Slf4j`（本项目统一手写 Logger）。
- ❌ MDC 用完不清理。

---

## 7. 工作流

### 7.1 生成 / 修改代码时

- 新建 ServiceImpl 写方法 → 同时补 INFO（结果）与 WARN（校验失败 / 降级）。
- 新建 `common/client` 调用 → 同时补失败 / errcode / 重试 / 降级日志。
- 新建 Filter / Interceptor → 确认 traceId 与访问日志覆盖。
- 触碰含敏感字段的对象要打日志 → 先用 `LogSanitizer` 脱敏。

### 7.2 校验时

参见 [`backend-validation.md`](./backend-validation.md) 的"日志覆盖检查"小节。
日志缺失 / 敏感字段泄露 / 使用 `printStackTrace` 视为不合规，禁止以"功能能跑就行"为由跳过。
