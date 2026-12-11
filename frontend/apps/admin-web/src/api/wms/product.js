import http from "@/utils/request"

export default {
	page: {
		url: `/wms/product/page`,
		name: "商品分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/wms/product/list`,
		name: "商品列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/wms/product/detail/`,
		name: "商品详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/wms/product/save`,
		name: "新增商品",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/wms/product/update`,
		name: "修改商品",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/wms/product/delete/`,
		name: "删除商品",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	online: {
		url: `/wms/product/online/`,
		name: "上架商品",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	offline: {
		url: `/wms/product/offline/`,
		name: "下架商品",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	toggle: {
		url: `/wms/product/toggle/`,
		name: "切换商品状态",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	detailByPid: {
		url: `/wms/product/public/pid/`,
		name: "根据pid查询商品",
		get: async function(pid){
			return await http.get(this.url + pid);
		}
	}
}
