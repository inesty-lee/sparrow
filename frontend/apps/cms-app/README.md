# @sparrow/cms-app

Sparrow CMS 业务域移动端，uni-app（Vue 3），同一套源码构建 H5 / 微信小程序 / App。

## 启动与构建

```bash
# 仓库根目录
npm run dev:cms        # H5
npm run dev:cms:mp     # 微信小程序
npm run build:cms:h5
npm run build:cms:mp
npm run build:cms:app
```

## 目录

```
src/
├── api/          接口定义（model / cms / wms）
├── pages/        页面
│   ├── index/    首页
│   ├── account/  登录、注册、账号设置
│   ├── message/  消息
│   ├── notice/   公告
│   ├── public/   404、webview、CMS 页面
│   └── wms/      保留的 WMS 页面（后续可拆到 wms-app）
├── router/       路由配置
├── store/        Vuex
├── utils/        请求、认证、微信、工具
└── static/       静态资源
```

## 认证

- 登录时携带 `clientId`（消费者端认证域 `c`）
- 请求头使用后端返回的 `tokenName`，通常为 `Authorization-C`
- 推荐接入 `@sparrow/auth-sdk` 管理 token / tokenName / clientId

## 共享包

- `@sparrow/auth-sdk`：登录态与请求头
- `@sparrow/api-sdk`：通用请求层
- `@sparrow/cms-shared`：CMS 常量与纯函数

## 配置

`.env.development` / `.env.production`：

- `VITE_APP_API_BASEURL`：后端地址
- `VITE_APP_APP_ID`：公众号 AppId
- `VITE_APP_CLIENT_PREFIX`：生成 clientId 的业务前缀（建议 `cms`）
