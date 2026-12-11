import http from "@/utils/request"

export default {
	page: {
		url: `/wms/customer/page`,
		name: "客户分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/customer/list`,
		name: "客户列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/wms/customer/save`,
		name: "新增客户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/customer/update`,
		name: "修改客户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/customer/delete/`,
		name: "删除客户",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
