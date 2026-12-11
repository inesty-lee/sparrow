# @sparrow/auth-sdk

多认证域登录态 SDK。统一管理 `token`、`tokenName`、`realm`、`clientId`，并生成正确的请求头。

## 为什么需要

Sparrow 后端按认证域签发不同请求头的 Token：

| 认证域 | 请求头 |
|--------|--------|
| admin | `Authorization` |
| b | `Authorization-B` |
| c | `Authorization-C` |

前端不能写死 `Authorization`，必须以登录响应里的 `tokenName` 为准。

## 使用

```js
import { createAuthStore, uniStorage, resolveClientId } from '@sparrow/auth-sdk'

const auth = createAuthStore(uniStorage(), {
  // 兼容旧版只存 token 的键
  legacyTokenKey: 'CrepToken'
})

// 登录成功后保存完整响应
auth.save({
  token: res.token,
  tokenName: res.tokenName,
  tokenType: res.tokenType,
  realm: res.realm,
  clientId: res.clientId
})

// 请求头
const headers = auth.headers()
// { 'Authorization-B': 'Bearer xxx' }

// 按平台生成 clientId
const clientId = resolveClientId('wms', uni.getSystemInfoSync().uniPlatform)
```

Web 端使用 `webStorage()` 或自行实现 `getItem/setItem/removeItem`。

## API

- `createAuthStore(storage, options)`：创建存储器
- `auth.save(payload)`：保存登录态，兼容只传 token 字符串
- `auth.get()` / `auth.getToken()` / `auth.getTokenName()`
- `auth.headers()`：生成请求头
- `auth.clear()`：清除登录态
- `resolveClientId(prefix, platform)`：如 `cms-h5`、`cms-mp`、`wms-app`

## 迁移建议

1. 登录成功处从 `setToken(res.token)` 改为 `auth.save(res)`
2. 请求拦截器从固定 `Authorization` 改为 `auth.headers()`
3. 退出登录从 `removeToken()` 改为 `auth.clear()`
