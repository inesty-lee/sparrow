/**
 * Sparrow 登录态 SDK。
 *
 * 设计目标：
 * 1. 不依赖具体框架，Web（localStorage）和 uni-app（uni storage）都能用；
 * 2. 统一保存后端登录响应中的 token / tokenName / realm / clientId；
 * 3. 请求头由 tokenName 决定（admin=Authorization，b=Authorization-B，c=Authorization-C）。
 */

export const AUTH_STORAGE_KEY = 'sparrow.auth'
export const DEFAULT_TOKEN_NAME = 'Authorization'
export const DEFAULT_TOKEN_TYPE = 'Bearer'

/**
 * 创建登录态存储器。
 *
 * @param {object} storage 需要实现 getItem/setItem/removeItem
 * @param {object} [options]
 * @param {string} [options.key] 存储键，默认 sparrow.auth
 * @param {string} [options.legacyTokenKey] 旧版仅存 token 的键，用于平滑迁移
 */
export function createAuthStore(storage, options = {}) {
  if (!storage || typeof storage.getItem !== 'function') {
    throw new Error('auth-sdk: storage 必须实现 getItem/setItem/removeItem')
  }
  const key = options.key || AUTH_STORAGE_KEY
  const legacyTokenKey = options.legacyTokenKey

  function read() {
    try {
      const raw = storage.getItem(key)
      if (!raw) {
        return null
      }
      return typeof raw === 'string' ? JSON.parse(raw) : raw
    } catch (e) {
      return null
    }
  }

  function write(auth) {
    storage.setItem(key, JSON.stringify(auth))
  }

  return {
    /**
     * 保存登录响应。兼容只传 token 字符串的旧调用。
     * @param {string|object} payload
     */
    save(payload) {
      const data = typeof payload === 'string' ? { token: payload } : (payload || {})
      if (!data.token) {
        throw new Error('auth-sdk: token 不能为空')
      }
      const auth = {
        token: data.token,
        tokenType: data.tokenType || DEFAULT_TOKEN_TYPE,
        tokenName: data.tokenName || DEFAULT_TOKEN_NAME,
        realm: data.realm || null,
        clientId: data.clientId || null,
        savedAt: Date.now()
      }
      write(auth)
      return auth
    },

    get() {
      const auth = read()
      if (auth && auth.token) {
        return auth
      }
      if (legacyTokenKey) {
        const legacyToken = storage.getItem(legacyTokenKey)
        if (legacyToken) {
          return {
            token: legacyToken,
            tokenType: DEFAULT_TOKEN_TYPE,
            tokenName: DEFAULT_TOKEN_NAME,
            realm: 'admin',
            clientId: null,
            legacy: true
          }
        }
      }
      return null
    },

    getToken() {
      const auth = this.get()
      return auth ? auth.token : null
    },

    getTokenName() {
      const auth = this.get()
      return auth && auth.tokenName ? auth.tokenName : DEFAULT_TOKEN_NAME
    },

    /** 生成请求头对象，如 { 'Authorization-B': 'Bearer xxx' } */
    headers() {
      const auth = this.get()
      if (!auth || !auth.token) {
        return {}
      }
      const name = auth.tokenName || DEFAULT_TOKEN_NAME
      const type = auth.tokenType || DEFAULT_TOKEN_TYPE
      return { [name]: `${type} ${auth.token}` }
    },

    clear() {
      storage.removeItem(key)
      if (legacyTokenKey) {
        storage.removeItem(legacyTokenKey)
      }
    }
  }
}

/** Web localStorage 适配器（用于 PC / H5 普通 Vue 工程） */
export function webStorage() {
  return {
    getItem: key => window.localStorage.getItem(key),
    setItem: (key, value) => window.localStorage.setItem(key, value),
    removeItem: key => window.localStorage.removeItem(key)
  }
}

/** uni-app storage 适配器 */
export function uniStorage() {
  return {
    getItem: key => uni.getStorageSync(key) || null,
    setItem: (key, value) => uni.setStorageSync(key, value),
    removeItem: key => uni.removeStorageSync(key)
  }
}

/**
 * 根据业务前缀和平台生成 clientId，例如：
 * resolveClientId('cms', 'h5')        -> cms-h5
 * resolveClientId('cms', 'mp-weixin') -> cms-mp
 * resolveClientId('wms', 'app-plus')  -> wms-app
 */
export function resolveClientId(prefix, platform) {
  const suffixMap = {
    h5: 'h5',
    web: 'h5',
    'mp-weixin': 'mp',
    'app-plus': 'app',
    app: 'app'
  }
  const suffix = suffixMap[platform] || 'h5'
  return `${prefix}-${suffix}`
}
