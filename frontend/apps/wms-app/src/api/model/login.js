import http from "@/utils/request"

export default {
	captcha: {
		url: '/auth/captcha',
		name: '获取登录图形验证码',
		get: async function () {
			return await http.get(this.url);
		}
	},
	token: {
		url: '/auth/login',
		name: "登录获取TOKEN",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	userInfo: {
		url: '/auth/user-info',
		name: '获取用户上下文信息',
		get: async function () {
			return await http.get(this.url);
		}
	},
	logout: {
		url: '/auth/logout',
		name: '退出登录',
		delete: async function () {
			return await http.delete(this.url);
		}
	}
}
