# 校园图书借阅管理系统

基于 **Spring Boot 3 + Vue 3 + PostgreSQL** 的前后端分离 Web 应用，用于《面向对象程序设计（Java）》期末考查。
系统覆盖用户与权限管理、图书与馆藏管理、借阅与归还管理、逾期处理与统计分析、系统设置与维护五个功能模块。

---

## 一、目录结构

```
campus-library/
├── db/                         # 数据库脚本
│   ├── 01_schema.sql           # 建表、索引、约束
│   └── 02_data.sql             # 角色、字典、分类、图书初始数据
├── backend/                    # Spring Boot 后端（端口 8080）
│   ├── pom.xml
│   └── src/main/java/com/campus/library/
│       ├── common/             # 统一返回体、分页、异常、日志注解
│       ├── config/             # 拦截器、跨域、分页插件、初始化、日志切面
│       ├── controller/         # REST 接口层
│       ├── dto/                # 请求/响应对象
│       ├── entity/             # 实体（与数据库表一一对应）
│       ├── mapper/             # MyBatis-Plus Mapper
│       ├── security/           # JWT 与登录上下文
│       ├── service/            # 业务逻辑层
│       └── strategy/           # 罚金计算策略（策略模式）
├── frontend/                   # Vue 3 前端（端口 5173）
│   └── src/
│       ├── api/                # axios 封装与接口定义
│       ├── layout/             # 主框架布局
│       ├── router/             # 路由与登录守卫
│       ├── utils/              # token 存取
│       └── views/              # 页面（登录、图书、借阅、读者、统计、系统）
└── docs/                       # 任务书与报告
```

---

## 二、环境准备

| 软件 | 版本建议 | 用途 |
|---|---|---|
| JDK | 17 | 运行 Spring Boot 3 |
| Maven | 3.8+ | 后端依赖管理与构建 |
| Node.js | 18+ | 前端构建 |
| ServBay | 最新版 | 提供 PostgreSQL，无需单独安装 |
| Navicat | 任意版本 | 数据库可视化管理 |

### 1. 启动数据库（ServBay）

1. 安装并打开 ServBay，在服务列表中找到 **PostgreSQL**，点击启动（默认端口 5432）。
2. 使用 Navicat 连接：主机 `127.0.0.1`、端口 `5432`、用户名 `postgres`、密码为 ServBay 中设置或初始生成的密码。
3. 新建数据库：名称 `campus_library`，字符集 `UTF8`，排序规则默认即可。
4. 依次执行脚本（在 Navicat 中「运行 SQL 文件」，或命令行）：

```bash
psql -U postgres -d campus_library -f db/01_schema.sql
psql -U postgres -d campus_library -f db/02_data.sql
```

> 初始化脚本会先删除同名表，重复执行不会报错，但会清空已有数据。

### 2. 启动后端

修改 `backend/src/main/resources/application.yml` 中的数据库账号密码：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/campus_library?stringtype=unspecified
    username: postgres
    password: 你的密码
```

启动：

```bash
cd backend
mvn spring-boot:run
```

启动成功后访问 `http://localhost:8080/api/auth/info` 应返回未登录提示（属正常现象）。
首次启动会自动创建角色与演示账号，控制台会打印「已初始化管理员账号」。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`（Vite 已配置 `/api` 代理到后端 8080，无需额外跨域配置）。

### 4. 默认账号
| 账号 | 密码 | 角色 | 说明 |
|---|---|---|---|
| admin | 123456 | 系统管理员 | 全部功能 |
| reader01 / reader02 / reader03 | 123456 | 读者 | 借阅演示数据 |

密码使用 BCrypt 加密存储，数据库中不保存明文。

### 5. 无 PostgreSQL 时的演示模式

如果暂时没有启动 ServBay（或没有 PostgreSQL 环境），可以用内置的 `demo` profile 以 H2 内存库（PostgreSQL 兼容模式）快速启动，界面与功能完全一致：

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

- 内存库启动时自动执行 `resources/db/h2-schema.sql` 与 `h2-data.sql`，**每次重启数据重置**；
- 该模式仅用于本地演示与截图，**正式提交的数据以 PostgreSQL 为准**，`application.yml` 默认仍是 PostgreSQL；
- `docs/screenshots/` 下的九张界面截图即由该模式生成。

---

## 三、功能清单

| 模块 | 主要功能 |
|---|---|
| 用户与权限管理 | 登录认证（JWT）、账号增删改、角色分配、密码重置、启用/停用 |
| 图书与馆藏管理 | 图书增删改查、多条件检索、分类维护、馆藏册数与可借库存联动 |
| 借阅与归还管理 | 借书（上限与重复借阅校验）、还书、续借、借阅记录查询 |
| 逾期处理与统计分析 | 逾期自动标记、罚金自动计算与缴纳登记、借阅排行、分类流通量、首页概览 |
| 系统设置与维护 | 数据字典（借期、续借次数、罚金规则）、操作日志（AOP 自动记录） |

## 四、接口速览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /api/auth/login | 登录，返回 JWT |
| GET | /api/auth/info | 当前登录用户 |
| GET | /api/books | 图书分页查询 |
| POST/PUT/DELETE | /api/books | 图书增删改 |
| GET | /api/categories | 分类列表 |
| GET | /api/borrows | 借阅记录分页查询 |
| POST | /api/borrows | 办理借书 |
| POST | /api/borrows/{id}/return | 办理还书（自动生成罚金） |
| POST | /api/borrows/{id}/renew | 办理续借 |
| GET | /api/fines | 罚金记录查询 |
| POST | /api/fines/{id}/pay | 登记罚金缴纳 |
| GET | /api/users | 用户/读者列表 |
| GET | /api/system/dicts | 数据字典 |
| GET | /api/system/logs | 操作日志 |
| GET | /api/stats/overview | 首页统计指标 |

除登录接口外，其余接口都需要请求头 `Authorization: Bearer <token>`。

---

## 五、关键设计说明

1. **分层结构**：controller → service → mapper → entity，接口层只做参数接收与结果封装，业务规则集中在 service，便于测试与复用。
2. **统一响应**：所有接口返回 `{code, msg, data}`，异常由 `GlobalExceptionHandler` 统一转换，前端只处理一种结构。
3. **库存一致性**：借书用 `available_copies = available_copies - 1 ... and available_copies > 0` 的条件更新扣减，并配合 `@Transactional`，避免并发超借。
4. **策略模式**：`FineStrategy` 定义罚金计算规则，`DailyFineStrategy` 按天累加、`CappedFineStrategy` 封顶，`FineStrategyFactory` 按字典配置选择实现，新增规则无需修改借阅流程。
5. **参数可配置**：借期、续借次数、罚金标准存在 `sys_dict` 表，管理员在页面上即可调整，不必改代码重新部署。
6. **操作日志**：`@OperationLog` 注解 + AOP 切面，自动记录操作人、模块、耗时、IP 与结果。

---

## 六、Git 与 CodeUp 提交建议

考核明确要求「分阶段、有意义地提交」，本项目已按开发顺序拆分提交，关键阶段如下（完整历史见仓库 Commits 页）：

```
docs: 报告补充作者姓名、仓库地址与提交记录说明
docs: 补充已填写的任务书与期末考查报告
feat: 完成 Vue3 前端页面、路由守卫与接口联调
feat: 完成图书、借阅、读者与系统管理的业务逻辑与 REST 接口
feat: 引入罚金计算策略模式，支持按天累加与封顶两种规则
feat: 定义用户、图书、借阅等实体与 MyBatis-Plus 数据访问层
feat: 实现统一响应、全局异常处理与 JWT 登录鉴权
chore: 搭建 Spring Boot 工程骨架与 PostgreSQL 数据源配置
feat: 完成数据库表结构设计与初始化数据脚本
chore: 初始化仓库，添加忽略规则与项目说明
```

仓库地址：`https://github.com/WZY123max/-`（main 分支）

推送到远程：

```bash
git remote add origin <仓库地址>
git branch -M main
git push -u origin main
```

后续改动的提交遵循同一规范：`feat:` 新功能、`fix:` 修复、`docs:` 文档、`chore:` 构建与配置。

---

## 七、常见问题

| 现象 | 处理方式 |
|---|---|
| 启动报 `Connection refused` | ServBay 中 PostgreSQL 未启动，或端口不是 5432 |
| 报 `password authentication failed` | `application.yml` 中的密码与 ServBay 实际密码不一致 |
| 中文乱码 | 数据库需为 UTF8 编码，连接串已带 `stringtype=unspecified` |
| 前端 404 / 接口 502 | 后端未启动，或端口被占用；确认 Vite 代理指向 8080 |
| 登录提示「用户名或密码错误」 | 确认已执行初始化（首次启动后端），或手动重置密码 |
| `mvn` 命令不存在 | 需先安装 Maven 并配置 `MAVEN_HOME` 与 `PATH` |
