# packages

Sparrow 前端共享包。只放**与具体页面无关**的能力：登录态、请求层、领域常量、纯函数、通用展示组件。

| 包 | 作用 | 使用方 |
|----|------|--------|
| `@sparrow/auth-sdk` | token / tokenName / clientId / 请求头 | admin-web、cms-app、wms-app |
| `@sparrow/api-sdk` | 基于 fetch 的通用请求层 | admin-web、cms-app、wms-app |
| `@sparrow/ui-kit` | Web 通用组件与设计变量（Vue 3） | admin-web |
| `@sparrow/cms-shared` | CMS 状态、接口路径、纯函数 | admin-web、cms-app |
| `@sparrow/wms-shared` | WMS 接口路径、数量/盘点/条码纯函数 | admin-web、wms-app |

## 依赖方向

```
apps/*  ───────────────▶  packages/*
                              │
auth-sdk ◀──── api-sdk        │
cms-shared / wms-shared        │  纯函数，无框架依赖
ui-kit ─────▶ vue (peer)       │
```

## 约束

1. `cms-shared` / `wms-shared` 不依赖 Vue、uni-app、axios，保证所有端可用。
2. `ui-kit` 只承载与业务无关的 Web 组件，不引入 Element Plus 之外的业务依赖。
3. 包与包之间保持单向依赖，禁止循环引用。
4. 新增共享能力前先判断是否真的跨两个以上应用使用；只有一个应用用的逻辑留在应用内。
