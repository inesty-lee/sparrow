import http from "@/utils/request"

export default {
	page: {
		url: `/wms/inbound/page`,
		name: "其他入库分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/inbound/detail/`,
		name: "入库单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/inbound/save`,
		name: "新增入库单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/inbound/update`,
		name: "更新入库单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	submit: {
		url: `/wms/inbound/submit/`,
		name: "提交审批",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	approve: {
		url: `/wms/inbound/approve/`,
		name: "审批通过",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	delete: {
		url: `/wms/inbound/delete/`,
		name: "删除入库单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
