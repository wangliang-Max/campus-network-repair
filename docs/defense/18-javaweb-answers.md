# JavaWeb 答辩题库答案

对应题库：`18-JavaWeb答辩题库`（A01-A20，B01-B16）

答题口径：概念与机制 6 分 + 代码/SQL/接口 6 分 + 结合本组项目 3 分。每题先给结论，再给 3-4 个要点，最后落到本项目。

## 一、A 类 机制题

### A01 GET、POST、PUT、DELETE 的语义

**答：** GET 查询，安全且幂等；POST 新增/提交，非幂等；PUT 整体更新，幂等；DELETE 删除，幂等。修改和删除不用 GET，是因为 GET 应只读、可被浏览器缓存/预取/日志记录，把参数放在 URL 还会泄露数据，并可能被爬虫误触发。

本项目：`GET /api/devices` 查设备，`POST /api/repair-orders` 提交报修，`PUT /api/devices/{id}` 修改设备，`DELETE /api/devices/{id}` 删除设备。

### A02 400、401、403、404、500

**答：** 400 请求参数或业务规则不合法；401 未认证或 Token 无效；403 已认证但无权限；404 资源不存在；500 服务器内部异常。

本项目：不带 Token 访问接口返回 401；`stu01` 查看他人报修单返回 403；重复受理已受理的单返回 400；设备不存在返回 404；未捕获异常由全局异常处理器返回 500。

### A03 Session 与 Token（JWT）认证的区别

**答：** Session 把登录状态存服务端，浏览器靠 Cookie 带 SessionId，服务端有状态；JWT 把用户信息放进签名 Token，服务端不存会话，靠验签识别用户，更适合多实例和前后端分离。代价是 JWT 退出、强制失效更麻烦。

本项目采用 JWT：登录成功返回 Token，前端放 `Authorization: Bearer <token>`，后端拦截器验签后写入 `UserContext`，没有使用 HttpSession。

### A04 Spring Boot 起步依赖与 application.yml

**答：** 起步依赖把一组常用依赖和自动配置打包，例如 `spring-boot-starter-web` 带入 Spring MVC、内嵌 Tomcat、Jackson；`application.yml` 集中管理端口、数据源、JWT、日志等配置，并支持多环境 profile。

本项目用 `spring-boot-starter-web`、`mybatis-plus-boot-starter`、`validation` 等起步依赖；配置放在 `application.yml` 与 `application-dev.yml`，数据库和 JWT 密钥可用环境变量覆盖。

### A05 数据库密码为什么不能写死在代码里

**答：** 写死会随 Git 历史泄露，无法按环境区分，泄露后也难以轮换。应外置到环境变量、`application-{profile}.yml`、配置中心或 K8s Secret，并把本地 `.env`、`application-local.yml` 加入 `.gitignore`。

本项目：`DB_PASSWORD`、`JWT_SECRET` 从环境变量读取；Compose 用 `.env` 默认值，K8s 用 `g18-secret`，仓库只提交 `02-secret.example.yaml` 占位。

### A06 @RequestParam、@PathVariable、@RequestBody

**答：** `@RequestParam` 取查询参数或表单参数，如 `?page=1&size=10`；`@PathVariable` 取路径中的变量，如 `/devices/{id}`；`@RequestBody` 取 JSON 请求体，如登录、提交报修。

本项目：设备分页用 `@RequestParam` 绑定 `DeviceQuery`；报修单详情用 `@PathVariable Long id`；登录和新增报修用 `@RequestBody` 接收 DTO。

### A07 MyBatis 中 #{} 与 ${} 的区别

**答：** `#{}` 会编译成 PreparedStatement 的 `?`，参数由 JDBC 绑定，能防 SQL 注入；`${}` 是字符串直接拼接，用户输入会进入 SQL，存在注入风险。`${}` 只能用于可信的标识符，例如经过白名单校验的排序字段。

本项目 Mapper XML 的查询条件全部用 `#{}`，例如 `o.status = #{q.status}`、`LIKE CONCAT('%', #{q.keyword}, '%')`，没有把用户输入拼进 SQL。

### A08 动态 SQL 或条件构造器解决什么问题

**答：** 解决“多个可选筛选条件”的拼接问题：条件为空时不拼该段，避免写大量 if 和多余 `AND`。MyBatis 用 `<where>` + `<if>`，MyBatis-Plus 用 `LambdaQueryWrapper`。

本项目报修单列表支持状态、优先级、机房、关键字四个可选条件，XML 中用 `<if test="...">` 动态拼接，空条件自动省略。

### A09 分页查询的基本原理

**答：** 先按条件查总数 `COUNT(*)`，再用 `LIMIT offset, size` 取当前页；总数用于计算总页数和渲染分页组件。页大小要有上限，排序要稳定，通常再加主键排序避免同时间数据乱序。

本项目：`Page<RepairOrderVO>` + `PaginationInnerInterceptor`，页大小最大 100，排序 `ORDER BY o.created_at DESC, o.id DESC`。

### A10 Entity、DTO、VO 的区别

**答：** Entity 对应数据库表；DTO 接收前端输入并做校验；VO 返回给前端展示。三者分离可以避免把密码、版本号等内部字段暴露出去，也能防止前端传入不该修改的字段。

本项目：`SysUser` 是 Entity，`LoginDTO/RegisterDTO` 是输入 DTO，`UserVO/LoginVO` 是输出 VO；`RepairOrder` 的 `version` 不会直接暴露给前端修改。

### A11 统一响应 Result 的好处

**答：** 所有接口返回统一的 `code/message/data`，前端只需一套解析逻辑；成功和失败都有稳定结构，便于全局异常处理和联调。HTTP 状态码表达传输层结果，业务 code 表达业务结果。

本项目 `Result<T>` 提供 `success/fail`，前端 Axios 响应拦截器判断 `code === 200` 后直接返回 `data`。

### A12 Controller、Service、Mapper 的职责

**答：** Controller 负责接收请求、参数校验、返回响应；Service 负责业务规则、权限和事务；Mapper 负责 SQL 与数据库访问。分层后业务逻辑可复用、可测试，Controller 不会变成大杂烩。

本项目：`RepairOrderController` 只做路由和 `@Valid`；`RepairOrderServiceImpl` 做状态机、越权、事务；`RepairOrderMapper.xml` 做多表查询和统计 SQL。

### A13 @Transactional 的作用

**答：** 声明式事务，由 Spring 代理在方法前后开启、提交或回滚事务；默认 RuntimeException 回滚，建议写 `rollbackFor = Exception.class`。同一事务内的多条写操作要么全成功，要么全失败。

本项目每次状态流转都加 `@Transactional(rollbackFor = Exception.class)`：更新工单、写状态日志、写处理记录、联动设备状态必须一起成功。

### A14 @RestControllerAdvice 如何做全局异常处理

**答：** 它是全局异常切面，配合 `@ExceptionHandler` 捕获 Controller 抛出的异常，统一转成 `Result` 和合适的 HTTP 状态码，避免每个接口重复 try-catch，也避免把堆栈直接返回给前端。

本项目 `GlobalExceptionHandler` 分别处理 `BusinessException`、参数校验异常、500、Content-Type 错误和请求方法错误。

### A15 @Valid 参数校验如何工作

**答：** `@Valid` 触发 JSR-303 校验，DTO 字段上的 `@NotBlank/@Size/@Pattern` 等注解生效；失败抛 `MethodArgumentNotValidException`，由全局异常处理器取第一条错误信息返回 400。

本项目登录、注册、提交报修、验收等 DTO 都有校验；前端 Element Plus 表单也做同样规则，提升体验，但后端仍必须校验。

### A16 日志级别与不能写日志的信息

**答：** 级别从低到高为 TRACE、DEBUG、INFO、WARN、ERROR；生产一般 INFO 起步。不能记录明文密码、Token、身份证、银行卡、完整请求体等敏感信息，也不能把用户隐私整段打印。

本项目登录失败只记录用户名，不记录密码；业务日志记录 `userId/orderId/status`，全局异常只打印堆栈，不打印请求参数。

### A17 密码为什么不能明文存储，BCrypt 加盐的作用

**答：** 明文一旦泄露可直接登录；BCrypt 是单向慢哈希，自带随机盐，同一密码每次哈希结果不同，能抵抗彩虹表；校验用 `matches`，不能解密。

本项目用 `BCryptPasswordEncoder`，注册时 `encode`，登录时 `matches`；登录失败统一提示“用户名或密码错误”，避免暴露用户是否存在。

### A18 JWT 的三部分与签名作用

**答：** JWT 由 Header、Payload、Signature 三段 Base64URL 组成，用点分隔。Payload 只是编码不是加密；Signature 用密钥对前两段签名，防止内容被篡改。密钥必须保密，泄露后别人可以伪造 Token。

本项目用 HS256，Payload 放 `sub`（用户 id）、`username`、`roleCode`、`iat`、`exp`，密钥从 `JWT_SECRET` 读取且要求至少 32 字节。

### A19 拦截器的执行流程与放行接口

**答：** 正常流程是 `preHandle -> Controller -> postHandle -> afterCompletion`；`preHandle` 返回 false 则中断。登录、注册、健康检查、接口文档等应放行；认证拦截器要先于角色拦截器执行。

本项目 `AuthInterceptor` 校验 Bearer Token 并写入 `UserContext`，`RoleInterceptor` 再读 `@RequireRole`；`afterCompletion` 清理 ThreadLocal，白名单包括 `/api/health`、`/api/auth/login`、`/api/auth/register`、`/doc.html` 等。

### A20 mvn package、java -jar 与健康检查

**答：** `mvn package` 编译、测试并打成可执行 Jar（含 `BOOT-INF` 和依赖）；`java -jar` 启动内嵌 Tomcat。健康检查接口用于负载均衡、K8s 探针和发布验证，能快速判断进程和依赖是否可用。

本项目 `target/campus-repair-1.0.0.jar` 可直接运行；`/api/health` 返回 `{"status":"UP"}`，Docker healthcheck 和 K8s readiness/liveness 都用它。

## 二、B 类 场景题

### B01 为设备预约设计 RESTful 接口

**思路：** 资源用名词，动作用 HTTP 方法表达；查询我的预约和某设备的预约用 GET + 查询参数；取消用 DELETE 或 PUT 状态；返回统一 Result，并处理时间冲突、重复预约和权限。

```http
POST   /api/reservations                 创建预约
DELETE /api/reservations/{id}            取消预约
GET    /api/reservations/my              我的预约
GET    /api/devices/{id}/reservations?date=2026-12-08
```

本项目可类比报修单：`POST /api/repair-orders` 创建，`GET /api/repair-orders/my` 查我的，`GET /api/repair-orders?deviceId=` 按设备筛选。

### B02 日期或状态后端接收失败

**思路：** 先看请求体格式和 `Content-Type`，再看日期格式是否匹配（`yyyy-MM-dd HH:mm:ss` 与 ISO），状态值是否在枚举/字典内，是否有空串、时区、前端多传字段。用 `@JsonFormat`、`@DateTimeFormat` 或统一 DTO 类型解决，并由全局异常返回 400 和具体字段。

本项目 `LocalDateTime` 由 Jackson 按 ISO 解析，前端提交 `priority` 只允许 `NORMAL/URGENT`，非法值会被校验或业务规则拦截。

### B03 查询字段总是 null，列名与属性名不一致

**思路：** 检查 SQL 是否真的查了该列、别名是否与 VO 属性一致、是否开启 `mapUnderscoreToCamelCase`；MyBatis-Plus 默认驼峰映射，XML 自定义查询可用 `AS reporterName` 或 `resultMap`。

本项目 `selectPageVO` 把 `u.real_name AS reporter_name`、`d.device_name` 查出来，依赖驼峰映射到 `reporterName/deviceName`；如果换配置，要显式写别名。

### B04 循环里逐条查询（N+1）的问题与改进

**思路：** N 条工单会发 1 + N 次查询，数据库往返多、接口慢。改为一次 JOIN 把申请人、设备、机房带出来，或先批量查再在内存拼装；给关联字段建索引。

本项目 `RepairOrderMapper.xml` 的 `baseSelect` 直接 `JOIN sys_user u`、`JOIN device d`，列表一次查询返回 `reporterName/deviceName/roomName`，没有 N+1。

### B05 多条件筛选加分页的参数设计与查询

**思路：** DTO 放 `page/size/status/priority/roomName/keyword`；Service 统一默认值和上限；Mapper 用 `<where><if>` 动态拼条件；先 count 再 limit；排序稳定。

本项目 `RepairOrderQuery` + `selectPageVO`，关键字同时匹配单号、故障描述、设备名、报障人；报障人角色还会被强制加上 `reporter_id = 当前用户`。

### B06 业务逻辑都写在 Controller 里，如何重构

**思路：** Controller 只保留参数接收、校验和返回；业务规则、权限、事务下沉到 Service；SQL 放 Mapper；DTO/VO 分离；补单元测试。

本项目按 Controller → Service → Mapper 分层，`RepairOrderController` 很薄，状态机和事务都在 `RepairOrderServiceImpl`，便于测试和维护。

### B07 状态变更和日志写入如何保证一致

**思路：** 把工单更新、状态日志、处理记录、设备联动放在同一个 `@Transactional` 方法里，任一失败整体回滚；如果是异步消息，则用本地消息表/补偿保证最终一致。

本项目 `transition()` 中 `updateOrderOrThrow`、`insertStatusLog`、`repairHandleMapper.insert`、`syncDeviceStatus` 同一事务，日志写失败工单状态也不会变。

### B08 @Transactional 加了但回滚没生效

**思路：** 常见原因：同类自调用绕过代理、方法非 public、异常被 catch 没抛出、抛的是检查异常但没配 `rollbackFor`、事务管理器/数据源不对、表引擎不支持事务、对象不是 Spring Bean。

本项目把 `@Transactional(rollbackFor = Exception.class)` 放在 public 的 `create/accept/confirm` 等入口方法上，内部私有 `transition` 被同一事务包裹，异常向上抛。

### B09 已关闭工单能否再次审批，如何防非法流转

**答：** 不能。后端不能只靠前端隐藏按钮，必须在 Service 里校验当前状态是否允许目标状态；本项目 `OrderStatus.ALLOWED` 中 `CLOSED` 的目标集合为空，`transition()` 不合法直接抛 400。

配合 `@Version` 乐观锁，两个请求同时审批时只有一个能更新成功，另一个提示“单据已被其他用户处理”。

### B10 修改 URL 中的 ID 看别人的单据

**答：** 这是水平越权（IDOR）。后端必须校验数据归属：报障人只能看 `reporterId == 当前用户` 的单，技术员/管理员才可跨人查看；列表查询也要强制加当前用户条件。

本项目 `detail()` 用 `isOwner() || isStaff()` 判断，`page()` 对非 staff 强制 `reporterId = UserContext.getUserId()`，`supplement/confirm` 也校验本人。

### B11 如何让只有审核人才能调用审批接口

**答：** 两层校验：接口层用 `@RequireRole({"TECHNICIAN","ADMIN"})` 限制角色；数据层再校验单据归属和当前状态。前端隐藏按钮只是体验，不能作为安全边界。

本项目 `RoleInterceptor` 读注解校验角色，`RepairOrderServiceImpl` 里 `requireStaff()` 和 `isOwner()` 再做业务校验。

### B12 Token 过期后后端返回什么，前端如何配合

**答：** 后端返回 401 和统一 JSON（如 `code=401, message=未登录或登录已过期`）；前端响应拦截器清除 `cnr_token/cnr_profile`，跳转 `/login?redirect=当前地址`，登录后回到原页面。

本项目 `request.js` 对 401 统一处理，避免每个页面各写一遍。

### B13 线上接口 500 的排查顺序

**思路：** 先看服务端日志的异常堆栈和发生时间，确认是哪个接口、哪个 SQL/空指针；再看最近发布和配置变更；检查数据库连接、网络、磁盘、依赖服务；必要时先回滚，再复现和修复。

本项目全局异常处理器会记录堆栈但不返回给前端；可结合 `kubectl logs`、`describe pod`、Events 和健康检查定位。

### B14 Spring Boot 启动失败的排查顺序

**思路：** 从日志第一个 `Caused by` 看起；常见是端口占用、数据源连不上、环境变量缺失、Bean 循环依赖、SQL 初始化失败、profile 配错。先看启动日志，再 `describe pod`/`docker logs`，最后最小化配置复现。

本项目常见问题是 MySQL 未 healthy 导致后端连接失败，Compose 用 `depends_on: condition: service_healthy` 解决。

### B15 新环境如何初始化数据库，如何避免测试数据进正式环境

**答：** 结构脚本 `schema.sql` 与种子脚本 `seed.sql` 分离；新环境先建库表，再按需导入种子；正式环境只跑结构迁移，不跑测试种子。更好的是 Flyway/Liquibase 版本化迁移。

本项目 `schema.sql` 建 7 张表，`seed.sql` 只用于演示；两个脚本都加 `SET NAMES utf8mb4`，K8s 首次启动由 ConfigMap 初始化。

### B16 本组主流程状态流转与触发人

**答：** `PENDING`（报障人提交）→ `INVESTIGATING`（技术员受理）→ `REPAIRING`（技术员开始维修）→ `PENDING_CONFIRM`（技术员修复完成）→ `CLOSED`（报障人验收通过）。异常分支：技术员可 `INVESTIGATING → INFO_NEEDED`，报障人补充后回 `PENDING`；报障人验收不通过则 `PENDING_CONFIRM → REPAIRING`。

本项目状态集中定义在 `OrderStatus`，每次流转同时写 `status_log` 和 `repair_handle`。
