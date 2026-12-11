# Sparrow · Clean Admin

<p align="center">
  <strong>麻雀虽小，五脏俱全 —— 开箱即用的多租户、多端单体后台脚手架</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/MyBatis--Flex-1.11.8-orange" alt="MyBatis-Flex"/>
  <img src="https://img.shields.io/badge/Sa--Token-1.44.0-red" alt="Sa-Token"/>
  <img src="https://img.shields.io/badge/WxJava-4.8.0-07C160" alt="WxJava"/>
  <img src="https://img.shields.io/badge/JDK-17-blue" alt="JDK"/>
  <img src="https://img.shields.io/badge/license-MIT-green" alt="License"/>
</p>

---

## 项目简介

Sparrow 是一个**前后端分离**的多租户单体后台管理系统脚手架。在完整的 RBAC 权限底座之上，内置多租户隔离、审批工作流、数据权限、导出模板、文件存储多策略等企业级能力，并按业务模块组织（system / cms / crm / wms / mes）。

同时，Sparrow 支持**多端接入**：

- 一个管理后台（PC）
- 多个业务前端（H5 / 微信小程序 / APP），按业务自由扩展
- 不同前端可以归属不同**认证域**（管理端 / 商家端 / 消费者端 / 公开接口），登录态、Token、Session 完全隔离

适合作为中小型项目的起点做二次开发。

### 设计理念

- **简洁至上**：拒绝过度设计，Controller 只做参数校验与结果封装，业务全部下沉 Service
- **模块化单体**：业务模块之间不直接依赖，统一依赖 common + system，后续可按需拆分
- **开箱即用**：权限、租户、工作流、日志、验证码、限流、微信接入等一次到位
- **安全兜底**：全局登录拦截 + 按钮级权限 + 验证码 + 限流/防重 + XSS 清洗 + 数据脱敏
- **多端友好**：平台与认证域解耦，新增前端只需注册一个 clientId，无需改鉴权代码

---

## 文档导航

| 文档 | 内容 |
|---|---|
| [系统模块设计](docs/系统模块设计.md) | 领域划分、实体基类、认证权限链路、工作流/附件/导出/任务/消息、数据表与扩展点 |
| [账号体系设计](docs/账号体系设计.md) | 账号模型、租户与商家成员、认证域、登录流程、权限与多租户隔离 |
| [开发指南](docs/开发指南.md) | 新增模块、权限与菜单接入、Flyway 规范、乐观锁/多租户注意事项、测试与提交规范 |
| [使用与部署指南](docs/使用与部署指南.md) | 启动步骤、默认账号、配置项、demo 数据、Docker 部署、生产清单、常见问题 |
| [行政区划数据与版本管理](docs/行政区划数据与版本管理.md) | 区域数据模型、版本管理与查询示例 |
| [文档索引](docs/README.md) | 全部文档入口 |

## 系统架构

### 1. 总体架构

```mermaid
flowchart LR
    subgraph CLIENT["接入端"]
        A1["PC 管理后台<br/>Vue3 + Element Plus<br/>realm = admin"]
        A2["消费者 H5 / 小程序 / APP<br/>realm = c"]
        A3["商家 WMS 小程序 / APP<br/>realm = b"]
        A4["公开门户 / 开放接口<br/>realm = open"]
    end

    GW["Nginx / API 网关<br/>TLS · 路由 · CORS · 限流"]

    subgraph APP["Spring Boot 模块化单体 :20008"]
        SEC["认证与安全层<br/>Sa-Token 多认证域 · 全局登录拦截<br/>限流 · 防重 · XSS · 数据脱敏"]
        subgraph MOD["业务模块"]
            SYS["system<br/>用户/角色/租户/工作流/微信/客户端"]
            CMS["cms<br/>内容管理"]
            CRM["crm<br/>客户关系"]
            WMS["wms<br/>仓储管理"]
            MES["mes<br/>制造执行"]
        end
        INFRA["公共能力<br/>MyBatis-Flex · 租户插件 · 数据权限<br/>SSE 推送 · 导出引擎 · 存储策略"]
    end

    DB[("MySQL 8<br/>业务数据 + Flyway")]
    REDIS[("Redis<br/>Token/Session · 缓存 · 限流 · SSE 广播")]
    OSS["对象存储<br/>本地 / OSS / COS / MinIO"]
    WX["微信开放平台<br/>公众号 · 小程序 · APP"]
    OBS["Prometheus + Grafana"]

    A1 --> GW
    A2 --> GW
    A3 --> GW
    A4 --> GW
    GW --> SEC
    SEC --> MOD
    MOD --> INFRA
    INFRA --> DB
    SEC --> REDIS
    INFRA --> OSS
    SYS <--> WX
```

> Prometheus 通过各实例的 `/actuator/prometheus` 拉取指标，Grafana 负责展示。

### 2. 后端模块与依赖

```mermaid
flowchart BT
    COMMON["common<br/>基础设施 / 安全 / 工具"]
    SYSTEM["system<br/>权限 · 租户 · 工作流 · 微信 · 客户端"]
    CMS["cms"]
    CRM["crm"]
    WMS["wms"]
    MES["mes"]
    WEB["web<br/>启动模块 / 配置 / Flyway"]

    SYSTEM --> COMMON
    CMS --> COMMON
    CMS --> SYSTEM
    CRM --> COMMON
    CRM --> SYSTEM
    WMS --> COMMON
    WMS --> SYSTEM
    MES --> COMMON
    MES --> SYSTEM
    WEB --> COMMON
    WEB --> SYSTEM
    WEB --> CMS
    WEB --> CRM
    WEB --> WMS
    WEB --> MES
```

- `common`：统一返回体、异常、枚举、安全上下文、日志、存储、SSE、工具类
- `system`：认证授权、用户/角色/菜单、租户、工作流、日志、导出、附件、微信、客户端注册
- 业务模块：只依赖 `common + system`，彼此不直接依赖，避免模块间耦合
- `web`：唯一启动模块，聚合所有业务模块，负责配置与数据库迁移

### 3. 模块内部分层

```mermaid
flowchart LR
    C["Controller<br/>参数校验 / 结果封装"] --> S["Service<br/>业务编排 / 事务"]
    S --> M["Mapper<br/>MyBatis-Flex"]
    M --> E["Entity<br/>表映射"]
    S --> D["DTO / VO / Query<br/>出入参模型"]
    M --> DB[("MySQL")]
```

请求链路：

```mermaid
flowchart LR
    REQ["HTTP 请求"] --> ENC["编码 / CORS"]
    ENC --> SA["SaInterceptor<br/>识别认证域 + 登录校验"]
    SA --> PERM["@SaCheckPermission<br/>@RateLimit / @RepeatSubmit"]
    PERM --> CTRL["Controller"]
    CTRL --> SVC["Service"]
    SVC --> MAPPER["Mapper / MyBatis-Flex"]
    MAPPER --> DB[("MySQL")]
    SVC --> REDIS[("Redis")]
    SVC --> LOG["操作日志 / 登录日志 / 指标"]
```

### 4. 多端认证体系

平台（PC/H5/小程序/APP）与认证域（admin/b/c/open）是两个独立维度。所有前端在 `sys_client` 注册，登录时携带 `clientId`，服务端据此决定认证域。

| 认证域 | 使用方 | Token 请求头 | 权限模型 |
|--------|--------|--------------|----------|
| `admin` | PC 管理后台 | `Authorization` | 角色-菜单 RBAC + 数据权限 |
| `b` | 商家/员工端，如 WMS 小程序 | `Authorization-B` | 部门角色 + 功能权限，不返回后台菜单 |
| `c` | 消费者端 H5/小程序/APP | `Authorization-C` | 仅用户身份，无 RBAC |
| `open` | 公开门户/开放接口 | 无需 Token | 免登录，按需限流/签名 |

```mermaid
flowchart TB
    L["登录入口 /auth/login<br/>loginType + clientId + code/phone"]

    L --> CS["sys_client<br/>clientId → realm / tenant"]
    CS --> RA["admin 域"]
    CS --> RB["b 域"]
    CS --> RC["c 域"]

    RA --> SA["StpUtil<br/>loginType = login"]
    RB --> SB["StpLogic(b)<br/>loginType = b"]
    RC --> SC["StpLogic(c)<br/>loginType = c"]

    SA --> DA["Account-Session<br/>RBAC 菜单 + 按钮权限"]
    SB --> SB_SESS["Account-Session<br/>部门角色 + 功能权限"]
    SC --> DC["Account-Session<br/>仅用户身份"]

    DA --> R[("Redis")]
    SB_SESS --> R
    DC --> R
```

**登录时序：**

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端
    participant AUTH as AuthController
    participant CS as SysClientService
    participant LP as LoginProvider
    participant WX as WeChatAuthService
    participant UM as UserMembershipService
    participant RM as AuthRealmManager
    participant R as Redis

    FE->>AUTH: POST /auth/login {loginType, clientId, code/phone}
    AUTH->>CS: 按 clientId 查询启用客户端
    CS-->>AUTH: realm + tenantCode
    AUTH->>LP: 执行对应登录 Provider
    alt 微信登录
        LP->>WX: code2Session（小程序 jscode2session / MP·APP oauth2）
        WX-->>LP: openId / unionId
        LP->>UM: 按 openId / unionId 查绑定
        alt 商家端且未绑定
            LP-->>FE: 拒绝：请先绑定商家账号
        end
    end
    LP->>UM: 校验租户成员关系
    LP->>RM: login(realm, SessionUser)
    RM->>R: 写入对应认证域 token + session
    RM-->>AUTH: token / tokenName
    AUTH-->>FE: {token, tokenName, realm, clientId}
```

**关键点：**

- 同一账号可同时登录管理后台和 WMS 小程序，Session 互不覆盖
- Token 头由登录响应中的 `tokenName` 决定，前端不要写死 `Authorization`
- `b` 域强制校验商家成员关系并加载部门上下文
- `c` 域不加载任何管理菜单/角色权限
- 在线用户支持跨认证域查看与强制下线

### 5. 身份与租户模型

```mermaid
erDiagram
    SYS_USER ||--o{ SYS_USER_SOCIAL : "绑定第三方身份"
    SYS_USER ||--o{ B_USER_MEMBERSHIP : "加入商家"
    SYS_TENANT ||--o{ B_USER_MEMBERSHIP : "商家成员"
    SYS_TENANT ||--o{ SYS_CLIENT : "租户级客户端"
    SYS_USER ||--o{ SYS_USER_DEPT : "所属部门"
    SYS_DEPT ||--o{ SYS_USER_DEPT : "部门"
    SYS_USER_DEPT ||--o{ SYS_USER_DEPT_ROLE : "部门角色"
    SYS_ROLE ||--o{ SYS_USER_DEPT_ROLE : "角色"
    SYS_ROLE ||--o{ SYS_ROLE_MENU : "菜单授权"
    SYS_MENU ||--o{ SYS_ROLE_MENU : "权限项"
```

- **统一账号**：`sys_user` 一份账号，通过 `user_category` 区分平台 / B 端 / C 端
- **第三方绑定**：`sys_user_social` 按 `provider + appType + appId + openId` 绑定，`unionId` 关联同一开放平台下的多个应用
- **多租户**：共享库共享表，`tenant_id` 隔离；B 端通过 `b_user_membership` 进入租户
- **部门角色**：B 端权限来自“当前部门下的角色”，支持一人多部门
- **客户端注册**：`sys_client` 记录每个前端的平台、认证域、绑定租户、Token 有效期

### 6. 微信多应用接入

```mermaid
flowchart LR
    subgraph WXCLIENT["微信侧"]
        MP["公众号 H5"]
        MA["小程序"]
        APP["APP"]
    end

    subgraph ACCOUNT["应用凭据"]
        ACC["sys_wechat_account<br/>MP / MINI_PROGRAM / APP<br/>appId + appSecret"]
    end

    subgraph IDENTITY["身份绑定"]
        SOCIAL["sys_user_social<br/>appId + openId + unionId"]
        USER["sys_user<br/>统一平台账号"]
    end

    MP --> ACC
    MA --> ACC
    APP --> ACC
    MP --> SOCIAL
    MA --> SOCIAL
    APP --> SOCIAL
    SOCIAL --> USER
```

- 公众号管理支持：菜单（可视化编辑/发布/反向同步）、粉丝、标签、素材、图文草稿与发布、评论、模板消息、客服消息、自动回复、JS-SDK、网页授权
- 小程序登录：`jscode2session` 换取 openId/unionId
- 公众号 / APP 登录：`sns/oauth2/access_token` 换取 openId/unionId
- **C 端**：首次微信登录可自动创建 C 端账号并绑定
- **B 端**：必须先有商家员工账号并完成微信绑定，避免误建消费者账号

### 7. 部署拓扑

```mermaid
flowchart TB
    CLIENT["浏览器 / 微信小程序 / APP"] --> NGINX["Nginx<br/>HTTPS · 静态资源 · 反向代理"]
    NGINX --> APP1["sparrow 应用实例 1"]
    NGINX --> APP2["sparrow 应用实例 2"]

    APP1 --> MYSQL[("MySQL 8")]
    APP2 --> MYSQL
    APP1 --> REDIS[("Redis 6")]
    APP2 --> REDIS
    APP1 --> OSS["对象存储"]
    APP2 --> OSS

    PROM["Prometheus"] --> APP1
    PROM --> APP2
    GRAF["Grafana"] --> PROM
```

- 应用无状态，可水平扩展；会话与 Token 存 Redis
- SSE 推送经 Redis 频道广播，多实例下无需粘性会话
- Nginx 对 `text/event-stream` 需关闭响应缓冲（`proxy_buffering off`）
- Flyway 在应用启动时自动执行数据库迁移

---

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.5.0 | 基础框架 |
| MyBatis-Flex | 1.11.8 | ORM，支持 ActiveRecord 与多租户插件 |
| Sa-Token | 1.44.0 | 认证授权，UUID Token + Redis 分布式会话，多认证域隔离 |
| Flyway | 随 Boot BOM | 数据库版本化迁移 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.2+ | 缓存、会话、验证码、限流、SSE 广播 |
| WxJava | 4.8.0 | 微信公众号 / 小程序 SDK |
| Knife4j | 4.5.0 | API 文档（启动后访问 `/doc.html`） |
| EasyExcel | 3.3.3 | Excel 导入导出 |
| fastjson2 | 2.0.65 | JSON 处理 |
| jsoup | 1.23.2 | 富文本 XSS 清洗 |
| Micrometer | 随 Boot BOM | Prometheus 指标 |

### 前端 Monorepo

前端统一放在 `frontend/`，采用 **npm workspaces** 组织，按业务域拆分应用，平台（H5 / 小程序 / APP）在 uni-app 工程内通过构建目标区分，避免多份重复代码。

| 工程 | 技术栈 | 用途 |
|------|--------|------|
| `frontend/apps/admin-web` | Vue 3 + Element Plus + Vuex + TinyMCE + ECharts | PC 管理端 |
| `frontend/apps/cms-app` | uni-app (Vue 3) | CMS 业务域：H5 / 小程序 / App |
| `frontend/apps/wms-app` | uni-app (Vue 3) | WMS 仓库管理端：H5 / 小程序 / App |
| `frontend/apps/wms-catalog-app` | uni-app (Vue 3) | WMS 产品目录展示：H5 / 小程序 / App |

共享包位于 `frontend/packages/`：

| 包 | 说明 |
|----|------|
| `@sparrow/auth-sdk` | 登录态、tokenName、clientId、请求头 |
| `@sparrow/api-sdk` | 基于 fetch 的通用请求层 |
| `@sparrow/ui-kit` | Web 端通用组件与设计变量 |
| `@sparrow/cms-shared` | CMS 常量与纯函数 |
| `@sparrow/wms-shared` | WMS 常量与纯函数 |

新增业务前端时，不需要修改后端鉴权代码，只需：

1. 在「系统管理 → 系统配置 → 客户端管理」注册 `clientId`
2. 登录时携带 `clientId`
3. 按登录响应中的 `tokenName` 设置请求头

---

## 功能特性

### 多端与客户端管理

- **客户端注册**：`sys_client` 管理每个前端的平台、认证域、租户范围、Token 有效期
- **认证域隔离**：admin / b / c / open 四个域独立 Token 与 Session
- **租户绑定**：商家端客户端直接绑定租户，登录时由服务端决定租户，防止前端越权切换
- **在线用户**：跨认证域查看会话，支持按域强制下线

### 系统管理

- 用户 / 角色 / 菜单 / 部门 / 岗位 / 字典 / 区域管理
- **按钮级权限**：`@SaCheckPermission` 后端强制校验，菜单表 `permission` 列统一管理权限标识
- **数据权限**：全部 / 本部门 / 本部门及下级 / 仅本人 / 自定义
- **系统参数**：运行参数页面化配置（`sys_config`），业务代码通过 `SysConfigService.getValue(key, default)` 读取
- **定时任务**：可视化任务管理（cron 生成器、启停、手动执行、执行日志）；
  业务任务实现 `SysJobHandler` 接口即被管理页识别；Redis 锁 + 进程内防重保证多实例安全
- 操作日志、登录日志、任务中心、消息中心、意见反馈

### 多租户

- 共享库共享表（`tenant_id` 列隔离），MyBatis-Flex 租户插件自动拼接过滤条件
- 异步线程池通过 `TenantContextTaskDecorator` 自动传递租户上下文
- 租户管理、租户初始化管理员、公开租户信息接口

### 对外产品展示

- 独立展示端 `wms-catalog-app`：H5 / 小程序 / App
- 公开接口：`/api/open/v1/catalog/**`，无需登录
- 只展示 WMS 中**已上架**（`status = 1`）的商品
- 独立 DTO，不暴露成本价、库存、供应商等内部字段
- 商品上架/下架直接复用 WMS 产品管理中的上架/下架操作
- 支持关键词、分类筛选、分页、下拉刷新、上拉加载

### 微信管理

- 公众号账号配置（服务号 / 订阅号）
- 可视化菜单编辑：手机预览、点击新增、即时入库、发布、线上菜单查看与反向同步
- 粉丝管理：同步、备注、多标签
- 标签管理
- 素材管理：图片 / 语音 / 视频同步、上传、删除
- 图文发布：草稿箱、富文本编辑、封面上传、发布、已发布列表
- 评论管理：查看、回复、删除、精选、开关评论
- 消息发送：从粉丝/系统用户中选择接收人，支持群发
- 模板消息：模板列表、模板管理（添加/删除）、动态字段解析、发送日志
- 客服消息：文本 / 图片（素材库选择）
- 自动回复：关键词匹配、文本 / 图片 / 图文（引用已发布图文）
- JS-SDK 签名、网页授权

### 安全防线

- 全局登录拦截（白名单精确到方法级）；生产环境自动屏蔽 API 文档
- **图形验证码**（Redis 一次性消费）+ **短信验证码登录**（发送需图形验证码前置）
- **密码策略**：8-32 位且必须同时包含字母和数字（创建、重置、修改统一校验）
- **登录失败锁定**：连续失败 5 次锁定 15 分钟（可配置），成功登录或重置密码自动清零
- **链路追踪**：每个请求生成/透传 `X-Trace-Id`，日志与响应头可直接关联
- `@RateLimit` 接口限流（Redis 固定窗口，支持 IP/用户/全局维度）
- `@RepeatSubmit` 防重复提交（调用方 + URI + 参数摘要）
- 富文本 XSS 清洗（jsoup 白名单，入库前过滤）
- **附件上传白名单**：扩展名白名单可在「系统参数」中维护（默认不含脚本与 SVG）
- **数据脱敏**：`@Desensitize(type = PHONE/EMAIL/ID_CARD/BANK_CARD/NAME)` 注解 VO 字段

### 实时推送（SSE）

- 站内消息落库后经 `/sse/subscribe` 实时推送，前端免轮询
- 前端工具：`utils/sse.js`（自动重连、多事件回调）；后端：`SsePushService.pushToUser/pushToAll`
- 推送经 Redis 频道 `sse:push` 广播扇出，多实例部署下跨实例实时可达
- Nginx 需关闭 `text/event-stream` 响应缓冲；30s 心跳已内置

### 运维与监控

- **健康检查**：`/actuator/health`（Docker healthcheck 已接入）
- **运行监控页**：JVM 堆内存/线程/GC、CPU、磁盘、数据库连接池、请求量与 Top 接口耗时
- **Prometheus 指标**：`/actuator/prometheus`
- **监控栈**：`deploy/monitoring/docker-compose.yml` 一键拉起 Prometheus + Grafana
- **配置加密**（jasypt）：敏感值写 `ENC(密文)`，密钥经 `JASYPT_ENCRYPTOR_PASSWORD` 注入
- **数据库迁移**（Flyway）：启动自动执行 `db/migration/V*.sql`

### 审批工作流

- 流程模板可视化配置，节点支持指定人 / 角色 / 部门，或签 / 会签 / 顺序会签，抄送节点
- 通过、拒绝、回退、转交、撤回；驳回后重新发起
- **超时自动处理**：节点可配超时自动通过/拒绝；催办、超时提醒
- **业务字段 SPI**：业务模块实现 `WorkflowBizFieldProvider` 声明字段目录
- 审批记录全程留痕（`wf_record`），已执行路径可视化

### 内容与文件

- CMS：文章（审批发布流）、分类、标签、评论、收藏、轮播图、友链、单页面
- 文件存储策略模式：本地 / 阿里云 OSS / 腾讯云 COS / MinIO
- 导出模板引擎：在线配置导出列，异步任务 + 任务中心
- **Excel 导入**：模板下载 → 上传 → 逐行校验 → 错误明细回报

### 业务模块

- **CRM**：客户管理
- **WMS**：仓库 / 库位 / 出入库 / 库存 / 批次 / 采购 / 销售 / 盘点 / 移库 / 预警 / 条码 / 手机端
- **MES**：BOM / 物料 / 工序 / 工单 / 成品

---

## 项目结构

```
sparrow
├── common                         # 公共模块：config / core / enums / exception / log / secure / utils
├── web                            # 启动模块：主类 + 配置 + Flyway 迁移脚本 + 代码生成
├── modules
│   ├── system                     # 系统管理
│   │   ├── auth                   # 登录、认证域、微信登录
│   │   ├── client                 # 多端客户端注册
│   │   ├── user / role / menu     # 账号与 RBAC
│   │   ├── tenant                 # 多租户
│   │   ├── workflow               # 审批工作流
│   │   └── wechat                 # 公众号 / 小程序管理
│   ├── cms                        # 内容管理
│   ├── crm                        # 客户关系
│   ├── wms                        # 仓储管理（含手机端接口）
│   └── mes                        # 制造执行
├── frontend                       # 前端 monorepo（npm workspaces）
│   ├── apps
│   │   ├── admin-web              # PC 管理端（Vue3 + Element Plus）
│   │   ├── cms-app                # CMS 业务域 uni-app（H5 / 小程序 / App）
│   │   ├── wms-app                # WMS 业务域 uni-app（H5 / 小程序 / App）
│   │   └── wms-catalog-app        # WMS 产品目录展示端 uni-app（H5 / 小程序 / App）
│   ├── packages
│   │   ├── auth-sdk               # 登录态 / tokenName / clientId
│   │   ├── api-sdk                # 通用请求层
│   │   ├── ui-kit                 # Web 通用组件
│   │   ├── cms-shared             # CMS 常量与纯函数
│   │   └── wms-shared             # WMS 常量与纯函数
│   ├── package.json
│   └── package-lock.json
├── docs                           # 设计、开发与使用文档
├── deploy/monitoring              # Prometheus + Grafana
├── .github/workflows              # CI（后端测试 + 覆盖率 + 前端构建）
├── docker-compose.yml             # Redis / MySQL(可选 profile) / 应用
└── pom.xml
```

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+（uni-app / Vite 5；admin-web 单独运行可用 16+）

### 后端启动

1. 创建数据库：

```sql
CREATE DATABASE sparrow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

2. 修改 `web/src/main/resources/application-dev.yml` 中的 MySQL / Redis 连接信息。

3. 启动（数据库结构由 **Flyway 自动迁移**，无需手工执行 SQL）：

```bash
mvn clean install
cd web
mvn spring-boot:run
```

> **迁移说明**：全新空库会执行 `db/migration/V1__init.sql` 完成建表、种子数据与菜单初始化；
> 已有表的库（无 `flyway_schema_history`）会自动 baseline 到 V1，跳过 V1 建表，只执行 V2+。
> 后续变更请新增 `V2__xxx.sql`、`V3__xxx.sql`，**不要修改已执行过的脚本**。

4. 访问：

- 管理后台：http://localhost:8080（前端 dev server）
- 接口文档：http://localhost:20008/doc.html
- 健康检查：http://localhost:20008/actuator/health

5. 默认账号（初始化基线内置）：

| 账号 | 密码 | 说明 |
|---|---|---|
| `admin` | `123456` | 平台超级管理员 |

> **安全提示**：默认密码仅用于首次体验，登录后请立即在「个人中心 → 修改密码」中修改，并删除或禁用不需要的演示数据。

### 前端启动

```bash
# 进入前端 monorepo，安装一次即可（npm workspaces）
cd frontend
npm install

# PC 管理端
npm run dev:admin

# CMS 业务域（H5 / 小程序）
npm run dev:cms
npm run dev:cms:mp

# WMS 业务域（H5 / 小程序）
npm run dev:wms
npm run dev:wms:mp

# 产品目录展示端（H5 / 小程序）
npm run dev:catalog
npm run dev:catalog:mp
```

构建：

```bash
npm run build:admin
npm run build:cms:h5
npm run build:cms:mp
npm run build:cms:app
npm run build:wms:h5
npm run build:wms:mp
npm run build:wms:app
npm run build:catalog:h5
npm run build:catalog:mp
npm run build:catalog:app
```

### Docker 部署

```bash
# 1. 准备外部数据库，并设置数据源环境变量（也可写入同目录 .env 文件）
export TEST_DB_HOST=你的数据库地址
export TEST_DB_PORT=3306
export TEST_DB_NAME=sparrow
export TEST_DB_USERNAME=root
export TEST_DB_PASSWORD=你的密码

# 2. 构建并启动（Redis 容器 + 应用容器）
docker compose up -d --build

# 全容器化（额外启动 MySQL 容器，需取消 compose 中三行 TEST_DB_* 注释）
export MYSQL_ROOT_PASSWORD=你的密码
docker compose --profile local up -d --build
```

应用容器带健康检查（`/actuator/health`），Flyway 在首次启动时自动执行 `V1__init.sql` 完成建表与种子数据。完整说明见 [使用与部署指南](docs/使用与部署指南.md#5-docker-部署)。

---

## 多端接入指南

### 1. 注册客户端

系统管理 → 系统配置 → 客户端管理，填写：

| 字段 | 说明 | 示例 |
|------|------|------|
| clientId | 前端唯一标识 | `wms-mp` |
| 平台 | PC / H5 / 小程序 / APP | `MP` |
| 认证域 | admin / b / c / open | `b` |
| 租户范围 | 平台级 / 租户级 | `TENANT` |
| 绑定租户 | 商家端必填 | `merchant-a` |
| Token 有效期 | 留空使用全局 | `7200` |

### 2. 登录

```http
POST /auth/login
Content-Type: application/json

{
  "loginType": "WECHAT_MINI_PROGRAM",
  "clientId": "wms-mp",
  "code": "wx-login-code"
}
```

响应：

```json
{
  "token": "xxxxxxxx",
  "tokenType": "Bearer",
  "tokenName": "Authorization-B",
  "realm": "b",
  "clientId": "wms-mp"
}
```

### 3. 携带 Token

```http
GET /wms/stock/page
Authorization-B: Bearer xxxxxxxx
```

> 不要写死 `Authorization`，以登录返回的 `tokenName` 为准。

### 4. 认证域能力对照

| 能力 | admin | b | c |
|------|:---:|:---:|:---:|
| 独立 Token / Session | ✅ | ✅ | ✅ |
| 租户成员校验 | ✅ | ✅ | 免校验 |
| 部门上下文 | ✅ | ✅ | ❌ |
| RBAC 权限 | ✅ | ✅ | ❌ |
| 后台菜单 | ✅ | ❌ | ❌ |
| 多端同时在线 | ✅ | ✅ | ✅ |

---

## 常用能力示例

**接口权限**（权限标识与菜单管理中的 `permission` 一致）：

```java
@PostMapping("save")
@SaCheckPermission("system:dict:add")
public R<?> saveDict(@RequestBody DictSaveDTO dto) { ... }
```

**接口限流**：

```java
@PostMapping("login")
@RateLimit(limit = 10, period = 60, type = RateLimit.LimitType.IP)
public R<TokenVO> login(...) { ... }
```

**防重复提交**：

```java
@PostMapping("save")
@RepeatSubmit(interval = 3)
public R<?> save(...) { ... }
```

**富文本 XSS 清洗**：

```java
article.setContent(XssUtil.cleanRichText(article.getContent()));
```

**对接真实短信网关**：实现 `org.clean.system.auth.sms.SmsSender` 接口并注册为 Spring Bean，即可替换默认的 `LogSmsSender`。

---

## 开发规范

### 后端

- Controller 只做参数校验和结果封装，业务逻辑一律下沉 Service
- 写操作接口标注 `@SaCheckPermission`，权限标识格式 `模块:实体:操作`
- 多表写操作加 `@Transactional(rollbackFor = Exception.class)`
- 操作日志用 `@OperateType.Log` 注解记录
- 新增业务模块只依赖 `common + system`，不要直接依赖其他业务模块

### 前端

- 组件采用 Vue3 Options API，公共逻辑抽 mixin
- API 统一放 `src/api/model/` 按模块组织
- 公共组件放 `src/components/`
- 多端登录使用后端返回的 `tokenName`，不要写死请求头

---

## 常见问题

**Q: 如何新增业务模块？**

在 `modules/` 下新建 Maven 模块（依赖 common + system），参照 cms/wms 的 controller-service-mapper-entity 分层，并在根 pom 与 web 中引入。

**Q: 为什么普通角色点保存提示无权限？**

写接口由 `@SaCheckPermission` 保护，需要在【角色管理】中给角色勾选对应按钮权限。超级管理员（role_code = SUPER_ADMIN）拥有全部权限。

**Q: 新增一个 H5 / 小程序前端需要改后端吗？**

不需要。注册一个 `sys_client`，登录携带 `clientId`，按返回的 `tokenName` 设置请求头即可。

**Q: 同一个账号能同时登录管理后台和 WMS 小程序吗？**

可以。管理端和商家端使用不同认证域、不同 Token、不同 Session，互不覆盖。

**Q: 商家端小程序首次微信登录为什么提示未绑定？**

商家端不允许自动创建消费者账号，员工需要先有 B 端账号并完成微信绑定。后续可扩展“手机号验证码绑定”流程。

**Q: 手机收不到短信验证码？**

默认短信通道为 `LogSmsSender`，验证码打印在后端日志中；生产环境请实现 `SmsSender` 对接真实网关。

---

## License

[MIT](LICENSE)
