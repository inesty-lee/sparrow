import http from "@/utils/request"

export default {
	page: {
		url: `/wms/location/page`,
		name: "库位分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/location/list`,
		name: "库位列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/wms/location/save`,
		name: "新增库位",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/location/update`,
		name: "修改库位",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/location/delete/`,
		name: "删除库位",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
