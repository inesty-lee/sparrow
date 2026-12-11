import http from "@/utils/request"

export default {
	page: {
		url: `/mes/material/page`,
		name: "物料分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/material/list`,
		name: "物料列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/material/detail/`,
		name: "物料详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/mes/material/save`,
		name: "新增物料",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/mes/material/update`,
		name: "修改物料",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/material/delete/`,
		name: "删除物料",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
