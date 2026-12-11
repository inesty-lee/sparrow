import http from "@/utils/request"

export default {
	page: {
		url: `/crm/customer/page`,
		name: "客户分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/crm/customer/list`,
		name: "客户列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/crm/customer/detail/`,
		name: "客户详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/crm/customer/save`,
		name: "新增客户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/crm/customer/update`,
		name: "修改客户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/crm/customer/delete/`,
		name: "删除客户",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	assign: {
		url: `/crm/customer/assign/`,
		name: "分配负责人",
		post: async function(customerId, userId, userName){
			return await http.post(this.url + customerId, null, { params: { userId, userName } });
		}
	}
}
