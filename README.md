# 西安文旅（前后端分离 · 骨架工程）

本项目按 `文旅.md` 中的模块划分，提供可扩展的 **前后端分离** 目录与 **Spring Boot + Maven + MyBatis-Plus + MySQL + Redis + Spring AI** 后端骨架；数据库连接、Redis、大模型密钥等 **均需你自行填写**，本文集中说明所有需要你手动配置的内容。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3.4.x、Maven |
| 持久化 | MyBatis-Plus、MySQL |
| 缓存 | Spring Data Redis（Lettuce） |
| AI | Spring AI 1.0.x（`spring-ai-starter-model-openai`，**默认对接阿里云百炼 DashScope OpenAI 兼容模式**；亦可改配置接其它兼容网关） |
| 前端 | Vue 3、Vite、TypeScript、Vue Router、Axios |

---

## 目录结构

```
travel_Xi'an/
├── README.md                 # 本说明（含全部「需你填写」项）
├── 文旅.md                   # 产品需求摘要
├── index.html                # 早期静态预览页（可选，与 frontend 独立）
├── docs/
│   └── schema-mysql.sql      # MySQL 表结构 + 示例数据（需在库中手动执行）
├── backend/                  # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/xian/travel/mapper/   # MyBatis-Plus Mapper
└── frontend/                 # Vue 3 前端
    ├── package.json
    ├── vite.config.ts        # 开发代理 /api -> 8080
    └── src/
```

---

## 你需要手动填写 / 配置的内容（清单）

以下 **没有默认值或必须按你的环境修改** 的项，请全部在本机配置好后再启动。

### 1. MySQL（必配，否则 MyBatis-Plus 无法连库）

在 MySQL 中 **创建数据库**（库名可自定，需与连接串一致），并执行：

- 脚本路径：`docs/schema-mysql.sql`（建表 + 可选示例数据）

**表结构由你通过 SQL 或 Flyway/Liquibase 等迁移工具维护**；当前工程 **未开启** JPA/Hibernate 自动建表。

然后通过 **环境变量** 或 **直接改** `backend/src/main/resources/application.yml` 中的占位项：

| 变量名 | 含义 | 示例 |
|--------|------|------|
| `MYSQL_HOST` | 主机 | 云库填公网或内网地址 |
| `MYSQL_PORT` | 端口 | `3306` |
| `MYSQL_DATABASE` | 库名 | `travel_xian` |
| `MYSQL_USERNAME` | 用户名 | 由你创建 |
| `MYSQL_PASSWORD` | 密码 | **由你填写** |

MyBatis-Plus 相关配置在 `application.yml` 的 `mybatis-plus` 节点（如下划线转驼峰、`IEnum` 枚举处理器等）；若扩展复杂 SQL，可在 `src/main/resources/mapper/**/*.xml` 编写映射文件并在 `mybatis-plus.mapper-locations` 中声明路径。

> **注意**：`application.yml` 里 `useSSL=true`；若本地 MySQL 未配 SSL，可改为 `useSSL=false`（自行改 URL 参数）。

### 2. Redis（建议配；不配时景点列表接口仍可走数据库）

| 变量名 | 含义 |
|--------|------|
| `REDIS_HOST` | Redis 主机 |
| `REDIS_PORT` | 端口，默认 `6379` |
| `REDIS_PASSWORD` | 密码；**无密码则留空**（不要写占位符） |
| `REDIS_DATABASE` | 逻辑库编号，默认 `0` |
| `REDIS_TIMEOUT` | 超时，默认 `3s` |

缓存相关业务参数：

| 变量名 | 含义 |
|--------|------|
| `APP_CACHE_ATTRACTION_TTL` | 热门景点列表在 Redis 中的缓存秒数，默认 `300` |

若 Redis 未启动或连接失败，当前实现会 **回退为直接查库**，不阻塞接口。

### 3. 大模型（阿里云百炼 DashScope · OpenAI 兼容，按需配）

后端依赖仍为 `spring-ai-starter-model-openai`（走 **OpenAI 兼容 HTTP 协议**）。`application.yml` 中 **默认** 指向阿里云百炼兼容地址与通义模型，你只需在控制台开通百炼并创建 API-KEY。

| 变量名 | 含义 |
|--------|------|
| `DASHSCOPE_API_KEY` | **推荐**：阿里云百炼 / DashScope 的 API Key（与官方文档命名一致） |
| `SPRING_AI_OPENAI_API_KEY` | 可选：与上一项二选一；未设置 `DASHSCOPE_API_KEY` 时使用 |
| `SPRING_AI_OPENAI_BASE_URL` | 兼容网关根地址；默认 `https://dashscope.aliyuncs.com/compatible-mode`（**不要**手动再加 `/v1`，由客户端拼接） |
| `SPRING_AI_OPENAI_MODEL` | 模型名；默认 `qwen-plus`，可按百炼文档改为 `qwen-turbo`、`qwen-max` 等 |

对应 `application.yml` 中 `spring.ai.openai.*` 节点。若改用 OpenAI 官方或其它兼容服务，只需改 `BASE_URL` 与 `MODEL` 即可。

**地域说明**：若你使用新加坡等地域的兼容端点，请以[阿里云百炼文档](https://help.aliyun.com/zh/model-studio/)中的 **OpenAI 兼容** Base URL 为准，通过环境变量覆盖 `SPRING_AI_OPENAI_BASE_URL`。

**若暂时没有 Key、且启动报错**：可启用 profile `no-ai` 排除部分自动配置：

```bash
# 示例（Windows CMD）
set SPRING_PROFILES_ACTIVE=no-ai
java -jar travel-xian-api.jar
```

配置文件：`backend/src/main/resources/application-no-ai.yml`。若 Spring AI 升级后类名变化，请按 **启动报错中的全限定类名** 自行增删 `exclude` 项。

### 4. 服务端口与其它

| 变量名 | 含义 |
|--------|------|
| `SERVER_PORT` | 后端端口，默认 `8080` |

### 5. 跨域（前端域名变化时必须改）

| 变量名 | 含义 |
|--------|------|
| `APP_CORS_ALLOWED_ORIGINS` | 允许访问后端的浏览器源，**英文逗号分隔、不要空格** |

默认包含：`http://localhost:5173,http://127.0.0.1:5173`（与 Vite 默认端口一致）。

### 6. 后端环境变量（已自带 `.env` 文件）

项目里已有 **`backend/.env`**（变量名已列好，值为空），你**直接打开这个文件填写**即可。

变量名需与上表及 `application.yml` 中 `${...}` 一致。Spring Boot **默认不会自动读取** `.env`，请在 IntelliJ 运行配置里用 **EnvFile** 等插件指向 `backend/.env`，或把变量手动配到「环境变量」、Docker、服务器上。

### 7. 前端环境变量（已自带 `.env` 文件）

项目里已有 **`frontend/.env`**，直接编辑即可。

| 变量名 | 含义 |
|--------|------|
| `VITE_API_BASE_URL` | **生产环境**下后端根地址，例如 `https://api.example.com`。开发环境可 **留空**，由 `vite.config.ts` 把 `/api` 代理到 `http://127.0.0.1:8080`。 |

**`.env` 已被 `.gitignore` 忽略**，填了密码也不会被 Git 提交。

---

## 本地运行步骤

### 后端

1. 安装 **JDK 17**、**Maven**。
2. 配置上文 **MySQL / Redis / Spring AI** 环境变量或修改 `application.yml`。
3. 在库中执行 `docs/schema-mysql.sql`。
4. 在 `backend` 目录执行：

```bash
mvn spring-boot:run
```

5. 健康检查：<http://localhost:8080/api/health>

### 前端

1. 安装 **Node.js**（建议 LTS）。
2. 在 `frontend` 目录：

```bash
npm install
npm run dev
```

3. 浏览器打开 Vite 提示的地址（一般为 <http://localhost:5173>）。

---

## API 骨架说明（当前已实现）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/health` | 健康检查 |
| GET | `/api/attractions` | 景点列表（带 Redis 缓存骨架） |
| GET | `/api/attractions/{id}` | 景点详情 |
| POST | `/api/ai/chat` | JSON body：`{"message":"..."}`，返回 `reply` 文本 |

统一响应包装：`{ "code": 0, "message": "ok", "data": ... }`（错误时 `code` 非 0）。

---

## 后续扩展建议（与 `文旅.md` 对齐）

- **景区**：人流实时、门票预约、AI 是否建议游玩 —— 可在 `Attraction` 与独立服务中扩展字段与接口。
- **游玩助手**：天气、地图 POI、文化活动 —— 新增 `controller` + `service`，第三方 Key 同样用环境变量注入。
- **社区 / 个人中心 / 订单**：新增实体、表结构、JWT 或 Spring Security 登录流程。

---

## 常见问题

1. **启动失败：数据源连接错误**  
   检查 MySQL 地址、库名、账号密码、防火墙与 `useSSL` 是否与实例匹配。

2. **Redis connection refused**  
   启动 Redis 或暂时忽略（列表接口会回退数据库）。

3. **Spring AI / DashScope 相关 Bean 创建失败**  
   配置 `DASHSCOPE_API_KEY`（或 `SPRING_AI_OPENAI_API_KEY`），确认 `SPRING_AI_OPENAI_BASE_URL` 与官方「OpenAI 兼容」文档一致；或使用 `no-ai` profile；仍失败则按报错调整 `application-no-ai.yml` 中的 `exclude`。

4. **前端跨域**  
   修改 `APP_CORS_ALLOWED_ORIGINS`，或开发态使用 Vite 代理（已配置）。

---

## 项目反思与改进（占位）

- 生产环境应使用 **Flyway/Liquibase** 或规范 SQL 脚本管理库表（与 MyBatis-Plus 配合）。
- 应接入 **统一认证**（如 OAuth2/JWT）再开放社区与订单接口。
- AI 能力建议按业务 **拆为多接口**，并增加限流与审计日志。

（你可随实现进度在本文末尾补充真实踩坑记录。）
