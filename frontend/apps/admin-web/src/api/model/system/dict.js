import http from "@/utils/request"

export default {
	page: {
		url: `/dict/page`,
		name: "字典分页列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/dict/list`,
		name: "字典列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	tree: {
		url: `/dict/tree`,
		name: "字典树形结构",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/dict/save`,
		name: "新增字典",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/dict/update`,
		name: "更新字典",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/dict/delete`,
		name: "删除字典",
		post: async function (data) {
			return await http.post(this.url, null, {params: data});
		}
	}
}
