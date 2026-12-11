import http from "@/utils/request"

export default {
	page: {
		url: `/dept/page`,
		name: "部门分页列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/dept/list`,
		name: "部门列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	tree: {
		url: `/dept/tree`,
		name: "部门树形结构（完整）",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	treePage: {
		url: `/dept/tree-page`,
		name: "部门树形结构（分页）",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/dept/save`,
		name: "新增部门",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/dept/update`,
		name: "更新部门",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/dept/delete`,
		name: "删除部门",
		post: async function (data) {
			return await http.post(this.url, null, {params: data});
		}
	}
}
