import { createAuthStore, uniStorage } from '@sparrow/auth-sdk'

const store = createAuthStore(uniStorage(), { legacyTokenKey: 'Token' })

export function getAuth() {
    return store.get()
}

export function getToken() {
    return store.getToken()
}

/**
 * 保存登录响应（token/tokenName/realm/clientId），兼容只传 token 字符串。
 */
export function setToken(payload) {
    return store.save(payload)
}

export function removeToken() {
    return store.clear()
}

/** 按登录响应中的 tokenName 生成请求头，如 { 'Authorization-B': 'Bearer xxx' } */
export function getAuthHeaders() {
    return store.headers()
}
