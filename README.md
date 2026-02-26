# 数字论坛 (Digital Forum)

基于 Vue 3 + Spring Boot 的数码设备主题论坛，毕业设计项目。

---

## 项目简介

数字论坛是一个以数码设备讨论为核心的全栈社区平台，用户可以发帖讨论、互相关注、私信交流、对设备进行评分对比，管理员可通过后台进行内容管理和访问监控。

---

## 技术栈

| 层次 | 技术 |
|------|------|
| 前端框架 | Vue 3 (Composition API) |
| UI 组件库 | Element Plus |
| 前端路由 | Vue Router 4 |
| HTTP 客户端 | Axios |
| 数据可视化 | Chart.js |
| 后端框架 | Spring Boot 3.2 |
| 持久层 | Spring Data JPA (Hibernate) |
| 安全框架 | Spring Security |
| 数据库 | MySQL 8 |
| AI 集成 | 字节跳动 Volcanus API |

---

## 项目结构

```
.
├── digital-forum/              # Vue 3 前端
│   ├── src/
│   │   ├── api/index.js        # 所有 API 调用（集中管理，约 70 个函数）
│   │   ├── router/index.js     # 路由定义（25 个路由）
│   │   ├── views/              # 页面组件（25 个）
│   │   │   └── admin/          # 后台管理页面（8 个）
│   │   └── components/         # 公共组件（NavBar、PostCard 等）
│   └── package.json
│
└── digitalforum-backend/       # Spring Boot 后端
    └── src/main/java/com/example/digitalforum/
        ├── controller/         # 14 个控制器
        ├── service/            # 业务逻辑层
        ├── repository/         # JPA 数据访问层（17 个）
        ├── entity/             # 数据库实体（17 个）
        ├── dto/                # 请求/响应数据传输对象
        └── config/             # Security、CORS、拦截器等配置
```

---

## 功能模块

### 论坛核心
- 帖子发布、编辑、删除，支持多图上传
- 分类 + 子分类体系，支持关联具体设备型号
- 嵌套评论（多级回复）
- 帖子/评论点赞、帖子收藏
- 关键词全文搜索
- 今日热门帖排行
- AI 一键摘要（调用字节跳动大模型）

### 社交系统
- 用户关注 / 取关
- 关注动态流（仅显示关注者的帖子）
- 用户私信（会话列表 + 消息历史）
- 活动通知（被关注、点赞、评论、回复时自动通知）
- 未读消息/通知角标

### 数码设备专区
- 设备型号库（分类 → 品牌 → 型号 + 详细规格参数）
- 每款设备独立讨论版块
- 用户对设备打分评价
- 设备横向对比工具
- 设备评分排行榜（Chart.js 图表）

### 用户体系
- 注册/登录（密码加密）
- 个人资料编辑、头像上传、修改密码
- 用户等级（根据发帖、评论、互动活跃度计算）
- 浏览历史记录

### 管理后台
- **数据仪表盘**：用户数、帖子数、7 天访问趋势、分类分布、Top10 帖子/用户
- **访问日志**：记录每次请求的路径、方法、IP、用户、耗时、状态码
- **异常检测**：高频 IP 识别、批量注册行为检测
- **内容管理**：帖子删除/置顶、评论删除
- **用户管理**：封号/解封
- **举报处理**：查看举报，标记已处理
- **公告管理**：发布/置顶公告（首页轮播展示）
- **子版块管理**：创建/编辑/删除子分类
- **设备管理**：维护设备型号库和规格参数

---

## 数据库表结构（17 张表）

```
users             posts             comments
comment_likes     post_likes        post_favorites
user_follows      messages          notifications
device_models     device_specs      device_ratings
reports           announcements     subcategories
browse_history    access_logs
```

---

## 快速启动

### 环境要求

- Node.js >= 16
- JDK >= 17
- Maven >= 3.8
- MySQL >= 8.0

### 1. 准备数据库

```sql
CREATE DATABASE digital_forum CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置后端

编辑 `digitalforum-backend/src/main/resources/application.yml`，按实际情况修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/digital_forum?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
```

> JPA 配置了 `ddl-auto: update`，首次启动会自动建表，无需手动执行 SQL。

### 3. 启动后端

```bash
cd digitalforum-backend
mvn spring-boot:run
```

后端运行在 `http://localhost:8088`

### 4. 启动前端

```bash
cd digital-forum
npm install
npm run serve
```

前端运行在 `http://localhost:8080`

---

## 常用命令

### 前端

```bash
npm run serve    # 开发服务器
npm run build    # 生产构建
npm run lint     # ESLint 检查
```

### 后端

```bash
mvn spring-boot:run    # 启动应用
mvn clean install      # 构建打包
mvn test               # 运行测试
```

---

## 文件上传

上传文件存储在后端运行目录的 `uploads/` 下：

```
digitalforum-backend/uploads/
├── avatars/          # 用户头像
├── post-images/      # 帖子图片
└── device-images/    # 设备图片
```

单文件上限 5MB，单次请求上限 10MB。

---

## API 说明

前端所有接口调用集中在 `digital-forum/src/api/index.js`，Base URL 为 `http://localhost:8088/api`。

主要接口分组：

| 分组 | 路径前缀 |
|------|---------|
| 认证 | `/api/register`, `/api/login` |
| 帖子 | `/api/posts` |
| 评论 | `/api/comments` |
| 点赞/收藏 | `/api/likes`, `/api/favorites` |
| 关注 | `/api/follow` |
| 私信 | `/api/messages` |
| 通知 | `/api/notifications` |
| 设备 | `/api/devices`, `/api/ratings` |
| 用户 | `/api/user` |
| 管理后台 | `/api/admin/**` |

---

## 管理员账号

后台路由（`/admin`）通过判断用户名是否为 `admin` 鉴权，请在数据库中手动创建管理员账号，或注册后将用户名修改为 `admin`。
