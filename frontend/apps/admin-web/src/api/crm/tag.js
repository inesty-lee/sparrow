import http from "@/utils/request"

export default {
	list: {
		url: `/crm/tag/list`,
		name: "标签列表",
		get: async function(){
			return await http.get(this.url);
		}
	},
	save: {
		url: `/crm/tag/save`,
		name: "新增标签",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/crm/tag/update`,
		name: "修改标签",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/crm/tag/delete/`,
		name: "删除标签",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	addCustomerTag: {
		url: `/crm/tag/addCustomerTag`,
		name: "客户添加标签",
		post: async function(customerId, tagId){
			return await http.post(this.url, null, { params: { customerId, tagId } });
		}
	},
	removeCustomerTag: {
		url: `/crm/tag/removeCustomerTag`,
		name: "客户移除标签",
		post: async function(customerId, tagId){
			return await http.post(this.url, null, { params: { customerId, tagId } });
		}
	},
	listByCustomer: {
		url: `/crm/tag/listByCustomer/`,
		name: "客户标签列表",
		get: async function(customerId){
			return await http.get(this.url + customerId);
		}
	}
}
