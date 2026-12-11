# @sparrow/api-sdk

基于 `fetch` 的通用请求层，不绑定 axios / uni.request，Web、H5、小程序、App 都可以用。

## 使用

```js
import { createHttpClient } from '@sparrow/api-sdk'
import { createAuthStore, uniStorage } from '@sparrow/auth-sdk'

const auth = createAuthStore(uniStorage())
const http = createHttpClient({
  baseUrl: 'http://localhost:20008',
  authStore: auth,
  fetchImpl: fetch,
  onUnauthorized: () => {
    auth.clear()
    // 跳转登录
  }
})

const page = await http.get('/wms/stock/page', { pageNumber: 1, pageSize: 10 })
await http.post('/wms/stock/adjust', { productId: 1, quantity: 10 })
```

## 能力

- 自动拼接 query（跳过 `undefined` / `null` / 空字符串）
- 自动注入认证头（来自 `auth-sdk`）
- JSON / FormData / Blob 响应
- 超时控制（AbortController）
- 401 统一回调

## 说明

现有 admin-web、cms-app、wms-app 仍在各自工程内使用原有请求实现，迁移时可逐步替换为
`@sparrow/api-sdk`，不建议一次性重写。
