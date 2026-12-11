import http from "@/utils/request"

export default {
	page: {
		url: `/wms/sale/page`,
		name: "销售单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/sale/list`,
		name: "销售单列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/sale/detail/`,
		name: "销售单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/sale/save`,
		name: "新增销售单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/sale/update`,
		name: "修改销售单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/sale/delete/`,
		name: "删除销售单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	approve: {
		url: `/wms/sale/approve/`,
		name: "审核销售单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	ship: {
		url: `/wms/sale/ship/`,
		name: "出库销售单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	cancel: {
		url: `/wms/sale/cancel/`,
		name: "取消销售单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
