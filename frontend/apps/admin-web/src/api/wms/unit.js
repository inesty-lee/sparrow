import http from "@/utils/request"

export default {
	page: {
		url: `/wms/unit/page`,
		name: "单位分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/unit/list`,
		name: "单位列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/wms/unit/save`,
		name: "新增单位",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/unit/update`,
		name: "修改单位",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/unit/delete/`,
		name: "删除单位",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
