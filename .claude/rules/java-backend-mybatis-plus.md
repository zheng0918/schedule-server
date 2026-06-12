# java-backend-mybatis-plus — Java 后端技术栈与目录结构强约束

> 本文件是 Java 后端的**强约束规则**。任何代码生成与修改必须严格遵守。
> 与本文件冲突的产物视为不合规，须重做。

---

## 1. 技术栈约束

### 1.1 必须使用

- **Java 17 或更高版本**
- **Spring Boot**（本项目 3.2.5）
- **MyBatis-Plus**（作为唯一 ORM 框架）
- **Lombok**
- **Bean Validation**（`jakarta.validation`，搭配 `spring-boot-starter-validation`）
- **MySQL 兼容数据库**，除非需求明确指定其他数据库
  （本项目实际使用 **PostgreSQL**，以项目实际为准）

### 1.2 禁止使用

下列技术、依赖、类、注解、包路径**一律禁止**：

- Spring Data JPA
- Hibernate ORM
- `JpaRepository`、`CrudRepository`、`PagingAndSortingRepository`
- `EntityManager`、`EntityManagerFactory`
- `jakarta.persistence.*`
- `javax.persistence.*`
- JPA Criteria API（`CriteriaBuilder`、`CriteriaQuery`）
- `spring-boot-starter-data-jpa`
- `hibernate-core`、`org.hibernate.*`

---

## 2. 标准包结构（强制）

后端代码**必须**按以下目录组织。`{basePackage}` 在本项目为 `com.schedule`。

```txt
src/main/java/{basePackage}/
  controller/                  // HTTP 入口
  service/                     // Service 接口
    impl/                      // Service 实现
  mapper/                      // MyBatis-Plus Mapper 接口
  entity/                      // 数据库实体
  dto/                         // 请求参数对象
  vo/                          // 响应对象
  config/                      // 配置类
  common/
    result/                    // 通用响应结构（ApiResponse 等）
    exception/                 // 业务异常、全局异常处理
    enums/                     // 通用枚举
    constants/                 // 通用常量
```

**说明：**
- 禁止在 `controller/` 中放业务实现，禁止在 `mapper/` 中放 Service 逻辑。
- 跨模块复用的工具放 `common/`；模块内私有 DTO/VO 放对应 `dto/`、`vo/`。
- 多模块场景可按业务子包再细分（如 `controller/user/UserController.java`），但**分层结构必须保留**。

---

## 3. MyBatis-Plus 代码模式（强制模板）

### 3.1 Mapper

```java
@Mapper
public interface XxxMapper extends BaseMapper<Xxx> {
}
```

- 必须标注 `@Mapper`
- 必须继承 `BaseMapper<Entity>`
- 复杂 SQL 使用 `@Select` / `@Update` 或 XML，不得退化为 `JdbcTemplate` 直拼

### 3.2 Service 接口

```java
public interface XxxService extends IService<Xxx> {
}
```

- 必须继承 `IService<Entity>`

### 3.3 Service 实现

```java
@Service
public class XxxServiceImpl
    extends ServiceImpl<XxxMapper, Xxx>
    implements XxxService {
}
```

- 必须标注 `@Service`
- 必须继承 `ServiceImpl<XxxMapper, Xxx>`
- 必须实现对应的 `XxxService` 接口
- 写操作方法必须考虑 `@Transactional`

### 3.4 Controller

```java
@RestController
@RequestMapping("/api/xxx")
@RequiredArgsConstructor
public class XxxController {
    private final XxxService xxxService;
}
```

- 必须使用 `@RestController`
- 必须有 `@RequestMapping("/api/xxx")` 前缀
- 必须使用 `@RequiredArgsConstructor` + `private final` 构造器注入
- **只能注入 Service，禁止直接注入 Mapper**

### 3.5 启动类 / 配置类

启动类或独立配置类**必须**包含：

```java
@MapperScan("com.schedule.mapper")
```

可放在 `ScheduleApplication` 或 `config/MybatisPlusConfig` 上，二选一，禁止两处同时存在。

---

## 4. Entity 规则

### 4.1 必须使用 MyBatis-Plus 注解

实体类放 `entity/` 包下，使用以下注解：

- `@TableName("table_name")` —— 类级，绑定表名
- `@TableId(value = "id", type = IdType.AUTO)` —— 主键
- `@TableField("col_name")` —— 字段映射（驼峰与下划线一致时可省略）
- `@TableLogic` —— 逻辑删除字段
- `@Version` —— 乐观锁字段

示例：

```java
@Data
@TableName("t_user")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_name")
    private String userName;

    @TableLogic
    private Integer deleted;

    @Version
    private Integer version;
}
```

### 4.2 禁止使用 JPA 注解

实体类中**严禁**出现以下注解（无论来自 `jakarta.persistence` 还是 `javax.persistence`）：

- `@Entity`
- `@Table`
- `@Id`
- `@Column`
- `@GeneratedValue`
- `@OneToMany` / `@ManyToOne` / `@ManyToMany` / `@OneToOne`
- `@JoinColumn`
- `@MappedSuperclass`

---

## 5. 强制依赖（pom.xml 必备项，按需引入）

```xml
<dependency>
  <groupId>com.baomidou</groupId>
  <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
  <version>3.5.x</version>
</dependency>
<dependency>
  <groupId>org.projectlombok</groupId>
  <artifactId>lombok</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

**禁止引入：**

```xml
<!-- 严禁 -->
<dependency>
  <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
  <artifactId>hibernate-core</artifactId>
</dependency>
```
