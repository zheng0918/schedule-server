# 后端日志完善设计（schedule-server）

> 日期：2026-06-14
> 目标：当前项目几乎无日志，补齐"基础设施 + 关键业务"日志，并把日志要求沉淀为可复用规则（`personalAI/backendRules/backend-logging.md`），同步项目侧 `.claude/rules` 与校验。

---

## 1. 背景与现状

当前仅 4 个文件有日志：`WxApiClient`、`DeepSeekApiClient`、`GlobalExceptionHandler`、`NotifyServiceImpl`。
缺失：

- 无 `logback-spring.xml`，无文件输出 / 滚动；本地仅 Spring Boot 默认控制台。
- 无请求链路 ID（traceId / MDC），多请求并发时日志无法串联。
- 无统一请求访问日志（进 / 出 / 耗时 / 状态）。
- 全部 Controller、大部分 ServiceImpl（Auth/User/Campus/Klass/Schedule/Stats/Ai）、`AuthInterceptor`、`JwtUtil` 无任何日志。
- `application.yml` 无 `logging.level` 段。

## 2. 决策（已与用户确认）

| 决策点 | 选择 |
|---|---|
| 日志范围 | 基础设施 + 关键业务（**不**逐方法堆 debug） |
| 输出目标 | 控制台 + 文件滚动；本地默认控制台，镜像后经 `logback-spring.xml` 落文件挂载服务器 |
| Logger 风格 | 保持现有手写 `private static final Logger log = LoggerFactory.getLogger(...)`，**不**引入 Lombok `@Slf4j` |
| 敏感数据 | 业务日志只打 `userId` / 资源 id / 数量 / 错误码，**不**打 openid / token / secret 明文；提供轻量 `LogSanitizer` 工具备用 |
| 规则同步 | 新增独立 `backend-logging.md`（master + 项目侧），更新 `backend-validation.md` 与 `CLAUDE.md` |

无需新增依赖：`spring-boot-starter-web` 已带 `logback-classic`。

## 3. 组件设计

### 3.1 logback-spring.xml（`src/main/resources/`）

- 属性 `LOG_PATH`：`${LOG_PATH:-./logs}`。本地默认 `./logs`，镜像用环境变量指向挂载卷（如 `/app/logs`）。
- 属性 `LOG_PATTERN`：含 `%X{traceId}`，使每行日志带请求链路 ID。
- Appender：
  - `CONSOLE`：彩色，本地 / 开发可读。
  - `APP_FILE`：`RollingFileAppender` + `SizeAndTimeBasedRollingPolicy`，按天 + 单文件大小上限（如 50MB）滚动，`maxHistory`（如 30 天）、`totalSizeCap`（如 2GB）。
  - `ERROR_FILE`：仅 `ERROR` 级（`LevelFilter` onMatch=ACCEPT/onMismatch=DENY），独立 `error.log`，便于巡检。
- Profile 装配（`<springProfile>`）：
  - `default` / `dev`：root 挂 `CONSOLE`（满足"本地启动控制台打印"）。
  - `prod`：root 挂 `CONSOLE` + `APP_FILE` + `ERROR_FILE`（满足"镜像后落文件挂载"）。
- 级别：root = INFO；`com.schedule` = INFO（排障可调 DEBUG）；常见第三方降噪（如 `org.springframework.web` = INFO）。

### 3.2 TraceIdFilter（`config/`）

- `OncePerRequestFilter`，注册为最高优先级（最先执行，早于 `AuthInterceptor`）。
- 取请求头 `X-Trace-Id`，无则生成短 ID（8–12 位，去掉 UUID 连字符截断即可）。
- `MDC.put("traceId", ...)`；响应头回写 `X-Trace-Id`。
- `finally` 中 `MDC.remove("traceId")`（线程池复用隐患，与 `UserContext.clear()` 同理）。

### 3.3 访问日志

- 在 `TraceIdFilter`（或独立 `AccessLogFilter`）内，请求进出各一条 INFO：
  - 进：`method` + `path`（可含脱敏后的关键 query）。
  - 出：`status` + 耗时 ms。
- **不打 request / response body**（避免泄露与噪音）；异常细节由 `GlobalExceptionHandler` 兜底（其 `handleAny` 已 `log.error`）。
- 健康检查路径（`/health` 等）可降为 DEBUG 或忽略，避免污染。

### 3.4 LogSanitizer（`common/util/`）

- 静态工具：`maskOpenid`、`maskToken`、`maskMobile` 等，保留前后少量字符中间打码。
- 默认业务日志不打这些字段；仅在确需定位问题时用掩码值。线程无关、无状态。

### 3.5 关键业务日志补全（按"写操作 / 异常分支 / 外部调用 / 降级路径"）

- **写操作（INFO，结果一条，含 userId + 资源 id）**：
  - `AuthServiceImpl.login`：新建用户 / 回填 unionid / 登录成功（打 userId，不打 openid）。
  - `Campus/Klass/Schedule ServiceImpl`：增 / 删 / 改成功。
  - `AiServiceImpl`：parse / apply / undo 的结果与影响条数。
  - `NotifyServiceImpl`：订阅增删；`scanAndSend` 扫描条数 + 成功 / 失败统计。
- **降级 / 异常分支（WARN）**：Redis 不可用、外部接口失败（统一现有 `WxApiClient` / `DeepSeekApiClient` 的风格）。
- **AuthInterceptor**：鉴权失败 WARN（带 path，不带 token 明文）。
- 不在 Controller / Mapper 逐方法堆 debug；Controller 的进出由访问日志统一覆盖。

### 3.6 application.yml

新增 `logging.level` 段并加注释（root / `com.schedule` / 第三方降噪）。`logback-spring.xml` 存在时由其主导，yml 仅做级别覆盖入口。

## 4. 规则沉淀

### 4.1 新增 `personalAI/backendRules/backend-logging.md`（master）

内容涵盖：

- 必须有 `logback-spring.xml`（控制台 + 文件滚动 + error 单独文件 + traceId + profile 装配 + 文件路径环境变量化）。
- 必须有请求 traceId（MDC）+ 统一访问日志。
- 分层日志职责：Controller 不逐方法打 debug（访问日志覆盖）；ServiceImpl 写操作 / 异常 / 降级必打；外部 client 失败必打 WARN/ERROR。
- 级别规范：INFO=关键业务节点 / 启停；WARN=可恢复异常 / 降级；ERROR=未捕获异常 / 不可恢复；DEBUG=排障细节（默认关）。
- **禁止**打印敏感字段（openid 明文、token、secret、password、api-key、手机号）—— 复用 `backend-comments.md` / `backend-code-generation.md` 的敏感字段清单，必要时掩码。
- 禁止：日志吞异常（`log` 后丢失堆栈）、`e.printStackTrace()`、`System.out.println`、循环内无节制打日志、拼接字符串而非占位符 `{}`。
- 异常日志必须带上下文（traceId 自动 + 关键业务标识）与堆栈（`log.error(msg, e)`）。

### 4.2 同步项目侧

- 复制为 `.claude/rules/backend-logging.md`（项目语境，PostgreSQL / 现有 client 风格）。
- `backend-validation.md`（master + 项目）新增"日志覆盖检查"小节：扫描 `logback-spring.xml` 存在、`System.out.println` / `printStackTrace` 命中即失败、敏感字段在日志中出现的抽查命令（PowerShell + bash）。
- 项目 `CLAUDE.md` 第 2 节规则清单新增一行引用 `backend-logging.md`。

## 5. 验收

- `mvn -q -DskipTests compile` 通过。
- 启动后控制台每行带 traceId；同一请求进 / 出日志 traceId 一致；响应头含 `X-Trace-Id`。
- 触发一次业务写操作可见 INFO；触发鉴权失败可见 WARN；无 openid / token 明文出现在日志。
- `prod` profile 下 `./logs`（或 `LOG_PATH`）生成 app 日志与 `error.log` 并滚动。
- 校验命令：无 `System.out.println` / `printStackTrace` 命中；`logback-spring.xml` 存在。

## 6. 不做（YAGNI）

- 不做逐方法 AOP 出入参日志。
- 不做异步 appender / ELK / 链路追踪中间件接入（traceId 仅进程内 MDC，预留请求头透传）。
- 不引入额外日志依赖。
