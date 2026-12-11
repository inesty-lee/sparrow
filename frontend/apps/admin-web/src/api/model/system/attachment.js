import http from "@/utils/request"

export default {
	upload: {
		url: '/attachment/upload',
		name: '上传文件',
		post: async function (formData, config = {}) {
			return await http.post(this.url, formData, config)
		}
	},
	uploadBatch: {
		url: '/attachment/uploadBatch',
		name: '批量上传文件',
		post: async function (formData, config = {}) {
			return await http.post(this.url, formData, config)
		}
	},
	download: {
		url: '/attachment/download',
		name: '下载文件',
		getUrl: function (id) {
			return `${this.url}/${id}`
		}
	},
	delete: {
		url: '/attachment/delete',
		name: '删除文件',
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`)
		}
	},
	deleteBatch: {
		url: '/attachment/deleteBatch',
		name: '批量删除文件',
		delete: async function (ids) {
			return await http.delete(this.url, ids)
		}
	},
	detail: {
		url: '/attachment/detail',
		name: '获取附件详情',
		get: async function (id) {
			return await http.get(`${this.url}/${id}`)
		}
	},
	page: {
		url: '/attachment/page',
		name: '分页查询附件',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	},
	listByBiz: {
		url: '/attachment/listByBiz',
		name: '根据业务查询附件',
		get: async function (params) {
			return await http.get(this.url, params)
		}
	}
}
