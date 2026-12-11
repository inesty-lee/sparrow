import http from "@/utils/request"

export default {
	page: {
		url: `/wms/purchase/page`,
		name: "采购单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/purchase/list`,
		name: "采购单列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/purchase/detail/`,
		name: "采购单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/purchase/save`,
		name: "新增采购单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/purchase/update`,
		name: "修改采购单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/purchase/delete/`,
		name: "删除采购单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	approve: {
		url: `/wms/purchase/approve/`,
		name: "审核采购单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	receive: {
		url: `/wms/purchase/receive/`,
		name: "入库采购单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	cancel: {
		url: `/wms/purchase/cancel/`,
		name: "取消采购单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
