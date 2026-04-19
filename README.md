# 西安文旅（前后端分离 · 完整工程）

本项目是一个完整的西安文旅应用，包含景点实时人流查询、智能行程规划、智能社区互动等核心功能。项目采用 **前后端分离** 架构，后端使用 **Spring Boot + Maven + MyBatis-Plus + MySQL**，前端使用 **Vue 3 + Vite + TypeScript + Vue Router**。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3.4.x、Maven |
| 持久化 | MyBatis-Plus、MySQL |
| 缓存 | Spring Data Redis（Lettuce） |
| AI | Spring AI 1.0.x（`spring-ai-starter-model-openai`，**默认对接阿里云百炼 DashScope OpenAI 兼容模式**） |
| 前端 | Vue 3、Vite、TypeScript、Vue Router、Axios、Element Plus |

---

## 目录结构

```
travel_Xi'an/
├── README.md                 # 本说明文档
├── 文旅.md                   # 产品需求摘要
├── index.html                # 早期静态预览页（可选，与 frontend 独立）
├── docs/
│   └── schema-mysql.sql      # MySQL 表结构 + 示例数据（需在库中手动执行）
├── backend/                  # Spring Boot 后端
│   ├── pom.xml
│   ├── .env                  # 环境变量配置文件
│   └── src/main/java/com/xian/travel/   # 后端代码
└── frontend/                 # Vue 3 前端
    ├── package.json
    ├── .env                  # 环境变量配置文件
    ├── vite.config.ts        # 开发代理 /api -> 8080
    └── src/                  # 前端代码
```

---

## 核心功能

### 1. 景点实时人流查询
- **实时人流状态**：查询各景点的实时人流情况，避开高峰期
- **人流趋势分析**：展示景点人流变化趋势，帮助用户合理安排游览时间

### 2. 智能行程规划
- **个性化行程生成**：根据用户输入的金额预算、出行人数、游玩天数、出行偏好、特殊需求等生成智能行程
- **天气集成**：结合实时天气数据推荐合适的行程方案，确保游览体验
- **行程修改**：用户可以手动更改已生成的行程，灵活调整

### 3. 智能社区互动
- **帖子智能生成**：用户可以通过AI智能生成旅游相关帖子
- **贴文优化**：对用户发布的帖子进行智能优化，提升内容质量
- **社区管理**：查看和管理自己发布的帖子及收藏的内容

### 4. 周边设施查询
- **便民设施定位**：查询附近的卫生间、停车场、医院等便民设施
- **设施详情**：提供设施的详细信息和导航指引

### 5. 用户认证系统
- **登录/注册**：用户可以注册新账号或登录现有账号
- **路由守卫**：未登录用户无法访问受保护的页面
- **个人主页**：显示用户基本信息，包含个人中心功能入口

### 6. 用户中心
- **门票订单**：查看和管理门票订单
- **我的线路**：查看和管理旅游线路
- **我的帖子**：查看和管理发布的帖子
- **我的收藏**：查看和管理收藏的内容

---

## 你需要手动填写 / 配置的内容

### 1. MySQL（必配）

在 MySQL 中创建数据库（库名可自定，需与连接串一致），并执行：
- 脚本路径：`docs/schema-mysql.sql`（建表 + 示例数据）

然后通过环境变量或直接修改 `backend/src/main/resources/application.yml` 中的占位项：

| 变量名 | 含义 | 示例 |
|--------|------|------|
| `MYSQL_HOST` | 主机 | localhost |
| `MYSQL_PORT` | 端口 | 3306 |
| `MYSQL_DATABASE` | 库名 | travel_xian |
| `MYSQL_USERNAME` | 用户名 | root |
| `MYSQL_PASSWORD` | 密码 | 你的密码 |

### 2. Redis（建议配置）

| 变量名 | 含义 | 默认值 |
|--------|------|--------|
| `REDIS_HOST` | Redis 主机 | localhost |
| `REDIS_PORT` | 端口 | 6379 |
| `REDIS_PASSWORD` | 密码 | 无 |
| `REDIS_DATABASE` | 逻辑库编号 | 0 |
| `REDIS_TIMEOUT` | 超时 | 3s |

### 3. 大模型（按需配置）

| 变量名 | 含义 | 默认值 |
|--------|------|--------|
| `DASHSCOPE_API_KEY` | 阿里云百炼 API Key | 需填写 |
| `SPRING_AI_OPENAI_API_KEY` | OpenAI API Key | 可选 |
| `SPRING_AI_OPENAI_BASE_URL` | 兼容网关根地址 | https://dashscope.aliyuncs.com/compatible-mode |
| `SPRING_AI_OPENAI_MODEL` | 模型名 | qwen-plus |

### 4. 服务端口与跨域

| 变量名 | 含义 | 默认值 |
|--------|------|--------|
| `SERVER_PORT` | 后端端口 | 8080 |
| `APP_CORS_ALLOWED_ORIGINS` | 允许访问后端的浏览器源 | http://localhost:5173,http://127.0.0.1:5173 |

### 5. 环境变量配置

项目已提供 `.env` 文件：
- 后端：`backend/.env`
- 前端：`frontend/.env`

直接编辑这些文件填写相应的配置值即可。

---

## 本地运行步骤

### 后端

1. 安装 **JDK 17**、**Maven**。
2. 配置 MySQL 环境变量或修改 `application.yml`。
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

## API 接口说明

### 认证相关

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 用户登录 |
| POST | `/api/auth/register` | 用户注册 |
| GET | `/api/auth/userinfo` | 获取用户信息 |

### 行程相关

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/itinerary/generate` | 生成智能行程 |
| POST | `/api/itinerary/modify` | 修改行程 |

### 社区相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/community/posts` | 获取帖子列表 |
| POST | `/api/community/posts` | 发布帖子 |
| GET | `/api/community/posts/{id}` | 获取帖子详情 |
| POST | `/api/community/posts/{id}/collect` | 收藏帖子 |
| GET | `/api/community/posts/collected` | 获取收藏的帖子 |
| GET | `/api/community/posts/user` | 获取用户自己的帖子 |
| POST | `/api/community/optimize` | 优化贴文 |

### 景点相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/attractions` | 景点列表 |
| GET | `/api/attractions/{id}` | 景点详情 |
| GET | `/api/attractions/{id}/crowd` | 景点实时人流状态 |

### 天气相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/weather` | 获取天气信息 |

### 设施相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/facilities` | 查询附近设施 |

### 健康检查

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/health` | 健康检查 |

统一响应格式：`{ "code": 0, "message": "ok", "data": ... }`（错误时 `code` 非 0）。

---

## 前端页面说明

| 页面 | 路径 | 说明 |
|------|------|------|
| 登录页 | `/login` | 用户登录 |
| 注册页 | `/register` | 用户注册 |
| 首页 | `/` | 应用主页 |
| 智能行程 | `/smart-itinerary` | 智能行程生成 |
| 景点详情 | `/attraction/:id` | 景点详情 |
| 个人主页 | `/profile` | 个人信息与功能入口 |
| 门票订单 | `/ticket-orders` | 门票订单管理 |
| 我的线路 | `/my-itineraries` | 旅游线路管理 |
| 我的帖子 | `/my-posts` | 帖子管理 |
| 我的收藏 | `/my-collections` | 收藏管理 |
| 设施查询 | `/facilities` | 周边设施查询 |

---

## 常见问题

1. **启动失败：数据源连接错误**  
   检查 MySQL 地址、库名、账号密码、防火墙与 `useSSL` 是否与实例匹配。

2. **Redis connection refused**  
   启动 Redis 或暂时忽略（列表接口会回退数据库）。

3. **Spring AI / DashScope 相关 Bean 创建失败**  
   配置 `DASHSCOPE_API_KEY`（或 `SPRING_AI_OPENAI_API_KEY`），确认 `SPRING_AI_OPENAI_BASE_URL` 与官方「OpenAI 兼容」文档一致；或使用 `no-ai` profile。

4. **前端跨域**  
   修改 `APP_CORS_ALLOWED_ORIGINS`，或开发态使用 Vite 代理（已配置）。

5. **登录后无法访问页面**  
   检查浏览器 localStorage 是否存储了 token，以及后端认证拦截器是否正常工作。

---

## 项目反思与改进

- **数据库管理**：生产环境建议使用 Flyway/Liquibase 管理数据库迁移。
- **认证安全**：建议使用 JWT 或 Spring Security 进行更安全的认证。
- **日志与监控**：增加更完善的日志记录和系统监控。
- **测试覆盖**：增加单元测试和集成测试，提高代码质量。
- **性能优化**：对高频接口进行缓存优化，提高系统响应速度。

---

## 注意事项

- **安全**：生产环境中应使用 HTTPS，避免明文传输敏感信息。
- **部署**：部署时应配置合适的环境变量，不要将敏感信息硬编码在代码中。
- **维护**：定期更新依赖包，修复安全漏洞。

本项目已实现了完整的西安文旅应用功能，可根据实际需求进行扩展和定制。