import http from "@/utils/request"

export default {
	page: {
		url: `/mes/bom/page`,
		name: "BOM分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/bom/list`,
		name: "BOM列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/bom/detail/`,
		name: "BOM详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/mes/bom/save`,
		name: "新增BOM",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/mes/bom/update`,
		name: "修改BOM",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/bom/delete/`,
		name: "删除BOM",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	materials: {
		url: `/mes/bom/materials/`,
		name: "获取BOM物料",
		get: async function(bomId){
			return await http.get(this.url + bomId);
		}
	}
}
