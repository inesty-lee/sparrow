import http from "@/utils/request"

export default {
	dict: {
		list: {
			url: `/dict/list`,
			name: "字典列表",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		},
		save: {
			url: `/dict/add`,
			name: "新增字典",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		update: {
			url: `/dict/update`,
			name: "更新",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		delete: {
			url: `/dict/delete`,
			name: "删除",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		}
	},
	dictItem: {
		list: {
			url: '/dict/item/list',
			name: "根据字典类型查询字典",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		},
		listMulti: {
			url: '/dict/item/list/multi',
			name: "根据字典类型查询字典",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		page: {
			url: `/dict/item/page`,
			name: "字典值列表",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		},
		save: {
			url: `/dict/item/add`,
			name: "新增字典值",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		update: {
			url: `/dict/item/update`,
			name: "编辑字典值",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		delete: {
			url: `/dict/item/delete`,
			name: "删除字典值",
			get: async function (data) {
				return await http.get(this.url, data);
			}
		}
	},
	crepDict: {
		list: {
			url: '/webDict/category/list',
			name: "根据字典类型查询字典crep",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		majorNew: {
			url: '/schoolMajorCustom/getMajorCustomNewWap',
			name: "需求专业",
			get: async function () {
				return await http.get(this.url);
			}
		},
		childList: {
			url: '/webDict/category/child/list',
			name: "获取子分类字典列表",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		},
	}

}
