import http from "@/utils/request"

export default {
	page: {
		url: `/mes/pickMaterial/page`,
		name: "领料单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/pickMaterial/list`,
		name: "领料单列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/pickMaterial/detail/`,
		name: "领料单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	createByWorkOrder: {
		url: `/mes/pickMaterial/createByWorkOrder/`,
		name: "根据工单生成领料单",
		post: async function(workOrderId){
			return await http.post(this.url + workOrderId);
		}
	},
	save: {
		url: `/mes/pickMaterial/save`,
		name: "保存领料单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/pickMaterial/delete/`,
		name: "删除领料单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	confirm: {
		url: `/mes/pickMaterial/confirm/`,
		name: "确认领料",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	cancel: {
		url: `/mes/pickMaterial/cancel/`,
		name: "取消领料单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	details: {
		url: `/mes/pickMaterial/details/`,
		name: "领料单明细",
		get: async function(pickId){
			return await http.get(this.url + pickId);
		}
	}
}
