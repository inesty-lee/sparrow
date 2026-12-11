import http from "@/utils/request"

export default {
	// 分页查询标签列表
	page: {
		url: `/cms/tag/page`,
		name: "分页查询标签列表",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	// 查询所有启用的标签
	list: {
		url: `/cms/tag/list`,
		name: "查询所有启用的标签",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	// 获取标签详情
	get: {
		url: `/cms/tag/`,
		name: "获取标签详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	// 新增标签
	save: {
		url: `/cms/tag/save`,
		name: "新增标签",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 修改标签
	update: {
		url: `/cms/tag/update`,
		name: "修改标签",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 删除标签
	delete: {
		url: `/cms/tag/delete/`,
		name: "删除标签",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	// 启用/禁用标签
	changeState: {
		url: `/cms/tag/state/update`,
		name: "启用/禁用标签",
		post: async function(params){
			return await http.post(this.url, null, { params });
		}
	},
	// 检查编码
	checkCode: {
		url: `/cms/tag/code/check`,
		name: "检查标签编码",
		get: async function(params){
			return await http.get(this.url, params);
		}
	}
}
