import http from "@/utils/request"

export default {
	list: {
		url: `/crm/contact/list/`,
		name: "联系人列表",
		get: async function(customerId){
			return await http.get(this.url + customerId);
		}
	},
	save: {
		url: `/crm/contact/save`,
		name: "新增联系人",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/crm/contact/update`,
		name: "修改联系人",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/crm/contact/delete/`,
		name: "删除联系人",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
