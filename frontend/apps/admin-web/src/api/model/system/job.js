import http from "@/utils/request"

export default {
	page: { url: `/system/job/page`, get: async function(params) { return await http.get(this.url, params); } },
	handlers: { url: `/system/job/handlers`, get: async function() { return await http.get(this.url); } },
	save: { url: `/system/job/save`, post: async function(data) { return await http.post(this.url, data); } },
	update: { url: `/system/job/update`, post: async function(data) { return await http.post(this.url, data); } },
	delete: { url: `/system/job/`, delete: async function(id) { return await http.delete(this.url + id); } },
	state: { url: `/system/job/state/`, post: async function(id, status) { return await http.post(this.url + id, null, { params: { status } }); } },
	run: { url: `/system/job/run/`, post: async function(id) { return await http.post(this.url + id); } },
	logs: { url: `/system/job/logs`, get: async function(params) { return await http.get(this.url, params); } }
}
