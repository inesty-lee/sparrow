import sysConfig from '@/config'
import tool from '@/utils/tool'

/**
 * SSE 实时推送（服务端事件流）。
 *
 * 后端在消息落库后通过 /sse/subscribe 连接向在线用户推送事件；
 * EventSource 不支持自定义请求头，token 通过查询参数传递（Sa-Token 支持从参数读取）。
 * 组件通过 onSseMessage 注册回调，断开后由 EventSource 自动重连。
 */

let eventSource = null
let handlers = []

export function onSseMessage(handler) {
	if (typeof handler === 'function' && !handlers.includes(handler)) {
		handlers.push(handler)
	}
}

export function offSseMessage(handler) {
	handlers = handlers.filter(h => h !== handler)
}

/**
 * 建立连接（幂等：已连接时不重复创建）
 */
export function connectSse() {
	if (eventSource) {
		return
	}
	const token = tool.token.get()
	if (!token) {
		return
	}
	const url = `${sysConfig.API_URL}/sse/subscribe?${sysConfig.TOKEN_NAME}=${encodeURIComponent(sysConfig.TOKEN_PREFIX + token)}`

	try {
		eventSource = new EventSource(url)

		eventSource.addEventListener('connected', () => {
			console.debug('[SSE] 已连接')
		})

		eventSource.addEventListener('message', (e) => {
			let payload = null
			try {
				payload = e.data ? JSON.parse(e.data) : null
			} catch (err) {
				payload = { title: '新消息', content: e.data }
			}
			handlers.forEach(h => {
				try {
					h(payload)
				} catch (err) {
					console.error('[SSE] 处理消息事件失败', err)
				}
			})
		})

		eventSource.onerror = () => {
			// 浏览器会自动重连；仅记录，不手动关闭
			console.debug('[SSE] 连接中断，等待自动重连')
		}
	} catch (e) {
		console.error('[SSE] 连接建立失败', e)
		eventSource = null
	}
}

/**
 * 关闭连接（退出登录时调用）
 */
export function disconnectSse() {
	if (eventSource) {
		eventSource.close()
		eventSource = null
	}
	handlers = []
}
