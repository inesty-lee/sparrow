import http from "@/utils/request";

// 菜单管理接口（仅包含菜单 CRUD 相关功能）
export default {
	tree: {
		url: `/menu/tree`,
		name: "获取全部菜单",
		get: async function () {
			return await http.get(this.url);
		}
	},
	add: {
		url: `/menu/add`,
		name: "添加菜单",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/menu/update`,
		name: "保存菜单",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/menu/delete`,
		name: "通过ID批量删除菜单",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
}
