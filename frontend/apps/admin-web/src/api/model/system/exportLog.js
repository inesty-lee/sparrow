import http from "@/utils/request"

export default {
	page: {
		url: '/export/log/page',
		name: '分页查询导出日志',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	},
	detail: {
		url: '/export/log/detail',
		name: '获取导出日志详情',
		get: async function (id) {
			return await http.get(`${this.url}/${id}`)
		}
	},
	delete: {
		url: '/export/log/delete',
		name: '删除导出日志',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	}
}
