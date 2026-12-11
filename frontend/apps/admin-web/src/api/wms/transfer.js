import http from "@/utils/request"

export default {
	page: {
		url: `/wms/transfer/page`,
		name: "调拨单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/transfer/detail/`,
		name: "调拨单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/transfer/save`,
		name: "新增调拨单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/transfer/update`,
		name: "修改调拨单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	submit: {
		url: `/wms/transfer/submit/`,
		name: "提交审批",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	approve: {
		url: `/wms/transfer/approve/`,
		name: "审批通过",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	reject: {
		url: `/wms/transfer/reject/`,
		name: "审批拒绝",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	delete: {
		url: `/wms/transfer/delete/`,
		name: "删除调拨单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
