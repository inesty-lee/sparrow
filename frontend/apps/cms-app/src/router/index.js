import config from '@/router/config.js'

const routeList = ['navigateTo', 'redirectTo', 'reLaunch', 'switchTab']

export default function({
    path,
    query
}) {
    path = '/' + path;
    if (config.allPages && !config.allPages.includes(path)) {
        jump404(path)
        return false
    }
    if (!config.uInfo || (!config.whiteList && !config.blackList)) {
        return false
    }
    // 首次进入页面时拦截
    if (config.loginPath) {
        const uInfo = uni.getStorageSync(config.uInfo);
        if (!uInfo) {
            if (config.whiteList && !config.whiteList.includes(path)) {
                handleParams(path, query)
            } else if (config.blackList && config.blackList.includes(path)) {
                handleParams(path, query)
            }
        }
    }
    // 点击跳转时拦截
    routeList.forEach(rItem => {
        uni.addInterceptor(rItem, {
            // 拦截前
            invoke(args) {
                const uInfo = uni.getStorageSync(config.uInfo);
                const url = args.url.split('?')[0];
                let pass = true;
                if (config.whiteList) {
                    // 白名单模式
                    pass = config.whiteList.some(item => {
                        if (typeof(item) == 'object' && item.pattern) {
                            return item.pattern.test(url)
                        }
                        return url == item
                    })
                } else if (config.blackList) {
                    // 黑名单模式
                    pass = config.blackList.every(item => {
                        if (typeof(item) == 'object' && item.pattern) {
                            return !item.pattern.test(url)
                        }
                        return url != item
                    })
                }
                // 未登录
                if (!pass && !uInfo) {
                    if (config.loginPath) {
                        jumpLogin(args.url)
                    }
                    return false
                }
                return args
            }
        })
    })
}

function handleParams(path, query) {
    let paramStr = '';
    for (let key in query) {
        paramStr += `&${key}=${query[key]}`
    }
    paramStr = paramStr.replace('&', '?')
    let newPath = path + paramStr;
    jumpLogin(newPath)
}

// 跳转到登录页面
function jumpLogin(path) {
    let pagePath = encodeURIComponent(path);
    let toUrl = config.loginPath + '?path=' + pagePath;
    uni.navigateTo({
        url: toUrl
    })
}

// 跳转到404页面
function jump404(path) {
    let pagePath = encodeURIComponent(path);
    let toUrl = config.page404Path + '?path=' + pagePath;
    uni.navigateTo({
        url: toUrl
    })
}