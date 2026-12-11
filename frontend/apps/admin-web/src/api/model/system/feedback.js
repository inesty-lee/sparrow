import http from "@/utils/request"

export default {
	adminPage: {
		url: `/sys/feedback/admin/page`,
		name: "反馈列表",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/sys/feedback/admin`,
		name: "反馈详情",
		get: async function(id){
			return await http.get(`${this.url}/${id}`);
		}
	},
	reply: {
		url: `/sys/feedback/admin`,
		name: "回复反馈",
		post: async function(id, data){
			return await http.post(`${this.url}/${id}/reply`, data);
		}
	},
	process: {
		url: `/sys/feedback/admin`,
		name: "标记已处理",
		post: async function(id){
			return await http.post(`${this.url}/${id}/process`);
		}
	}
}
