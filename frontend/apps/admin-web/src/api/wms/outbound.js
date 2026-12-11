import http from "@/utils/request"

export default {
	page: {
		url: `/wms/outbound/page`,
		name: "其他出库分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/outbound/detail/`,
		name: "出库单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/outbound/save`,
		name: "新增出库单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/outbound/update`,
		name: "更新出库单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	submit: {
		url: `/wms/outbound/submit/`,
		name: "提交审批",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	approve: {
		url: `/wms/outbound/approve/`,
		name: "审批通过",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	delete: {
		url: `/wms/outbound/delete/`,
		name: "删除出库单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
