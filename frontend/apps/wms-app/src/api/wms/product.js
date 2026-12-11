import http from "@/utils/request"

export default {
	list: {
		url: '/wms/product/list',
		name: "商品列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	page: {
		url: '/wms/product/page',
		name: "商品分页",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: '/wms/product/',
		name: "商品详情",
		get: async function(id) {
			return await http.get(this.url + id);
		}
	},
	publicPage: {
		url: '/wms/product/public/page',
		name: "商品公开分页(首页)",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	publicDetail: {
		url: '/wms/product/public/detail/',
		name: "商品公开详情(首页)",
		get: async function(id) {
			return await http.get(this.url + id);
		}
	},
	create: {
		url: '/wms/product',
		name: "创建商品",
		post: async function(data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: '/wms/product',
		name: "更新商品",
		put: async function(data) {
			return await http.put(this.url, data);
		}
	},
	delete: {
		url: '/wms/product/',
		name: "删除商品",
		delete: async function(id) {
			return await http.delete(this.url + id);
		}
	},
	toggleStatus: {
		url: '/wms/product/toggle/',
		name: "上下架",
		post: async function(id) {
			return await http.post(this.url + id);
		}
	},
	detailByPid: {
		url: '/wms/product/public/pid/',
		name: "根据pid查询商品",
		get: async function(pid) {
			return await http.get(this.url + pid);
		}
	}
}
