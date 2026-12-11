import http from "@/utils/request"

export default {
	page: {
		url: `/system/client/page`,
		get: async function(params) {
			return await http.get(this.url, params)
		}
	},
	save: {
		url: `/system/client/save`,
		post: async function(data) {
			return await http.post(this.url, data)
		}
	},
	update: {
		url: `/system/client/update`,
		put: async function(data) {
			return await http.put(this.url, data)
		}
	},
	delete: {
		url: `/system/client/delete/`,
		delete: async function(id) {
			return await http.delete(this.url + id)
		}
	}
}
