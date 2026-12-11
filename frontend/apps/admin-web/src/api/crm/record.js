import http from "@/utils/request"

export default {
	list: {
		url: `/crm/record/list/`,
		name: "跟进记录列表",
		get: async function(customerId){
			return await http.get(this.url + customerId);
		}
	},
	save: {
		url: `/crm/record/save`,
		name: "新增跟进记录",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/crm/record/delete/`,
		name: "删除跟进记录",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
