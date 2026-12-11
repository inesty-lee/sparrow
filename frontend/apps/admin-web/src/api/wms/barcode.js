import http from "@/utils/request"

export default {
	page: {
		url: `/wms/barcode/page`,
		name: "条码分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	generate: {
		url: `/wms/barcode/generate`,
		name: "生成条码",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/barcode/delete/`,
		name: "删除条码",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
