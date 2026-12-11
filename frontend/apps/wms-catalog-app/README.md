# @sparrow/wms-catalog-app

Sparrow WMS 产品目录展示端，uni-app（Vue 3），一套源码构建 H5 / 微信小程序 / App。

## 定位

- 面向客户，不需要登录（`open` 认证域）
- 只展示 WMS 中**已上架**的商品
- 不暴露成本、库存、供应商等内部字段

## 启动与构建

```bash
# 仓库根目录 frontend/
npm run dev:catalog
npm run dev:catalog:mp
npm run build:catalog:h5
npm run build:catalog:mp
npm run build:catalog:app
```

## 页面

| 页面 | 说明 |
|------|------|
| `pages/index/index` | 首页：搜索、分类、商品列表、下拉刷新、上拉加载 |
| `pages/product/detail` | 商品详情：图集、价格、规格、富文本详情 |
| `pages/company/index` | 公司介绍与联系方式 |

## 接口

```text
GET /api/open/v1/catalog/products
GET /api/open/v1/catalog/products/{id}
GET /api/open/v1/catalog/categories
```

公开接口，无需 Token。商品是否展示由 WMS 产品管理中的上架/下架状态控制。

## 配置

`.env.development` / `.env.production`：

- `VITE_APP_API_BASEURL`：后端地址
- `VITE_APP_COMPANY_NAME`：公司名称
- `VITE_APP_COMPANY_SLOGAN`：首页副标题
- `VITE_APP_COMPANY_INTRO`：公司介绍
- `VITE_APP_COMPANY_PHONE`：联系电话
- `VITE_APP_COMPANY_ADDRESS`：公司地址
- `VITE_APP_COMPANY_HOURS`：营业时间

## 后续扩展

如果需要客户登录、收藏、询价、下单：

1. 在客户端管理中注册 `wms-catalog-h5` / `wms-catalog-mp`，认证域选 `c`
2. 后端增加 `/api/c/v1/**` 客户接口
3. 前端接入 `@sparrow/auth-sdk` 管理登录态
