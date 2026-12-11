/**
 * Sparrow 通用请求层。
 *
 * 只依赖 fetch，不绑定 axios / uni.request；Web、H5、小程序、App 均可注入各自的实现。
 */

/**
 * @param {object} options
 * @param {string} options.baseUrl
 * @param {{ headers: () => object, clear?: () => void }} [options.authStore]
 * @param {Function} [options.fetchImpl]
 * @param {Function} [options.onUnauthorized]
 * @param {number} [options.timeout] 毫秒，默认 15000
 */
export function createHttpClient(options = {}) {
  const baseUrl = (options.baseUrl || '').replace(/\/$/, '')
  const authStore = options.authStore
  const fetchImpl = options.fetchImpl || globalThis.fetch
  const onUnauthorized = options.onUnauthorized
  const timeout = options.timeout || 15000

  if (typeof fetchImpl !== 'function') {
    throw new Error('api-sdk: 当前环境没有 fetch，请通过 fetchImpl 注入')
  }

  async function request(config = {}) {
    const {
      url,
      method = 'GET',
      data,
      params,
      headers = {},
      responseType = 'json'
    } = config

    const finalUrl = baseUrl + url + buildQuery(params)
    const finalHeaders = {
      Accept: 'application/json',
      ...(authStore ? authStore.headers() : {}),
      ...headers
    }

    let body
    if (data !== undefined && data !== null && method !== 'GET') {
      if (data instanceof FormData) {
        body = data
      } else {
        finalHeaders['Content-Type'] = finalHeaders['Content-Type'] || 'application/json'
        body = typeof data === 'string' ? data : JSON.stringify(data)
      }
    }

    const controller = typeof AbortController !== 'undefined' ? new AbortController() : null
    const timer = controller ? setTimeout(() => controller.abort(), timeout) : null

    let response
    try {
      response = await fetchImpl(finalUrl, {
        method,
        headers: finalHeaders,
        body,
        signal: controller ? controller.signal : undefined
      })
    } finally {
      if (timer) clearTimeout(timer)
    }

    if (response.status === 401) {
      if (authStore && authStore.clear) authStore.clear()
      if (onUnauthorized) onUnauthorized(response)
    }

    if (responseType === 'blob') {
      return response.blob()
    }

    const contentType = response.headers && response.headers.get
      ? response.headers.get('content-type') || ''
      : ''
    if (contentType.includes('application/json')) {
      return response.json()
    }
    return response.text()
  }

  return {
    request,
    get: (url, params, config) => request({ ...config, url, params, method: 'GET' }),
    post: (url, data, config) => request({ ...config, url, data, method: 'POST' }),
    put: (url, data, config) => request({ ...config, url, data, method: 'PUT' }),
    delete: (url, config) => request({ ...config, url, method: 'DELETE' })
  }
}

export function buildQuery(params) {
  if (!params) return ''
  const parts = []
  Object.keys(params).forEach(key => {
    const value = params[key]
    if (value === undefined || value === null || value === '') return
    if (Array.isArray(value)) {
      value.forEach(item => parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(item)}`))
    } else {
      parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
    }
  })
  return parts.length ? `?${parts.join('&')}` : ''
}
