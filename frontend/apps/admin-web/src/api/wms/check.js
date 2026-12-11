import http from "@/utils/request"

export default {
	page: {
		url: `/wms/check/page`,
		name: "盘点单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/check/detail/`,
		name: "盘点单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/check/save`,
		name: "新增盘点单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	complete: {
		url: `/wms/check/complete/`,
		name: "完成盘点",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	delete: {
		url: `/wms/check/delete/`,
		name: "删除盘点单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
