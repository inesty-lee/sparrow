import http from "@/utils/request"

export default {
	list: {
		url: '/export/template/list',
		name: '获取导出模板列表',
		get: async function (moduleType) {
			return await http.get(this.url, { moduleType })
		}
	},
	detail: {
		url: '/export/template/detail',
		name: '获取模板详情',
		get: async function (id) {
			return await http.get(`${this.url}/${id}`)
		}
	},
	default: {
		url: '/export/template/default',
		name: '获取默认模板',
		get: async function (moduleType) {
			return await http.get(this.url, { moduleType })
		}
	},
	save: {
		url: '/export/template/save',
		name: '保存模板（新增或更新）',
		post: async function (data) {
			return await http.post(this.url, data)
		}
	},
	delete: {
		url: '/export/template/delete',
		name: '删除模板',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	},
	setDefault: {
		url: '/export/template/setDefault',
		name: '设为默认模板',
		put: async function (id, moduleType) {
			return await http.put(`${this.url}/${id}`, null, { params: { moduleType } })
		}
	},
	availableColumns: {
		url: '/export/template/availableColumns',
		name: '获取可用字段列表',
		get: async function (moduleType) {
			return await http.get(this.url, { moduleType })
		}
	}
}
