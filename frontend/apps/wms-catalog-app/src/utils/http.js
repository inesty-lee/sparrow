const BASE_URL = (import.meta.env.VITE_APP_API_BASEURL || '').replace(/\/$/, '')

/**
 * 公开产品目录请求封装。
 * 展示端不登录，所以不注入认证头。
 */
export function request({ url, method = 'GET', data }) {
    return new Promise((resolve, reject) => {
        uni.request({
            url: BASE_URL + url,
            method,
            data,
            header: {
                'Content-Type': 'application/json'
            },
            success(res) {
                if (res.statusCode < 200 || res.statusCode >= 300) {
                    reject(new Error(`HTTP ${res.statusCode}`))
                    return
                }
                const body = res.data || {}
                if (body.code === 200) {
                    resolve(body.data)
                } else {
                    reject(new Error(body.msg || '请求失败'))
                }
            },
            fail(err) {
                reject(new Error(err.errMsg || '网络异常'))
            }
        })
    })
}

export function get(url, params) {
    return request({ url, method: 'GET', data: params })
}

/**
 * 兼容后端返回的相对图片地址（如 /upload/xxx.jpg）。
 */
export function resolveAssetUrl(url) {
    if (!url) return ''
    if (/^https?:\/\//i.test(url)) return url
    const base = (import.meta.env.VITE_APP_API_BASEURL || '').replace(/\/$/, '')
    return base + (url.startsWith('/') ? url : `/${url}`)
}
