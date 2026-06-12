# backend-code-generation — 后端代码生成规则

> 本文件规定 Claude Code 在本项目生成 Java 后端代码时的**职责划分、约束与禁止项**。
> 与本文件冲突的代码视为不合规。

---

## 1. 分层职责（强制）

| 层 | 唯一职责 | 禁止 |
|---|---|---|
| **Controller** | 处理 HTTP 入参、出参、参数校验、调用 Service | 禁止包含业务逻辑；**禁止直接注入 Mapper**；禁止直接访问数据库 |
| **Service**（接口） | 声明业务能力 | 不得包含实现 |
| **ServiceImpl** | 业务实现、事务边界、调用 Mapper、调用其他 Service | 禁止处理 HTTP 细节（`HttpServletRequest`、`ResponseEntity` 等） |
| **Mapper** | 数据库访问（SQL 执行、结果映射） | 禁止包含业务判断；禁止跨表业务组合（应由 Service 组合） |
| **DTO** | 入参对象（请求体、查询条件） | 禁止承载 Entity 字段以外的内部状态 |
| **VO** | 出参对象（响应体） | 禁止携带敏感字段；禁止直接复用 Entity |
| **Entity** | 数据库表结构映射 | 禁止用作请求体或响应体（除用户明确要求） |

---

## 2. Controller 规则

- 必须使用 `@RestController` + `@RequestMapping("/api/xxx")`
- 必须使用 `@RequiredArgsConstructor` 构造器注入 `private final XxxService`
- **禁止**注入 `XxxMapper`
- 入参必须使用 DTO，并使用 `@Valid` / `@Validated` 触发校验
- 出参必须使用 VO 或统一响应 `ApiResponse<VO>`
- 不得在 Controller 中处理事务、不得手动开启 `@Transactional`
- 路径风格：`/api/{模块}/{资源}`，资源名复数，动词通过 HTTP method 表达

---

## 3. Service / ServiceImpl 规则

- Service 接口必须 `extends IService<Entity>`
- ServiceImpl 必须 `extends ServiceImpl<Mapper, Entity> implements Service`
- **写操作**（新增、更新、删除、批量、状态流转）必须考虑事务：
  - 单方法写操作：`@Transactional(rollbackFor = Exception.class)`
  - 多步组合写操作：必须保证在同一事务边界内
- 业务异常使用 `BizException` + `ErrorCode`，禁止直接抛 `RuntimeException`
- Entity → VO 的转换在 Service 层完成，不在 Controller 完成

---

## 4. Mapper 规则

- 必须 `@Mapper` + `extends BaseMapper<Entity>`
- 简单 CRUD 直接使用 `BaseMapper` 提供的方法，**不允许重复造轮子**
- **复杂查询优先使用 MyBatis-Plus `LambdaQueryWrapper` / `LambdaUpdateWrapper`**，组装在 Service 层
- 涉及多表 join、聚合、复杂分组才允许写 `@Select` 或 XML
- 禁止在 Mapper 接口中加业务判断（如根据角色过滤等）

---

## 5. 查询与分页规则

- **列表接口必须分页**，使用 MyBatis-Plus `Page<T>`，禁止返回无分页的全量列表
- 分页入参统一：`pageNum`（从 1 开始）、`pageSize`（默认 10，最大 100）
- 复杂查询条件**必须**封装为查询 DTO（如 `XxxQuery`），不得用 `Map<String,Object>` 当入参
- **不允许生成无边界的全表查询**，包括：
  - `selectList(null)`
  - `list()` 不带 `Wrapper`
  - `find*All()` 无任何条件
  例外：字典表、配置表等**业务上明确为有限集合**的表，且需在方法注释中说明上限

---

## 6. DTO / VO / Entity 边界

- **DTO 用于请求**：`XxxCreateDTO`、`XxxUpdateDTO`、`XxxQueryDTO`
- **VO 用于响应**：`XxxVO`、`XxxDetailVO`、`XxxListVO`
- **Entity 仅用于映射数据库表**
- **禁止**把 Entity 直接当作复杂请求体，除非用户明确要求
- **禁止**返回如下敏感字段（任何 VO 必须剔除）：
  - `password`
  - `token` / `accessToken` / `refreshToken`
  - `secret` / `apiSecret` / `clientSecret`
  - `salt`
  - `deleted` / 逻辑删除标记
  - 内部审计字段（`createBy`、`updateBy` 等敏感场景）

---

## 7. 写操作与事务

| 操作 | 要求 |
|---|---|
| 新增（Create） | 单方法 `@Transactional`；返回主键或完整 VO |
| 更新（Update） | 必须先校验存在性 + 权限；`@Transactional` |
| 删除（Delete） | 优先逻辑删除（`@TableLogic`）；物理删除需用户确认 |
| 批量写 | 必须使用 `saveBatch` / `updateBatchById`；`@Transactional` |
| 多表写 | 必须在同一 `@Transactional` 边界 |

---

## 8. 异常与响应

- 统一响应结构：`ApiResponse<T>`（`code`、`message`、`data`）
- 业务异常：`throw new BizException(ErrorCode.XXX)`，由 `GlobalExceptionHandler` 捕获
- 校验失败：依赖 Spring Validation 自动返回，无需手写

---

## 9. 命名规范

| 类型 | 命名 |
|---|---|
| Controller | `XxxController` |
| Service 接口 | `XxxService` |
| Service 实现 | `XxxServiceImpl` |
| Mapper | `XxxMapper` |
| Entity | `Xxx`（与表名概念一致） |
| 请求 DTO | `XxxCreateDTO` / `XxxUpdateDTO` / `XxxQueryDTO` |
| 响应 VO | `XxxVO` / `XxxDetailVO` / `XxxListVO` |
| 表名 | 默认 `t_xxx`（蛇形） |

---

## 10. 禁止事项总览

- ❌ Controller 直接注入 Mapper
- ❌ Controller 含业务逻辑
- ❌ Mapper 含业务判断
- ❌ 无边界全表查询
- ❌ 列表接口无分页
- ❌ 用 Entity 作为复杂请求体（除非用户明确要求）
- ❌ VO / 响应返回敏感字段
- ❌ 使用 JPA / Hibernate 任意 API
- ❌ Service 中使用 `HttpServletRequest` / `ResponseEntity`
- ❌ 写操作无 `@Transactional`
