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

## 4. 校验执行流程（强制顺序）

1. **执行第 3 节的禁止项扫描**——如有命中：**立即停止**，回到代码生成阶段修复后再来
2. **执行第 3 节的必须项扫描**——任何一项未命中：补齐缺失代码或目录
3. **执行 Controller 误注入 Mapper 扫描**——若命中：将 Mapper 注入下沉至 ServiceImpl
4. **执行敏感字段扫描**——若 VO 中命中：移除字段或改用脱敏字段
5. **执行目录存在性检查**——缺目录则补建
6. **执行 `mvn -q -DskipTests compile`**（推荐）确保编译通过
7. 全部通过后再向用户汇报"已完成"

---

## 5. 校验失败处理

- **禁止**通过删除 / 屏蔽 / 注释代码绕过校验
- **禁止**为通过校验而在 VO 中重命名敏感字段（如 `password` → `pwd`），必须实际剔除
- **禁止**为通过校验在 Controller 中加 `@SuppressWarnings`、加注释屏蔽扫描

如校验项与用户的明确需求冲突，按 [`CLAUDE.md`](../../CLAUDE.md) "冲突处理" 流程处理：先列冲突，等待用户确认。
