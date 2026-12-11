import http from "@/utils/request"

export default {
	page: {
		url: `/wms/stock/page`,
		name: "库存分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/stock/list`,
		name: "库存列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/stock/detail/`,
		name: "库存详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	recordPage: {
		url: `/wms/stock/record/page`,
		name: "库存记录分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	adjust: {
		url: `/wms/stock/adjust`,
		name: "库存调整",
		post: async function(data){
			return await http.post(this.url, data);
		}
	}
}
