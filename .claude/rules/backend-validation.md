# backend-validation — 后端代码生成后必须执行的校验规则

> 本文件规定 Claude Code 在生成或修改后端代码后**必须执行的校验**。
> 校验全部通过后方可视为任务完成。任何一项未过都需修复后重新校验。

---

## 1. 禁止项检查（出现即失败）

下列关键字、类型、依赖**不得**在任何 `.java`、`.xml`、`.yml`、`.yaml`、`pom.xml` 中出现：

| 关键字 | 原因 |
|---|---|
| `JpaRepository` | 项目禁用 Spring Data JPA |
| `EntityManager` | 项目禁用 JPA EntityManager |
| `jakarta.persistence` | 项目禁用 JPA |
| `javax.persistence` | 项目禁用 JPA（旧包） |
| `spring-boot-starter-data-jpa` | 禁用 JPA Starter |
| `hibernate-core` | 禁用 Hibernate 依赖 |
| `org.hibernate` | 禁用 Hibernate 包 |

---

## 2. 必须项检查（缺失即失败）

| 检查项 | 要求 |
|---|---|
| Mapper 接口 | 必须 `extends BaseMapper<Entity>` 且标注 `@Mapper` |
| Service 接口 | 必须 `extends IService<Entity>` |
| ServiceImpl | 必须 `extends ServiceImpl<XxxMapper, Xxx>` 且 `implements XxxService` |
| Controller | 必须只注入 `XxxService`，**不得**注入 `XxxMapper` |
| `@MapperScan` | 项目内必须存在 `@MapperScan("com.schedule.mapper")`（启动类或配置类二选一） |
| 目录结构 | 必须包含 `controller/`、`service/`、`service/impl/`、`mapper/`、`entity/`、`dto/`、`vo/`、`config/` |
| 实体注解 | Entity 必须使用 `@TableName`、`@TableId` 等 MyBatis-Plus 注解，禁止 JPA 注解 |
| 分页 | 列表接口必须使用 `Page<T>` 分页 |
| 写操作事务 | 写方法必须含 `@Transactional` |
| 敏感字段 | VO 中不得包含 `password`、`token`、`secret`、`salt`、`deleted` 等 |

---

## 3. 推荐检查命令

### 3.1 Linux / macOS / Git Bash

```bash
# 禁止项扫描
grep -R "JpaRepository\|EntityManager\|jakarta.persistence\|javax.persistence\|spring-boot-starter-data-jpa\|hibernate-core\|org.hibernate" .

# 必须项扫描（应有命中）
grep -R "BaseMapper" src/main/java/com/schedule/mapper
grep -R "IService" src/main/java/com/schedule/service
grep -R "ServiceImpl" src/main/java/com/schedule/service/impl
grep -R "@MapperScan" src/main/java/com/schedule

# Controller 是否误注入 Mapper（应无命中）
grep -RIn "Mapper " src/main/java/com/schedule/controller | grep -v "//"

# 敏感字段扫描（VO 中应无命中）
grep -RIn "password\|secret\|salt\|accessToken\|refreshToken" src/main/java/com/schedule/vo
```

### 3.2 Windows PowerShell（本项目主用环境）

```powershell
# 禁止项扫描（任一命中即失败）
Get-ChildItem -Recurse -Include *.java,*.xml,*.yml,*.yaml,pom.xml `
  | Select-String -Pattern "JpaRepository|EntityManager|jakarta\.persistence|javax\.persistence|spring-boot-starter-data-jpa|hibernate-core|org\.hibernate"

# 必须项扫描（应有命中）
Get-ChildItem -Recurse -Path src\main\java\com\schedule\mapper  -Include *.java | Select-String "BaseMapper"
Get-ChildItem -Recurse -Path src\main\java\com\schedule\service -Include *.java | Select-String "IService"
Get-ChildItem -Recurse -Path src\main\java\com\schedule\service\impl -Include *.java | Select-String "ServiceImpl"
Get-ChildItem -Recurse -Path src\main\java\com\schedule -Include *.java | Select-String "@MapperScan"

# Controller 是否误注入 Mapper（应无命中）
Get-ChildItem -Recurse -Path src\main\java\com\schedule\controller -Include *.java `
  | Select-String -Pattern "Mapper\s+\w+;"

# 敏感字段扫描（VO 中应无命中）
Get-ChildItem -Recurse -Path src\main\java\com\schedule\vo -Include *.java `
  | Select-String -Pattern "password|secret|salt|accessToken|refreshToken"

# 目录存在性检查
$dirs = @(
  "src\main\java\com\schedule\controller",
  "src\main\java\com\schedule\service",
  "src\main\java\com\schedule\service\impl",
  "src\main\java\com\schedule\mapper",
  "src\main\java\com\schedule\entity",
  "src\main\java\com\schedule\dto",
  "src\main\java\com\schedule\vo",
  "src\main\java\com\schedule\config"
)
$dirs | ForEach-Object {
  if (Test-Path $_) { "OK   : $_" } else { "MISS : $_" }
}
```

---

## 4. 注释覆盖检查（依据 [`backend-comments.md`](./backend-comments.md)）

> 注释规范是与代码并行的硬约束，不允许"功能能跑就行"。本节用脚本兜底常见缺失，
> 复杂场景（WHY 是否充分、是否漂移）由人工/Code Review 把关。

### 4.1 必须项

| 检查项 | 要求 |
|---|---|
| 类 Javadoc | `entity/` `mapper/` `dto/` `vo/` `service/` `service/impl/` `controller/` `config/` `common/**` 下每个 `public` 类 / `interface` / `record` / `enum` 都必须有 `/** ... */` 块注释 |
| 字段注释 | `entity/` `dto/` `vo/` `config/` 下每个非 static 字段 / record 组件都必须有 `/** ... */` 注释 |
| 方法注释 | `service/` `service/impl/` `controller/` `mapper/` 中每个 `public` 方法都必须有 Javadoc（构造器与 `@Override` 短方法可省略） |
| 自定义 SQL | `@Select` / `@Update` / `@Insert` / XML statement 上方必须有方法 Javadoc 描述用途、SQL 方言、关键 join / where |
| 新建表 | `V*__*.sql` 中若含 `CREATE TABLE`，同文件必须有对应 `COMMENT ON TABLE` 与每个字段的 `COMMENT ON COLUMN` |
| 迁移文件头 | 每个新增 `V*__*.sql` 必须以 `-- ` 注释块开头，说明目的 + 是否破坏性 + 是否幂等 |
| yml 凭证 | 包含 `secret` / `password` / `api-key` / `apiKey` / `appid` 的 key 必须有"绝不输出日志/响应体"或"环境变量覆盖"提示 |
| pom 依赖 | 每个 `<dependency>` 必须有 `<!-- ... -->` 说明引入原因 |

### 4.2 推荐扫描命令（Windows PowerShell）

```powershell
# 1) 没有 Javadoc 的 public class / interface / record / enum（应为空）
Get-ChildItem -Recurse -Path src\main\java\com\schedule -Include *.java |
  ForEach-Object {
    $text = Get-Content $_.FullName -Raw
    if ($text -match '(?m)^public\s+(class|interface|record|enum)\s+\w+' `
        -and $text -notmatch '/\*\*[\s\S]*?\*/\s*(?:@\w+(?:\([^)]*\))?\s*)*public\s+(class|interface|record|enum)') {
      "MISS Javadoc: $($_.FullName)"
    }
  }

# 2) 新建表迁移缺 COMMENT ON（应为空）
Get-ChildItem -Recurse -Path src\main\resources\db\migration -Include V*.sql |
  ForEach-Object {
    $text = Get-Content $_.FullName -Raw
    if ($text -match 'CREATE\s+TABLE' -and $text -notmatch 'COMMENT\s+ON\s+TABLE') {
      "MISS COMMENT ON: $($_.FullName)"
    }
  }

# 3) yml 凭证项缺脱敏提示（应为空）
Select-String -Path src\main\resources\application.yml -Pattern 'secret|password|api-key|apiKey|appid' |
  ForEach-Object {
    $line = $_.LineNumber
    $ctx = Get-Content $_.Path | Select-Object -Index ($line - 3)..($line - 1)
    if ($ctx -notmatch '环境变量|日志|响应体|敏感') {
      "MISS secret hint at line $line of $($_.Path)"
    }
  }

# 4) 未应用迁移文件头注释（应为空）
Get-ChildItem -Recurse -Path src\main\resources\db\migration -Include V*.sql |
  ForEach-Object {
    $first = (Get-Content $_.FullName -First 1)
    if ($first -notmatch '^\s*--') {
      "MISS header comment: $($_.FullName)"
    }
  }
```

### 4.3 推荐扫描命令（Linux / macOS / Git Bash）

```bash
# 1) 缺类 Javadoc 的 .java 文件（人工抽查，输出疑似命中文件名）
grep -RL "/\*\*" src/main/java/com/schedule \
  --include="*.java" | xargs -I{} sh -c 'grep -l "^public " "{}" 2>/dev/null' | sort -u

# 2) 新表迁移缺 COMMENT ON
for f in $(grep -lE "CREATE[[:space:]]+TABLE" src/main/resources/db/migration/V*.sql); do
  grep -q "COMMENT ON TABLE" "$f" || echo "MISS COMMENT ON: $f"
done

# 3) yml 凭证脱敏提示（人工抽查附近 3 行）
grep -nE "(secret|password|api-key|apiKey|appid)" src/main/resources/application.yml
```

---

## 5. 日志覆盖检查（依据 [`backend-logging.md`](./backend-logging.md)）

> 日志是线上排障的唯一现场，与代码并行的硬约束。本节脚本兜底常见违规，复杂判断（级别是否合理、是否漏打关键节点）由人工 / Code Review 把关。

### 5.1 必须项

| 检查项 | 要求 |
|---|---|
| logback 配置 | `src/main/resources/logback-spring.xml` 必须存在，且含文件滚动 appender、`%X{traceId}`、`<springProfile>` 装配 |
| traceId | 必须有 `OncePerRequestFilter` 写入 `MDC` 的 traceId 实现（本项目 `config/TraceIdFilter`），且 `finally` 中清理 MDC |
| 访问日志 | 请求进 / 出有统一日志（method / path / status / 耗时） |
| 写操作日志 | `service/impl/` 写方法（create / update / delete / 批量 / 状态流转）有 INFO 结果日志 |
| 外部调用日志 | `common/client/` 调用失败 / errcode 非 0 / 降级有 WARN/ERROR |
| Logger 风格 | 统一手写 `LoggerFactory`，**不得**出现 Lombok `@Slf4j` |

### 5.2 禁止项（出现即失败）

| 命中 | 原因 |
|---|---|
| `System.out.println` / `System.err.println` | 必须用 SLF4J，禁止直接打标准输出 |
| `printStackTrace()` | 丢失日志上下文与堆栈归集，必须 `log.error("...", e)` |
| `log.warn(` / `log.debug(` | 本项目仅 INFO / ERROR 两级（见 [`backend-logging.md`](./backend-logging.md) §4）；catch / 校验失败 / 不合规一律 ERROR |
| 日志中出现 `openid` / `token` / `secret` / `api-key` / 手机号明文 | 敏感字段泄露（见 [`backend-logging.md`](./backend-logging.md) §5） |
| `@Slf4j` | 本项目统一手写 Logger，禁止混用 |

### 5.3 推荐扫描命令（Windows PowerShell）

```powershell
# 1) logback 配置存在性
if (Test-Path src\main\resources\logback-spring.xml) { "OK   : logback-spring.xml" } else { "MISS : logback-spring.xml" }

# 2) 禁止项：System.out / System.err / printStackTrace / @Slf4j / log.warn / log.debug（应为空）
Get-ChildItem -Recurse -Path src\main\java\com\schedule -Include *.java |
  Select-String -Pattern "System\.out\.print|System\.err\.print|printStackTrace\(|@Slf4j|log\.warn\(|log\.debug\("

# 3) 敏感字段疑似明文落日志（人工复核每条命中：是否为脱敏后的值）
Get-ChildItem -Recurse -Path src\main\java\com\schedule -Include *.java |
  Select-String -Pattern 'log\.(info|warn|error|debug).*(openid|secret|api-?key|accessToken|refreshToken|password)'

# 4) ServiceImpl 写方法是否漏打日志（人工抽查：命中文件应在 save/update/remove 后有 log）
Get-ChildItem -Recurse -Path src\main\java\com\schedule\service\impl -Include *.java |
  Select-String -Pattern "LoggerFactory\.getLogger" -List |
  ForEach-Object { "HAS logger: $($_.Path)" }
```

### 5.4 推荐扫描命令（Linux / macOS / Git Bash）

```bash
# 1) logback 配置存在
test -f src/main/resources/logback-spring.xml && echo "OK logback" || echo "MISS logback"

# 2) 禁止项（应为空）
grep -RInE "System\.(out|err)\.print|printStackTrace\(|@Slf4j|log\.warn\(|log\.debug\(" src/main/java/com/schedule

# 3) 敏感字段疑似明文落日志（人工复核）
grep -RInE "log\.(info|warn|error|debug).*(openid|secret|api-?key|accessToken|refreshToken|password)" src/main/java/com/schedule
```

---

## 6. 校验执行流程（强制顺序）

1. **执行第 3 节的禁止项扫描**——如有命中：**立即停止**，回到代码生成阶段修复后再来
2. **执行第 3 节的必须项扫描**——任何一项未命中：补齐缺失代码或目录
3. **执行 Controller 误注入 Mapper 扫描**——若命中：将 Mapper 注入下沉至 ServiceImpl
4. **执行敏感字段扫描**——若 VO 中命中：移除字段或改用脱敏字段
5. **执行第 4 节的注释覆盖扫描**——任何缺失：按 [`backend-comments.md`](./backend-comments.md) 补齐后重跑
6. **执行第 5 节的日志覆盖扫描**——禁止项命中或敏感字段落日志：按 [`backend-logging.md`](./backend-logging.md) 修复后重跑
7. **执行目录存在性检查**——缺目录则补建
8. **执行 `mvn -q -DskipTests compile`**（推荐）确保编译通过
9. 全部通过后再向用户汇报"已完成"

---

## 7. 校验失败处理

- **禁止**通过删除 / 屏蔽 / 注释代码绕过校验
- **禁止**为通过校验而在 VO 中重命名敏感字段（如 `password` → `pwd`），必须实际剔除
- **禁止**为通过校验在 Controller 中加 `@SuppressWarnings`、加注释屏蔽扫描

如校验项与用户的明确需求冲突，按 [`CLAUDE.md`](../../CLAUDE.md) "冲突处理" 流程处理：先列冲突，等待用户确认。
