import http from "@/utils/request"

export default {
	page: {
		url: `/mes/finished/page`,
		name: "成品入库分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/finished/list`,
		name: "成品入库列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/finished/detail/`,
		name: "成品入库详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/mes/finished/save`,
		name: "保存成品入库",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/finished/delete/`,
		name: "删除成品入库",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	statistics: {
		url: `/mes/finished/statistics`,
		name: "成品入库统计",
		get: async function(){
			return await http.get(this.url);
		}
	}
}
