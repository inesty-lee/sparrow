import http from "@/utils/request"

export default {
	page: {
		url: `/wms/alert/page`,
		name: "库存预警分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/alert/list`,
		name: "库存预警列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	handle: {
		url: `/wms/alert/handle/`,
		name: "处理预警",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
