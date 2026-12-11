import http from "@/utils/request"

export default {
	page: {
		url: `/mes/workOrder/page`,
		name: "工单分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/workOrder/list`,
		name: "工单列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/workOrder/detail/`,
		name: "工单详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/mes/workOrder/save`,
		name: "新增工单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/mes/workOrder/update`,
		name: "修改工单",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/workOrder/delete/`,
		name: "删除工单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	start: {
		url: `/mes/workOrder/start/`,
		name: "开始工单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	pause: {
		url: `/mes/workOrder/pause/`,
		name: "暂停工单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	complete: {
		url: `/mes/workOrder/complete/`,
		name: "完成工单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	cancel: {
		url: `/mes/workOrder/cancel/`,
		name: "取消工单",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	records: {
		url: `/mes/workOrder/records/`,
		name: "工单记录",
		get: async function(workOrderId){
			return await http.get(this.url + workOrderId);
		}
	},
	record: {
		url: `/mes/workOrder/record`,
		name: "添加工单记录",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	statistics: {
		url: `/mes/workOrder/statistics`,
		name: "工单统计",
		get: async function(){
			return await http.get(this.url);
		}
	}
}
