import http from "@/utils/request"

export default {
	page: {
		url: '/wms/category/page',
		name: "分类分页",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	list: {
		url: '/wms/category/list',
		name: "分类列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	publicList: {
		url: '/wms/category/public/list',
		name: "分类公开列表(首页)",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: '/wms/category/detail/',
		name: "分类详情",
		get: async function(id) {
			return await http.get(this.url + id);
		}
	},
	save: {
		url: '/wms/category/save',
		name: "新增分类",
		post: async function(data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: '/wms/category/update',
		name: "修改分类",
		post: async function(data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: '/wms/category/delete/',
		name: "删除分类",
		post: async function(id) {
			return await http.post(this.url + id);
		}
	}
}
