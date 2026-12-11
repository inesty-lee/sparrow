# @sparrow/wms-app

Sparrow WMS 业务域移动端，uni-app（Vue 3），同一套源码构建 H5 / 微信小程序 / App。

## 启动与构建

```bash
# 仓库根目录
npm run dev:wms        # H5
npm run dev:wms:mp     # 微信小程序
npm run build:wms:h5
npm run build:wms:mp
npm run build:wms:app
```

## 定位

WMS 管理端，仅面向仓库/商家员工，不包含商品展示与购物流程。
客户侧的产品展示由独立的 `wms-catalog-app` 承担。

## 目录

```
src/
├── api/          接口定义（model / sys / wms）
├── components/   业务组件（tabbar 等）
├── pages/        页面
│   ├── index/    工作台（启动页）
│   ├── admin/    订单、库存、商品、个人中心
│   ├── wms/      入库、出库、库存、盘点、预警、扫码
│   ├── account/  登录与账号设置
│   ├── message/  消息
│   ├── notice/   公告
│   └── public/   404、webview
├── router/       路由配置
├── store/        Vuex
├── utils/        请求、认证、微信、工具
└── static/       静态资源
```

## 认证

WMS 属于商家端（认证域 `b`）：

- 登录时必须携带 `clientId`，例如 `wms-mp`
- 客户端在后台「系统设置 → 客户端管理」中绑定租户
- 首次微信登录前，员工需要先有 B 端账号并完成微信绑定
- 请求头使用后端返回的 `tokenName`，通常为 `Authorization-B`

## 共享包

- `@sparrow/auth-sdk`：登录态与请求头
- `@sparrow/api-sdk`：通用请求层
- `@sparrow/wms-shared`：WMS 常量与纯函数

## 配置

`.env.development` / `.env.production`：

- `VITE_APP_API_BASEURL`：后端地址
- `VITE_APP_APP_ID`：公众号 AppId
- `VITE_APP_CLIENT_PREFIX`：生成 clientId 的业务前缀（建议 `wms`）
