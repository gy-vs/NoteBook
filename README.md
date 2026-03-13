# NoteBook - 个人记事本管理系统

<p align="center">
  <strong>一个功能丰富、界面精美的个人记事本系统</strong>
</p>

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Tailwind CSS |
| 后端 | Spring Boot 3.x + MyBatis-Plus |
| 数据库 | SQLite (嵌入式) |
| 部署 | Docker + Docker Compose |
| 设计 | Glassmorphism 玻璃拟态 + 深色主题 |

## 功能特性

- **笔记管理**: 创建、编辑、删除、批量操作
- **分类管理**: 自定义分类、颜色标签
- **标签系统**: 多标签支持、按标签筛选
- **收藏置顶**: 收藏夹、置顶优先显示
- **归档功能**: 归档不常用笔记
- **回收站**: 软删除、恢复、彻底删除
- **全文搜索**: 标题+内容搜索
- **数据统计**: 概览卡片、分类统计、标签统计、创建趋势图
- **用户认证**: 登录验证、Token 认证、会话管理
- **深色模式**: Glassmorphism 玻璃拟态风格

---

## 快速启动

### 使用 Docker Compose（推荐）

```bash
# 一键启动
docker compose up -d

# 查看日志
docker compose logs -f

# 停止服务
docker compose down
```

### 启动成功后访问

| 服务 | 地址 |
|------|------|
| **前端界面** | http://localhost:8080 |
| **后端 API** | http://localhost:9999/api |
| **健康检查** | http://localhost:9999/api/health |

### 默认登录账号

```
用户名: user
密码:   123456
```

---

## 本地开发

### 后端

```bash
cd backend
mvn spring-boot:run
```

### 前端

```bash
cd frontend-user
npm install
npm run dev
```

---

## 项目结构

```
notebook/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/notebook/
│   │   ├── controller/         # 控制器层
│   │   ├── service/            # 服务层
│   │   ├── mapper/             # MyBatis Mapper
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类（认证拦截器等）
│   │   └── common/             # 公共组件（统一响应等）
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend-user/              # Vue 3 前端
│   ├── src/
│   │   ├── api/                # API 接口封装
│   │   ├── components/         # 公共组件
│   │   ├── layouts/            # 布局组件
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # Pinia 状态管理
│   │   └── views/              # 页面视图
│   ├── Dockerfile
│   └── nginx.conf
│
├── docs/                       # 项目文档
│   ├── Requirements.md         # 需求规格说明书
│   ├── Roadmap.md              # 开发路线图
│   ├── DesignSpec.md           # UI 设计规范
│   └── SelfTestReport.md       # 自测报告
│
├── docker-compose.yml          # Docker 编排配置
└── README.md
```

---

## 文档

| 文档 | 说明 |
|------|------|
| [需求规格说明书](docs/Requirements.md) | 功能需求、数据模型定义 |
| [开发路线图](docs/Roadmap.md) | 分阶段开发计划、进度追踪 |
| [UI 设计规范](docs/DesignSpec.md) | 色彩系统、组件规范、动效规范 |
| [自测报告](docs/SelfTestReport.md) | 质量自检、交付说明 |

---

## API 接口

| 模块 | 路径 | 说明 |
|------|------|------|
| 认证 | `/api/auth/*` | 登录、登出、获取用户信息 |
| 笔记 | `/api/notes/*` | 笔记 CRUD、收藏、置顶、归档 |
| 分类 | `/api/categories/*` | 分类管理 |
| 标签 | `/api/tags/*` | 标签管理 |
| 回收站 | `/api/trash/*` | 回收站操作 |
| 统计 | `/api/stats/*` | 数据统计 |

---

## License

MIT
