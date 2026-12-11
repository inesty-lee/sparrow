import http from "@/utils/request"

export default {
	page: {
		url: `/wms/warehouse/page`,
		name: "仓库分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/warehouse/list`,
		name: "仓库列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/warehouse/detail/`,
		name: "仓库详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/warehouse/save`,
		name: "新增仓库",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/warehouse/update`,
		name: "修改仓库",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/warehouse/delete/`,
		name: "删除仓库",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
