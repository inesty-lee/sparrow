import http from "@/utils/request"

const BASE = '/system/sms'

export default {
	platform: {
		list: {
			url: `${BASE}/platform/list`,
			name: "短信平台列表",
			get: async function () {
				return await http.get(this.url)
			}
		},
		detail: {
			url: `${BASE}/platform`,
			name: "短信平台详情",
			get: async function (id) {
				return await http.get(`${this.url}/${id}`)
			}
		},
		save: {
			url: `${BASE}/platform`,
			name: "新增短信平台",
			post: async function (data) {
				return await http.post(this.url, data)
			}
		},
		update: {
			url: `${BASE}/platform`,
			name: "修改短信平台",
			put: async function (data) {
				return await http.put(this.url, data)
			}
		},
		delete: {
			url: `${BASE}/platform`,
			name: "删除短信平台",
			delete: async function (id) {
				return await http.delete(`${this.url}/${id}`)
			}
		},
		setDefault: {
			url: `${BASE}/platform`,
			name: "设为默认",
			put: async function (id) {
				return await http.put(`${this.url}/${id}/default`)
			}
		},
		updateState: {
			url: `${BASE}/platform`,
			name: "更新平台状态",
			put: async function (id, state) {
				return await http.put(`${this.url}/${id}/state`, null, {params: {state}})
			}
		},
		test: {
			url: `${BASE}/platform/test`,
			name: "测试发送",
			post: async function (data) {
				return await http.post(this.url, data)
			}
		}
	},
	template: {
		list: {
			url: `${BASE}/template/list`,
			name: "短信模板列表",
			get: async function (params) {
				return await http.get(this.url, params)
			}
		},
		save: {
			url: `${BASE}/template`,
			name: "新增短信模板",
			post: async function (data) {
				return await http.post(this.url, data)
			}
		},
		update: {
			url: `${BASE}/template`,
			name: "修改短信模板",
			put: async function (data) {
				return await http.put(this.url, data)
			}
		},
		delete: {
			url: `${BASE}/template`,
			name: "删除短信模板",
			delete: async function (id) {
				return await http.delete(`${this.url}/${id}`)
			}
		},
		updateState: {
			url: `${BASE}/template`,
			name: "更新模板状态",
			put: async function (id, state) {
				return await http.put(`${this.url}/${id}/state`, null, {params: {state}})
			}
		}
	},
	log: {
		page: {
			url: `${BASE}/log/page`,
			name: "短信发送日志",
			get: async function (params) {
				return await http.get(this.url, params)
			}
		}
	}
}
