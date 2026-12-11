import { resolveClientId } from '@sparrow/auth-sdk'

function currentPlatform() {
    try {
        return uni.getSystemInfoSync().uniPlatform || 'h5'
    } catch (e) {
        return 'h5'
    }
}

/**
 * 当前运行端的 clientId，对应后端 sys_client.client_id。
 * 优先级：环境变量 VITE_APP_CLIENT_ID > 业务前缀 + 运行平台。
 */
export const CLIENT_ID = import.meta.env.VITE_APP_CLIENT_ID
    || resolveClientId(import.meta.env.VITE_APP_CLIENT_PREFIX || 'wms', currentPlatform())
