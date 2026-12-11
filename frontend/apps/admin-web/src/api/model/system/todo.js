import http from "@/utils/request"

export default {
	list: {
		url: '/todo/list',
		name: '获取待办列表',
		get: async function () {
			return await http.get(this.url)
		}
	},
	count: {
		url: '/todo/count',
		name: '获取待办数量',
		get: async function () {
			return await http.get(this.url)
		}
	},
	page: {
		url: '/todo/page',
		name: '分页查询待办',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	},
	donePage: {
		url: '/todo/done/page',
		name: '分页查询已办',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	}
}
