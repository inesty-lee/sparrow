import http from "@/utils/request"

export default {
	page: {
		url: `/wms/supplier/page`,
		name: "供应商分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/supplier/list`,
		name: "供应商列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/supplier/detail/`,
		name: "供应商详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/supplier/save`,
		name: "新增供应商",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/supplier/update`,
		name: "修改供应商",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/supplier/delete/`,
		name: "删除供应商",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
