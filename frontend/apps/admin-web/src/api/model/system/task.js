import http from "@/utils/request"

export default {
	page: {
		url: '/task/page',
		name: '获取任务列表',
		get: async function () {
			return await http.get(this.url)
		}
	},
	pendingCount: {
		url: '/task/pendingCount',
		name: '获取待处理任务数量',
		get: async function () {
			return await http.get(this.url)
		}
	},
	delete: {
		url: '/task/delete',
		name: '删除任务',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	}
}
