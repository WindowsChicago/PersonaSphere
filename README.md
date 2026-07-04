# PersonaSphere

> 全栈联系人管理系统 — 一站式管理联系人、事项、日历与更多

PersonaSphere 是一个功能丰富的联系人与事务管理平台，采用前后端分离架构。它不仅提供基本的联系人增删改查，还集成了仪表盘小组件、事项追踪、日历视图、天气预报、通知中心等现代化功能，适用于个人或团队的日常关系管理。

---

## 技术栈

### 后端 (Backend)

| 技术 | 说明 |
|------|------|
| **Java 8** | 运行环境 |
| **Spring Boot 2.7.18** | Web 框架 |
| **Spring Security** | 认证与授权 (BCrypt 密码加密) |
| **JWT (jjwt 0.12.6)** | 无状态 Token 认证 |
| **Spring JDBC** | 数据库访问 |
| **MySQL / SQL Server** | 双数据库支持，配置即切换 |
| **Maven** | 项目构建与依赖管理 |
| **Apache Tomcat** | WAR 部署支持 |

### 前端 (Frontend)

| 技术 | 说明 |
|------|------|
| **Vue 3 (Composition API)** | 前端框架 |
| **Vue Router 4** | 前端路由与导航守卫 |
| **Vite 4** | 构建工具与开发服务器 |
| **Axios** | HTTP 请求库 |
| **SunCalc** | 日出日落时间计算 |
| **高德地图 API** | 天气数据获取 |

---

## 功能特性

### 📇 联系人管理
- 联系人的增、删、改、查
- 联系人详情展示
- 黑名单管理
- 头像上传

### 📋 事项管理
- 事项的创建与跟进
- 事项时间线视图
- 事项详情查看

### 📊 个性化仪表盘
- 可拖拽、可自定义的小组件网格布局
- **天气小组件** — 实时天气与日出日落信息
- **统计小组件** — 联系人数据概览
- **快捷操作小组件** — 一键跳转常用功能
- **近期联系人小组件** — 最近交互的联系人
- **待办事项小组件** — 即将到期的事项
- **生日小组件** — 近期生日的联系人
- **分组概览小组件** — 联系人分组统计
- **迷你日历小组件** — 日期快速查看

### 🎨 外观主题系统

PersonaSphere 拥有丰富的个性化外观系统，让界面风格随心而变。

#### 双主题模式
- **Metro (Fluent Design)** — 仿 Windows 8/10 的现代扁平化设计，干净简洁，适合高效办公
- **Liquid Glass (液态玻璃)** — 通透毛玻璃质感，卡片带 `backdrop-filter` 模糊效果，壁纸透过玻璃隐约可见，沉浸感十足

#### 强调色系统
内置 7 种预设主题色（海蓝、翠绿、橙黄、玫红、紫罗兰、青蓝、石墨），一键切换，全局生效。侧边栏、按钮、链接、高亮等所有 UI 元素随之联动。

#### 深色模式
- **手动切换** — 一键明暗交替
- **自动切换** — 支持三种策略：
  - ⏰ **定时模式** — 设定起止时间自动切换
  - 🌅 **日出日落模式** — 基于 `SunCalc` 与 GPS 坐标计算当地日出日落时间，跟随自然光变化
  - 💻 **系统跟随** — 与操作系统深色模式同步

#### 亚克力 (Acrylic) 效果
侧边栏支持可调节的亚克力材质效果：
- **模糊强度** — 自由调节背景模糊半径（默认 24px）
- **透明度** — 自由调节半透明程度（默认 0.65）
- 壁纸透过侧边毛玻璃隐约可见，层次感丰富

#### 液态玻璃模糊等级
在 Liquid Glass 主题下，支持 4 种模糊级别：
- **Auto** — 根据设备自动选择（桌面端高模糊、平板中模糊、手机低模糊，平衡性能与视觉效果）
- **High** — 完整毛玻璃效果
- **Medium** — 轻度模糊
- **Low** — 纯半透明无模糊（适合低性能设备）

#### 壁纸系统
- 每套主题模式内置适配的默认壁纸（含深色/浅色、桌面/移动端共 8 张）
- 支持用户上传自定义壁纸，与毛玻璃主题深度结合

#### 触控反馈
移动端支持振动触觉反馈 (`hapticFeedback`)，配合触摸缩放动画，操作手感细腻自然。

---

### 🔍 全局搜索 (Spotlight)
- 快速搜索联系人、事项
- 键盘快捷键支持

### 📅 日历视图
- 按日历形式展示事项与日程

### 🌤️ 天气预报
- 基于高德地图 API 获取实时天气
- 城市切换

### 🔐 用户系统
- 注册 / 登录
- JWT 无状态认证
- 个人资料管理
- 通知中心

---

## 快速开始

### 环境要求

- **JDK 8** 或更高版本
- **Maven 3.6+**
- **Node.js 16+**
- **MySQL** 或 **SQL Server**

### 1. 克隆项目

```bash
git clone <repository-url>
cd PersonaSphere
```

### 2. 配置数据库

编辑 `backend/src/main/resources/application.yml`，修改数据库激活配置：

```yaml
spring:
  profiles:
    active: mysql   # 或 sqlserver
```

根据所选数据库，编辑对应的配置文件：

- **MySQL** → `application-mysql.yml`
- **SQL Server** → `application-sqlserver.yml`

导入初始数据脚本（位于 `backend/src/main/resources/` 下）：

| 文件 | 说明 |
|------|------|
| `schema.sql` / `schema-mysql.sql` | 数据库表结构 |
| `data-sample.sql` / `data-sample-mysql.sql` | 示例数据 |
| `migration-v2-security.sql` | 安全相关表迁移 |

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器将在 `http://localhost:8081` 启动。

### 5. 一键启动（推荐）

在项目根目录双击 `start.bat`，将自动依次启动后端和前端服务，并打开浏览器。

---

## 项目结构

```
PersonaSphere/
├── start.bat                  # 一键启动脚本
├── backend/                   # Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/contacts/
│           │   ├── config/        # 配置类
│           │   ├── controller/    # REST API 控制器
│           │   ├── model/         # 数据模型
│           │   ├── security/      # JWT 安全相关
│           │   └── util/          # 工具类
│           └── resources/
│               ├── application.yml
│               ├── application-mysql.yml
│               ├── application-sqlserver.yml
│               ├── schema.sql
│               ├── data-sample.sql
│               └── migration-v2-security.sql
├── frontend/                  # Vue 3 前端
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/               # API 请求封装
│       ├── assets/            # 样式资源
│       ├── components/        # 公共组件
│       │   ├── dashboard/     # 仪表盘小组件
│       │   └── ...
│       ├── composables/       # 组合式函数
│       ├── directives/        # 自定义指令
│       ├── liquid-glass/      # 毛玻璃 UI 组件
│       ├── router/            # 路由配置
│       ├── store/             # 状态管理
│       ├── utils/             # 工具函数
│       └── views/             # 页面视图
└── uploads/                   # 文件上传目录
```

---

## API 概览

| 端点 | 方法 | 说明 |
|------|------|------|
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/contacts/**` | GET/POST/PUT/DELETE | 联系人 CRUD |
| `/api/matters/**` | GET/POST/PUT/DELETE | 事项 CRUD |
| `/api/weather/**` | GET | 天气查询 |
| `/api/upload/**` | POST | 文件上传 |

> 除登录注册外，所有 API 均需在请求头携带 `Authorization: Bearer <token>`。

---

## 数据库支持

PersonaSphere 同时支持 **MySQL** 和 **SQL Server**，通过 Spring Profile 一键切换：

```yaml
spring:
  profiles:
    active: mysql    # 切换为 sqlserver 即可
```

---

## 开发说明

- 前端开发服务器默认端口 `8081`，API 代理已通过 `vite.config.js` 配置
- 后端默认端口 `8080`
- JWT 密钥可在 `application.yml` 的 `jwt.secret` 中自定义
- Token 有效期默认 24 小时，可在 `jwt.expiration` 中调整

---

## 许可证

本项目仅供学习交流使用。

---

*PersonaSphere — 让每一次连接都更有价值。*
