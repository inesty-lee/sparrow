import http from "@/utils/request"

export default {
	page: { url: `/system/config/page`, get: async function(params) { return await http.get(this.url, params); } },
	value: { url: `/system/config/key/`, get: async function(key) { return await http.get(this.url + key); } },
	save: { url: `/system/config/save`, post: async function(data) { return await http.post(this.url, data); } },
	update: { url: `/system/config/update`, post: async function(data) { return await http.post(this.url, data); } },
	delete: { url: `/system/config/`, delete: async function(id) { return await http.delete(this.url + id); } }
}
