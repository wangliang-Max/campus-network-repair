# 个人记账系统

一个用于记录日常收支的简单 Java Web 项目。支持注册登录、按月份查看收支、分类统计、记录新增/编辑/删除。

## 技术栈

- Java 17、Spring Boot 3.2
- MyBatis-Plus 3.5、MySQL 8
- JWT（HS256）、BCrypt
- 原生 HTML/CSS/JavaScript，Fetch API

## 运行

### 1. 启动 MySQL

```bash
docker compose up -d
```

默认连接：`localhost:3307/personal_ledger`，用户名 `root`，密码 `123456`。

### 2. 启动后端

```bash
mvn spring-boot:run
```

或者：

```bash
mvn clean package
java -jar target/personal-ledger-1.0.0.jar
```

启动后访问 <http://localhost:8080>。

演示账号：`demo` / `123456`。首次启动会自动创建演示用户，并初始化 9 个收支分类。

## 课程设计报告

- `docs/个人项目课程设计报告-王亮.docx`
- `docs/个人项目课程设计报告-王亮.pdf`

报告按课程设计报告模板编写，包含摘要、相关技术、总体设计、数据库设计、项目实现、测试和总结。

## 功能

- 用户注册、登录、JWT 鉴权
- 支出/收入记录的新增、编辑、删除
- 按月份查询明细
- 本月收入、支出、结余统计
- 支出分类占比
- 用户数据隔离：只能操作自己的记录

## 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/register` | 注册并返回 Token |
| POST | `/api/auth/login` | 登录并返回 Token |
| GET | `/api/auth/me` | 当前用户 |
| GET | `/api/categories` | 分类列表 |
| GET | `/api/bills?month=2026-12` | 按月查询记录 |
| POST | `/api/bills` | 新增记录 |
| PUT | `/api/bills/{id}` | 修改记录 |
| DELETE | `/api/bills/{id}` | 删除记录 |
| GET | `/api/stats?month=2026-12` | 月度统计 |

除登录、注册外，其余接口都需要：

```text
Authorization: Bearer <token>
```

## 数据库

启动时自动执行 `src/main/resources/db/schema.sql` 和 `db/data.sql`，创建 3 张表：

- `sys_user`：用户
- `category`：收支分类
- `bill`：收支记录

`bill` 表在 `(user_id, bill_date)` 上建立联合索引，列表查询和月度统计都按该条件过滤。

## 测试

启动服务后执行：

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

脚本会依次验证登录、分类、新增、查询、统计、修改和删除。
