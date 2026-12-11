# @sparrow/admin-web

Sparrow PC 管理后台，Vue 3 + Element Plus + Vuex + TinyMCE + ECharts。

## 启动

```bash
# 仓库根目录
npm install
npm run dev:admin

# 或在本目录
npm install
npm run serve
```

默认通过 `.env.development` 中的 `VUE_APP_API_BASEURL` 代理后端接口。

## 构建

```bash
npm run build        # 生产构建，产物在 dist/
npm run build-test   # 测试环境构建
```

## 目录

```
src/
├── api/          按模块组织的接口定义
├── components/   通用组件（表格、表单、编辑器、工作流等）
├── layout/       布局、菜单、顶栏
├── router/       动态路由与后端菜单
├── store/        Vuex
├── utils/        请求、权限、SSE、工具
└── views/        页面
    ├── cms/      CMS 管理
    ├── crm/      CRM 管理
    ├── mes/      MES 管理
    ├── setting/  系统设置（含客户端管理、微信管理）
    ├── system/   系统监控、任务、在线用户、工作流
    └── wms/      WMS 管理
```

## 权限

- 登录后由后端返回菜单树与权限码
- 按钮使用 `v-auth="'system:xxx:add'"` 控制
- 请求头默认为 `Authorization`（管理端认证域）

## 共享包

按需引入：

```js
import { createHttpClient } from '@sparrow/api-sdk'
import { PageHeader, EmptyState } from '@sparrow/ui-kit'
import { ARTICLE_STATUS } from '@sparrow/cms-shared'
```

当前工程仍保留原有请求与组件实现，后续渐进迁移，不做一次性重写。
