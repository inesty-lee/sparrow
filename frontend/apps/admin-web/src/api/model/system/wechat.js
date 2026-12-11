import http from "@/utils/request"

export default {
	account: {
		page: {
			url: `/wechat/account/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		list: {
			url: `/wechat/account/list`,
			get: async function() {
				return await http.get(this.url)
			}
		},
		detail: {
			url: `/wechat/account/detail`,
			get: async function(id) {
				return await http.get(`${this.url}/${id}`)
			}
		},
		save: {
			url: `/wechat/account/save`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		update: {
			url: `/wechat/account/update`,
			put: async function(data) {
				return await http.put(this.url, data)
			}
		},
		delete: {
			url: `/wechat/account/delete/`,
			delete: async function(id) {
				return await http.delete(this.url + id)
			}
		}
	},
	menu: {
		list: {
			url: `/wechat/menu/list`,
			get: async function(accountId) {
				return await http.get(this.url, { accountId })
			}
		},
		save: {
			url: `/wechat/menu/save`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		materialPage: {
			url: `/wechat/menu/material/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		delete: {
			url: `/wechat/menu/delete/`,
			delete: async function(id) {
				return await http.delete(this.url + id)
			}
		},
		publish: {
			url: `/wechat/menu/publish/`,
			post: async function(accountId) {
				return await http.post(this.url + accountId)
			}
		},
		remote: {
			url: `/wechat/menu/remote/`,
			get: async function(accountId) {
				return await http.get(this.url + accountId)
			}
		},
		sync: {
			url: `/wechat/menu/sync/`,
			post: async function(accountId) {
				return await http.post(this.url + accountId)
			}
		}
	},
	fan: {
		page: {
			url: `/wechat/fan/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		sync: {
			url: `/wechat/fan/sync/`,
			post: async function(accountId) {
				return await http.post(this.url + accountId)
			}
		},
		remark: {
			url: `/wechat/fan/remark`,
			put: async function(data) {
				return await http.put(this.url, data)
			}
		},
		tag: {
			url: `/wechat/fan/tag`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		}
	},
	tag: {
		list: {
			url: `/wechat/tag/list`,
			get: async function(accountId) {
				return await http.get(this.url, { accountId })
			}
		},
		sync: {
			url: `/wechat/tag/sync/`,
			post: async function(accountId) {
				return await http.post(this.url + accountId)
			}
		},
		create: {
			url: `/wechat/tag/create`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		update: {
			url: `/wechat/tag/update`,
			put: async function(data) {
				return await http.put(this.url, data)
			}
		},
		delete: {
			url: `/wechat/tag/delete`,
			delete: async function(params) {
				return await http.delete(this.url, {}, { params })
			}
		}
	},
	material: {
		page: {
			url: `/wechat/material/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		sync: {
			url: `/wechat/material/sync/`,
			post: async function(accountId, type) {
				return await http.post(this.url + accountId, null, { params: { type } })
			}
		},
		upload: {
			url: `/wechat/material/upload`,
			post: async function(formData) {
				return await http.post(this.url, formData)
			}
		},
		delete: {
			url: `/wechat/material/delete/`,
			delete: async function(id) {
				return await http.delete(this.url + id)
			}
		}
	},
	article: {
		draftPage: {
			url: `/wechat/article/draft/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		draftDetail: {
			url: `/wechat/article/draft/detail`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		draftSave: {
			url: `/wechat/article/draft/save`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		draftDelete: {
			url: `/wechat/article/draft/delete`,
			delete: async function(params) {
				return await http.delete(this.url, {}, { params })
			}
		},
		publish: {
			url: `/wechat/article/publish`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		publishedPage: {
			url: `/wechat/article/published/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		publishedDelete: {
			url: `/wechat/article/published/delete`,
			delete: async function(params) {
				return await http.delete(this.url, {}, { params })
			}
		},
		uploadImage: {
			url: `/wechat/article/uploadImage`,
			post: async function(formData) {
				return await http.post(this.url, formData)
			}
		},
		materialPage: {
			url: `/wechat/article/material/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		uploadCover: {
			url: `/wechat/article/uploadCover`,
			post: async function(formData) {
				return await http.post(this.url, formData)
			}
		}
	},
	comment: {
		list: {
			url: `/wechat/comment/list`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		delete: {
			url: `/wechat/comment/delete`,
			delete: async function(params) {
				return await http.delete(this.url, {}, { params })
			}
		},
		reply: {
			url: `/wechat/comment/reply`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		markElect: {
			url: `/wechat/comment/markElect`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		unmarkElect: {
			url: `/wechat/comment/unmarkElect`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		replyDelete: {
			url: `/wechat/comment/replyDelete`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		open: {
			url: `/wechat/comment/open`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		close: {
			url: `/wechat/comment/close`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		}
	},
	message: {
		templateList: {
			url: `/wechat/message/template/list`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		templateAdd: {
			url: `/wechat/message/template/add`,
			post: async function(params) {
				return await http.post(this.url, null, { params })
			}
		},
		templateDelete: {
			url: `/wechat/message/template/delete`,
			delete: async function(params) {
				return await http.delete(this.url, {}, { params })
			}
		},
		fanPage: {
			url: `/wechat/message/fan/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		template: {
			url: `/wechat/message/template`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		customer: {
			url: `/wechat/message/customer`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		logs: {
			url: `/wechat/message/logs`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		}
	},
	autoReply: {
		page: {
			url: `/wechat/autoReply/page`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		},
		save: {
			url: `/wechat/autoReply/save`,
			post: async function(data) {
				return await http.post(this.url, data)
			}
		},
		delete: {
			url: `/wechat/autoReply/delete/`,
			delete: async function(id) {
				return await http.delete(this.url + id)
			}
		}
	},
	jsSdk: {
		config: {
			url: `/wechat/jsSdk/config`,
			get: async function(params) {
				return await http.get(this.url, params)
			}
		}
	}
}
