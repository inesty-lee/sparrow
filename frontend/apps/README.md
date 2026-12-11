# apps

Sparrow 前端应用层。按**业务域**拆分，平台（H5 / 小程序 / App）在 uni-app 工程内通过构建目标区分，不复制多份源码。

| 应用 | 类型 | 认证域 | clientId 前缀 | 说明 |
|------|------|--------|---------------|------|
| `admin-web` | Vue 3 + Element Plus | admin | `admin` | PC 管理后台 |
| `cms-app` | uni-app | c | `cms` | CMS 业务域：H5 / 小程序 / App |
| `wms-app` | uni-app | b | `wms` | WMS 仓库管理端：H5 / 小程序 / App |
| `wms-catalog-app` | uni-app | open | `wms-catalog` | WMS 产品目录展示：H5 / 小程序 / App |

## 构建矩阵

| 命令 | 产物 |
|------|------|
| `npm run dev:admin` | 管理后台开发服务 |
| `npm run build:admin` | `apps/admin-web/dist` |
| `npm run dev:cms` / `dev:cms:mp` | CMS H5 / 微信小程序开发 |
| `npm run build:cms:h5` / `:mp` / `:app` | CMS 三端产物 |
| `npm run dev:wms` / `dev:wms:mp` | WMS H5 / 微信小程序开发 |
| `npm run build:wms:h5` / `:mp` / `:app` | WMS 三端产物 |
| `npm run dev:catalog` / `dev:catalog:mp` | 产品目录展示 H5 / 微信小程序开发 |
| `npm run build:catalog:h5` / `:mp` / `:app` | 产品目录展示三端产物 |

## 约束

1. 业务页面、路由、平台差异留在 `apps/*`，不要放进 `packages/*`。
2. 登录态、请求层、领域常量、纯函数放 `packages/*`。
3. 应用之间不要互相引用；共享逻辑一律下沉到 `packages/*`。
4. uni-app 应用只保留一套源码，通过 `-p h5 / mp-weixin / app` 构建不同平台。
