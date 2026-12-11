import http from "@/utils/request"

export default {
	page: {
		url: `/area/page`,
		name: "区域分页列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/area/list`,
		name: "区域列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	tree: {
		url: `/area/tree`,
		name: "区域树形结构（完整）",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	treePage: {
		url: `/area/tree-page`,
		name: "区域树形结构（分页）",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	versions: {
		url: `/area/versions`,
		name: "区域数据版本列表",
		get: async function () {
			return await http.get(this.url);
		}
	},
	save: {
		url: `/area/save`,
		name: "新增区域",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/area/update`,
		name: "更新区域",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/area/delete`,
		name: "删除区域",
		post: async function (data) {
			return await http.post(this.url, null, {params: data});
		}
	}
}
