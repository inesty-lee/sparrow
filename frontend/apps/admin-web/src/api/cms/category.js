import http from "@/utils/request"

export default {
	// 分页查询分类列表
	page: {
		url: `/cms/category/page`,
		name: "分页查询分类列表",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	// 查询所有启用的分类
	list: {
		url: `/cms/category/list`,
		name: "查询所有启用的分类",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	// 获取分类详情
	get: {
		url: `/cms/category/`,
		name: "获取分类详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	// 新增分类
	save: {
		url: `/cms/category/save`,
		name: "新增分类",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 修改分类
	update: {
		url: `/cms/category/update`,
		name: "修改分类",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 删除分类
	delete: {
		url: `/cms/category/delete/`,
		name: "删除分类",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	// 启用/禁用分类
	changeState: {
		url: `/cms/category/state/update`,
		name: "启用/禁用分类",
		post: async function(params){
			return await http.post(this.url, null, { params });
		}
	},
	// 检查编码
	checkCode: {
		url: `/cms/category/code/check`,
		name: "检查分类编码",
		get: async function(params){
			return await http.get(this.url, params);
		}
	}
}
