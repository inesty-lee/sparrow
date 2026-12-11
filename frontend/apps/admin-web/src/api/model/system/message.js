import http from "@/utils/request"

export default {
	page: {
		url: '/message/page',
		name: '分页查询消息',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	},
	unread: {
		url: '/message/unread',
		name: '获取未读消息',
		get: async function () {
			return await http.get(this.url)
		}
	},
	unreadCount: {
		url: '/message/unread-count',
		name: '获取未读数量',
		get: async function () {
			return await http.get(this.url)
		}
	},
	detail: {
		url: '/message/detail',
		name: '消息详情',
		get: async function (id) {
			return await http.get(`${this.url}/${id}`)
		}
	},
	read: {
		url: '/message/read',
		name: '标记已读',
		post: async function (id) {
			return await http.post(`${this.url}/${id}`)
		}
	},
	readAll: {
		url: '/message/read-all',
		name: '全部已读',
		post: async function () {
			return await http.post(this.url)
		}
	},
	delete: {
		url: '/message/delete',
		name: '删除消息',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	},
	managePage: {
		url: '/message/manage/page',
		name: '管理端分页查询消息',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	},
	send: {
		url: '/message/manage/send',
		name: '发送消息',
		post: async function (data) {
			return await http.post(this.url, data)
		}
	},
	sendNotice: {
		url: '/message/manage/send-notice',
		name: '发送系统通知',
		post: async function (data) {
			return await http.post(this.url, data)
		}
	},
	manageDelete: {
		url: '/message/manage/delete',
		name: '管理端删除消息',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	}
}
