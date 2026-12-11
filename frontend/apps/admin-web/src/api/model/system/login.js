import http from "@/utils/request"

// 认证相关接口
export default {
	captcha: {
		url: `/auth/captcha`,
		name: "获取登录图形验证码",
		get: async function () {
			return await http.get(this.url);
		}
	},
	smsCode: {
		url: `/auth/sms-code`,
		name: "发送短信登录验证码",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	token: {
		url: `/auth/login`,
		name: "登录获取TOKEN",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	logout: {
		url: `/auth/logout`,
		name: '退出登录',
		delete: async function () {
			return await http.delete(this.url);
		}
	},
	userInfo: {
		url: `/auth/user-info`,
		name: '获取用户上下文信息（包含用户信息、权限、菜单）',
		get: async function () {
			return await http.get(this.url);
		}
	}
}
