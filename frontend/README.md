# Sparrow Frontend

Sparrow 前端 monorepo，使用 **npm workspaces** 管理。

## 结构

```
frontend
├── apps
│   ├── admin-web        # PC 管理端（Vue3 + Element Plus）
│   ├── cms-app          # CMS 业务域 uni-app（H5 / 小程序 / App）
│   ├── wms-app          # WMS 仓库管理端 uni-app（H5 / 小程序 / App）
│   └── wms-catalog-app  # WMS 产品目录展示端 uni-app（H5 / 小程序 / App）
├── packages
│   ├── auth-sdk         # token / tokenName / clientId
│   ├── api-sdk          # 通用请求层
│   ├── ui-kit           # Web 通用组件
│   ├── cms-shared       # CMS 常量与纯函数
│   └── wms-shared       # WMS 常量与纯函数
├── package.json
└── package-lock.json
```

## 安装

```bash
cd frontend
npm install
```

## 开发

```bash
npm run dev:admin      # PC 管理端
npm run dev:cms        # CMS H5
npm run dev:cms:mp     # CMS 微信小程序
npm run dev:wms        # WMS H5
npm run dev:wms:mp     # WMS 微信小程序
npm run dev:catalog     # 产品目录展示 H5
npm run dev:catalog:mp  # 产品目录展示微信小程序
```

## 构建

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

## 约定

- `apps/` 只放可部署应用与业务页面
- `packages/` 只放跨应用共享的登录态、请求层、领域常量和纯函数
- 应用之间不互相引用，共享逻辑一律下沉到 `packages/`
- Node.js 建议 18.12+（uni-app / Vite 5）
